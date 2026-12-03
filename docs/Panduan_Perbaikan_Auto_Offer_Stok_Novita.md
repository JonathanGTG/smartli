# PANDUAN PERBAIKAN AUTO-OFFER ANTREAN SAAT STOK BUKU BERTAMBAH
## SmartLib — Tugas Perbaikan untuk Novita Barti Br Barus

**Branch Git:** `fix/auto-offer-on-copy-available`  
**Target Branch:** `master`  
**Status:** Siap dikerjakan dan di-push ke GitHub (Pull Request)

---

## 1. Latar Belakang & Akar Masalah

### Skenario Masalah
1. Sebuah judul buku awalnya hanya memiliki **1 eksemplar** yang sedang berstatus `BORROWED` (dipinjam).
2. Seorang anggota mengajukan antrean (FIFO) untuk buku tersebut → status antrean menjadi `WAITING`.
3. Admin/Petugas kemudian **menambahkan 1 eksemplar baru** berstatus `AVAILABLE` (atau memperbaiki eksemplar `DAMAGED`/`LOST` kembali menjadi `AVAILABLE`).
4. **Masalah:** Status antrean tetap `WAITING` (tidak berubah menjadi `OFFERED`), sementara eksemplar baru tetap `AVAILABLE`. Akibatnya terjadi *deadlock*:
   - Anggota lain **tidak bisa meminjam langsung** eksemplar baru tersebut (ditolak `LoanService` karena masih ada antrean `WAITING`).
   - Pengantre pertama juga **tidak bisa menerima penawaran** karena statusnya masih `WAITING`, bukan `OFFERED`.

### Penyebab di Kode
Method `ReservationDAO.offerNext(...)` selama ini hanya dipanggil saat pengembalian buku (`LoanService.returnBook`), pembatalan penawaran (`ReservationService.cancelReservation`), dan pemrosesan kedaluwarsa (`ReservationService.processExpiredOffers`).  
`BookService.addCopy(...)` dan `BookService.updateCopy(...)` belum memicu penawaran otomatis ke antrean `WAITING` saat eksemplar baru/diperbarui menjadi `AVAILABLE`.

---

## 2. Daftar File yang Diubah

| No | File | Perubahan |
|---|---|---|
| 1 | `src/main/java/com/smartlib/service/ReservationService.java` | Menambahkan method `offerAvailableCopyIfWaiting(long itemId, long copyId)` untuk menawarkan eksemplar `AVAILABLE` secara otomatis ke antrean `WAITING` terdepan (FIFO). |
| 2 | `src/main/java/com/smartlib/service/BookService.java` | Memanggil `offerAvailableCopyIfWaiting(...)` di akhir `addCopy(...)` (jika status `AVAILABLE`) dan `updateCopy(...)` (jika status berubah menjadi `AVAILABLE`). |
| 3 | `src/main/java/com/smartlib/ui/CopyManagerDialog.java` | Menampilkan notifikasi ke Admin/Petugas jika eksemplar yang baru ditambah/diubah langsung dialokasikan (`RESERVED`) ke antrean FIFO terdepan. |

---

## 3. Langkah Persiapan Git (Novita)

Pastikan sudah mengambil kode terbaru dari `master` terlebih dahulu:

```bash
git checkout master
git pull origin master
git checkout -b fix/auto-offer-on-copy-available
```

---

## 4. Langkah Perubahan Kode

### Langkah 1 — Edit `src/main/java/com/smartlib/service/ReservationService.java`

Tambahkan method `offerAvailableCopyIfWaiting` tepat **di bawah method `processExpiredOffers()`** (sekitar baris 122, sebelum `getQueuePosition`):

```java
    /**
     * Dipanggil ketika eksemplar baru ditambahkan dengan status AVAILABLE
     * atau ketika eksemplar berstatus DAMAGED/LOST diperbaiki kembali menjadi AVAILABLE.
     * Jika ada anggota dalam antrean WAITING untuk judul buku tersebut, eksemplar
     * otomatis ditawarkan (OFFERED, batas 24 jam) ke antrean terdepan (FIFO)
     * dan status eksemplar berubah menjadi RESERVED.
     *
     * @return ID antrean yang mendapat penawaran, atau null jika tidak ada antrean WAITING.
     */
    public Long offerAvailableCopyIfWaiting(long itemId, long copyId) throws SQLException {
        AuthService.getInstance().requirePermission(Permission.MANAGE_COLLECTION);
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                ReservationDAO.OfferData offer = ReservationDAO.offerNext(connection, itemId, copyId);
                connection.commit();
                return offer == null ? null : offer.reservationId();
            } catch (Exception ex) {
                rollback(connection, ex);
                if (ex instanceof SQLException sqle) throw sqle;
                throw new SQLException("Gagal menawarkan eksemplar tersedia ke antrean FIFO.", ex);
            }
        }
    }
```

---

### Langkah 2 — Edit `src/main/java/com/smartlib/service/BookService.java`

#### 2.1 Tambahkan import di bagian atas file (sekitar baris 7 & 15):
```java
import com.smartlib.exception.DataAccessException;
```
dan:
```java
import java.sql.SQLException;
```

#### 2.2 Tambahkan field & konstruktor `ReservationService` (baris 34–48):

**Sebelum:**
```java
    private final AuthService authService;
    private final BookDAO bookDAO;
    private final CategoryDAO categoryDAO;
    private final AuthorDAO authorDAO;

    public BookService() {
        this(AuthService.getInstance(), new BookDAO(), new CategoryDAO(), new AuthorDAO());
    }

    public BookService(AuthService authService, BookDAO bookDAO, CategoryDAO categoryDAO, AuthorDAO authorDAO) {
        this.authService = authService;
        this.bookDAO = bookDAO;
        this.categoryDAO = categoryDAO;
        this.authorDAO = authorDAO;
    }
```

**Ubah menjadi:**
```java
    private final AuthService authService;
    private final BookDAO bookDAO;
    private final CategoryDAO categoryDAO;
    private final AuthorDAO authorDAO;
    private final ReservationService reservationService;

    public BookService() {
        this(AuthService.getInstance(), new BookDAO(), new CategoryDAO(), new AuthorDAO(), new ReservationService());
    }

    public BookService(AuthService authService, BookDAO bookDAO, CategoryDAO categoryDAO, AuthorDAO authorDAO) {
        this(authService, bookDAO, categoryDAO, authorDAO, new ReservationService());
    }

    public BookService(AuthService authService, BookDAO bookDAO, CategoryDAO categoryDAO,
                       AuthorDAO authorDAO, ReservationService reservationService) {
        this.authService = authService;
        this.bookDAO = bookDAO;
        this.categoryDAO = categoryDAO;
        this.authorDAO = authorDAO;
        this.reservationService = reservationService;
    }
```

#### 2.3 Perbarui method `addCopy` dan `updateCopy` (baris 183–210):

**Sebelum:**
```java
    public BookCopy addCopy(int bookId, String barcode, ItemStatus status, String shelfLocation) {
        authService.requirePermission(Permission.MANAGE_COLLECTION);
        if (bookDAO.findById(bookId).isEmpty()) throw new IllegalArgumentException("Buku tidak ditemukan.");
        BookCopy copy = new BookCopy(bookId, barcode, status, shelfLocation);
        if (!isManualStatus(copy.getStatus()))
            throw new IllegalArgumentException("Eksemplar baru hanya boleh berstatus Tersedia, Rusak, atau Hilang.");
        if (bookDAO.barcodeExists(copy.getBarcode(), 0))
            throw new IllegalStateException("Barcode " + copy.getBarcode() + " sudah dipakai eksemplar lain.");
        return bookDAO.insertCopy(copy);
    }

    public void updateCopy(int copyId, String barcode, ItemStatus status, String shelfLocation) {
        authService.requirePermission(Permission.MANAGE_COLLECTION);
        BookCopy existing = bookDAO.findCopyById(copyId)
                .orElseThrow(() -> new IllegalArgumentException("Eksemplar tidak ditemukan."));
        BookCopy updated = new BookCopy(copyId, existing.getItemId(), barcode, status, shelfLocation);
        if (updated.getStatus() != existing.getStatus()) {
            if (!isManualStatus(existing.getStatus()))
                throw new IllegalStateException("Status eksemplar yang sedang "
                        + existing.getStatus().getLabel().toLowerCase()
                        + " diubah otomatis oleh proses pengembalian, bukan manual.");
            if (!isManualStatus(updated.getStatus()))
                throw new IllegalArgumentException("Status Dipinjam/Dicadangkan hanya diatur oleh proses peminjaman.");
        }
        if (bookDAO.barcodeExists(updated.getBarcode(), copyId))
            throw new IllegalStateException("Barcode " + updated.getBarcode() + " sudah dipakai eksemplar lain.");
        bookDAO.updateCopy(updated);
    }
```

**Ubah menjadi:**
```java
    public BookCopy addCopy(int bookId, String barcode, ItemStatus status, String shelfLocation) {
        authService.requirePermission(Permission.MANAGE_COLLECTION);
        if (bookDAO.findById(bookId).isEmpty()) throw new IllegalArgumentException("Buku tidak ditemukan.");
        BookCopy copy = new BookCopy(bookId, barcode, status, shelfLocation);
        if (!isManualStatus(copy.getStatus()))
            throw new IllegalArgumentException("Eksemplar baru hanya boleh berstatus Tersedia, Rusak, atau Hilang.");
        if (bookDAO.barcodeExists(copy.getBarcode(), 0))
            throw new IllegalStateException("Barcode " + copy.getBarcode() + " sudah dipakai eksemplar lain.");
        BookCopy saved = bookDAO.insertCopy(copy);
        if (saved.getStatus() == ItemStatus.AVAILABLE) {
            Long offeredReservationId = offerCopyToWaitingQueue(bookId, saved.getId());
            if (offeredReservationId != null) {
                saved.setStatus(ItemStatus.RESERVED);
            }
        }
        return saved;
    }

    public void updateCopy(int copyId, String barcode, ItemStatus status, String shelfLocation) {
        authService.requirePermission(Permission.MANAGE_COLLECTION);
        BookCopy existing = bookDAO.findCopyById(copyId)
                .orElseThrow(() -> new IllegalArgumentException("Eksemplar tidak ditemukan."));
        BookCopy updated = new BookCopy(copyId, existing.getItemId(), barcode, status, shelfLocation);
        if (updated.getStatus() != existing.getStatus()) {
            if (!isManualStatus(existing.getStatus()))
                throw new IllegalStateException("Status eksemplar yang sedang "
                        + existing.getStatus().getLabel().toLowerCase()
                        + " diubah otomatis oleh proses pengembalian, bukan manual.");
            if (!isManualStatus(updated.getStatus()))
                throw new IllegalArgumentException("Status Dipinjam/Dicadangkan hanya diatur oleh proses peminjaman.");
        }
        if (bookDAO.barcodeExists(updated.getBarcode(), copyId))
            throw new IllegalStateException("Barcode " + updated.getBarcode() + " sudah dipakai eksemplar lain.");
        bookDAO.updateCopy(updated);
        if (existing.getStatus() != ItemStatus.AVAILABLE && updated.getStatus() == ItemStatus.AVAILABLE) {
            offerCopyToWaitingQueue(existing.getItemId(), copyId);
        }
    }

    private Long offerCopyToWaitingQueue(int itemId, int copyId) {
        try {
            return reservationService.offerAvailableCopyIfWaiting(itemId, copyId);
        } catch (SQLException e) {
            throw new DataAccessException("Eksemplar tersimpan, tetapi gagal menawarkan ke antrean FIFO.", e);
        }
    }
```

---

### Langkah 3 — Edit `src/main/java/com/smartlib/ui/CopyManagerDialog.java`

Perbarui method `onAdd()` dan `onEdit()` (baris 70–96) agar Admin/Petugas langsung mendapat informasi ketika eksemplar yang baru ditambah/diperbaiki otomatis ditawarkan ke pengantre FIFO:

**Sebelum:**
```java
    private void onAdd() {
        JTextField tfBarcode = new JTextField(18);
        JComboBox<ItemStatus> cbStatus = new JComboBox<>(
                new ItemStatus[]{ItemStatus.AVAILABLE, ItemStatus.DAMAGED, ItemStatus.LOST});
        JTextField tfShelf = new JTextField(18);
        JPanel form = UiKit.form("Barcode", tfBarcode, "Status", cbStatus, "Lokasi rak", tfShelf);
        if (UiKit.editDialog(this, "Tambah Eksemplar", form, () ->
                service.addCopy(book.getId(), tfBarcode.getText(), (ItemStatus) cbStatus.getSelectedItem(),
                        tfShelf.getText()))) {
            reload();
        }
    }

    private void onEdit() {
        BookCopy copy = selected();
        if (copy == null) return;
        JTextField tfBarcode = new JTextField(copy.getBarcode(), 18);
        JComboBox<ItemStatus> cbStatus = new JComboBox<>(ItemStatus.values());
        cbStatus.setSelectedItem(copy.getStatus());
        JTextField tfShelf = new JTextField(copy.getShelfLocation(), 18);
        JPanel form = UiKit.form("Barcode", tfBarcode, "Status", cbStatus, "Lokasi rak", tfShelf);
        if (UiKit.editDialog(this, "Ubah Eksemplar", form, () ->
                service.updateCopy(copy.getId(), tfBarcode.getText(), (ItemStatus) cbStatus.getSelectedItem(),
                        tfShelf.getText()))) {
            reload();
        }
    }
```

**Ubah menjadi:**
```java
    private void onAdd() {
        JTextField tfBarcode = new JTextField(18);
        JComboBox<ItemStatus> cbStatus = new JComboBox<>(
                new ItemStatus[]{ItemStatus.AVAILABLE, ItemStatus.DAMAGED, ItemStatus.LOST});
        JTextField tfShelf = new JTextField(18);
        JPanel form = UiKit.form("Barcode", tfBarcode, "Status", cbStatus, "Lokasi rak", tfShelf);
        BookCopy[] added = new BookCopy[1];
        if (UiKit.editDialog(this, "Tambah Eksemplar", form, () ->
                added[0] = service.addCopy(book.getId(), tfBarcode.getText(), (ItemStatus) cbStatus.getSelectedItem(),
                        tfShelf.getText()))) {
            reload();
            if (added[0] != null && added[0].getStatus() == ItemStatus.RESERVED) {
                UiKit.info(this, "Eksemplar baru berhasil ditambahkan dan langsung dialokasikan "
                        + "(Dicadangkan / RESERVED) untuk anggota pada antrean FIFO terdepan (batas 24 jam).");
            }
        }
    }

    private void onEdit() {
        BookCopy copy = selected();
        if (copy == null) return;
        JTextField tfBarcode = new JTextField(copy.getBarcode(), 18);
        JComboBox<ItemStatus> cbStatus = new JComboBox<>(ItemStatus.values());
        cbStatus.setSelectedItem(copy.getStatus());
        JTextField tfShelf = new JTextField(copy.getShelfLocation(), 18);
        JPanel form = UiKit.form("Barcode", tfBarcode, "Status", cbStatus, "Lokasi rak", tfShelf);
        if (UiKit.editDialog(this, "Ubah Eksemplar", form, () ->
                service.updateCopy(copy.getId(), tfBarcode.getText(), (ItemStatus) cbStatus.getSelectedItem(),
                        tfShelf.getText()))) {
            reload();
            boolean offered = copies.stream()
                    .anyMatch(c -> c.getId() == copy.getId() && c.getStatus() == ItemStatus.RESERVED);
            if (cbStatus.getSelectedItem() == ItemStatus.AVAILABLE && offered) {
                UiKit.info(this, "Eksemplar yang kini tersedia langsung dialokasikan "
                        + "(Dicadangkan / RESERVED) untuk anggota pada antrean FIFO terdepan (batas 24 jam).");
            }
        }
    }
```

---

## 5. Pengujian Lokal (Novita)

1. Jalankan kompilasi & unit test:
   ```bash
   mvn clean test
   ```
2. Uji skenario **Tambah Stok Baru** di aplikasi:
   - Pilih buku yang hanya punya **1 eksemplar** dan sedang berstatus **`BORROWED`**.
   - Login sebagai **Anggota**, ajukan antrean untuk buku tersebut → cek di menu **Status Antrean Saya**, statusnya **`WAITING`**.
   - Login sebagai **Admin / Petugas**, buka **Kelola Koleksi → Kelola Eksemplar → Tambah Eksemplar** dengan status **`Tersedia` (`AVAILABLE`)**.
   - **Hasil yang diharapkan:**
     - Muncul pesan bahwa eksemplar baru langsung dialokasikan (**Dicadangkan / `RESERVED`**) untuk antrean terdepan.
     - Di tabel eksemplar, status eksemplar baru otomatis **`Dicadangkan`**.
     - Di menu **Antrean Buku** (Admin/Petugas) dan **Status Antrean Saya** (Anggota), status antrean otomatis berubah dari **`WAITING`** menjadi **`OFFERED`** dengan batas waktu pengambilan **24 jam**, dan sudah bisa langsung diproses lewat tombol **Terima Penawaran & Pinjam**.
3. Uji skenario **Ubah Eksemplar Rusak → Tersedia**:
   - Jika buku punya antrean `WAITING` dan ada eksemplar `DAMAGED` yang diubah menjadi `AVAILABLE`, pastikan eksemplar tersebut juga otomatis berubah menjadi `RESERVED` dan antrean pertama menjadi `OFFERED`.
4. Uji skenario **Tanpa Antrean**:
   - Tambah eksemplar `AVAILABLE` pada buku yang **tidak punya antrean** → status tetap `Tersedia` (`AVAILABLE`) seperti biasa tanpa popup penawaran.

---

## 6. Commit, Push & Pull Request ke GitHub (Novita)

```bash
git status
git add src/main/java/com/smartlib/service/ReservationService.java \
        src/main/java/com/smartlib/service/BookService.java \
        src/main/java/com/smartlib/ui/CopyManagerDialog.java
git commit -m "fix(reservation): tawarkan otomatis ke antrean WAITING saat stok eksemplar baru tersedia"
git push -u origin fix/auto-offer-on-copy-available
```

Setelah push selesai, buka repository GitHub dan buat **Pull Request** dari `fix/auto-offer-on-copy-available` ke `master`.
