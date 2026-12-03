# PANDUAN PERBAIKAN REVIEW FITUR ANTREAN BUKU (FIFO)
## SmartLib — Pembagian Tugas Morris & Royceyana

**Target Branch:** `master`  
**Status:** Siap dikerjakan masing-masing anggota pada branch terpisah lalu di-push ke GitHub (Pull Request)

---

## 1. Ringkasan Temuan Review & Pembagian Tugas

Dokumen ini membagi penyelesaian 2 temuan review secara merata kepada **Royceyana** dan **Morris** dengan **file yang sepenuhnya terpisah**, sehingga **bebas konflik (*zero merge conflict*)** saat digabungkan ke branch `master`.

| Anggota | Branch Git | Temuan Review yang Diselesaikan | File yang Diubah |
|---|---|---|---|
| **Royceyana** *(Royceyana Yosephine Silaban)* | `feat/reservation-admin-ui` | Menu **Antrean Buku** untuk Admin & Petugas masih input ID manual | `src/main/java/com/smartlib/ui/ReservationFrame.java` |
| **Morris** *(Morris Vincent A. Situmorang)* | `fix/reservation-status-validation` | Buku berstatus **Dicadangkan (`RESERVED`)** atau **Rusak (`DAMAGED`) / Hilang (`LOST`)** masih bisa diajukan antrean | `src/main/java/com/smartlib/dao/ReservationDAO.java`<br>`src/main/java/com/smartlib/service/ReservationService.java`<br>`src/main/java/com/smartlib/ui/BookDetailDialog.java` |

---

## 2. Panduan untuk Royceyana — Perombakan UI Antrean Admin & Petugas

### A. Akar Masalah
Pada [ReservationFrame.java](../src/main/java/com/smartlib/ui/ReservationFrame.java), seluruh input masih berupa 4 `JTextField` manual (`ID Anggota`, `ID Judul/Koleksi`, `ID Antrean`, dan `ID User Petugas`). Admin dan Petugas terpaksa menghafal/menebak ID dari database, berbeda dengan `LoanFrame` (dropdown) dan `ReturnFrame` (tabel interaktif).

### B. Solusi yang Diterapkan
Merombak `ReservationFrame.java` agar tidak ada lagi input ID manual:
1. **Petugas Pemroses otomatis** dari sesi login (`AuthService.getInstance().getCurrentUser()`) dalam mode *read-only*.
2. **Dropdown Anggota (`JComboBox`)** menampilkan seluruh anggota `ACTIVE`.
3. **Dropdown Judul Buku (`JComboBox`)** hanya menampilkan judul buku yang layak diantrekan (tidak ada eksemplar `AVAILABLE`, tidak ada `RESERVED`, dan minimal 1 eksemplar sedang `BORROWED`).
4. **Tabel Interaktif (`JTable`)** menampilkan seluruh antrean aktif (`WAITING` & `OFFERED`) lengkap dengan fitur **Filter/Cari**, **Posisi Antrean**, **Status**, dan **Batas Waktu Pengambilan**.
5. Tombol **Terima Penawaran & Pinjam**, **Batalkan Antrean Terpilih**, dan **Proses Penawaran Kedaluwarsa** cukup dilakukan dengan memilih baris pada tabel (tanpa mengetik ID).

### C. Langkah Persiapan Git (Royceyana)
Jalankan perintah berikut di terminal proyek:
```bash
git checkout master
git pull origin master
git checkout -b feat/reservation-admin-ui
```

### D. Langkah Perubahan Kode
Buka file `src/main/java/com/smartlib/ui/ReservationFrame.java`, lalu **ganti seluruh isinya** dengan kode berikut:

```java
package com.smartlib.ui;

import com.smartlib.config.DatabaseConnection;
import com.smartlib.exception.BusinessRuleException;
import com.smartlib.model.BorrowReceipt;
import com.smartlib.model.ReservationReceipt;
import com.smartlib.model.User;
import com.smartlib.service.AuthService;
import com.smartlib.service.LoanService;
import com.smartlib.service.ReservationService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Form pengelolaan antrean peminjaman buku (FIFO) untuk Admin & Petugas.
 * Menggunakan dropdown anggota & judul buku layak antre serta tabel antrean aktif
 * tanpa input ID manual.
 * Dikerjakan oleh: Royceyana Yosephine Silaban
 */
public class ReservationFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private record MemberItem(long id, String code, String name) {
        @Override
        public String toString() {
            return "[" + code + "] " + name;
        }
    }

    private record BookItem(long id, String title, int borrowedCount) {
        @Override
        public String toString() {
            return title + " (" + borrowedCount + " dipinjam)";
        }
    }

    private record ReservationRow(
            long reservationId,
            long memberId,
            String memberDisplay,
            String bookTitle,
            String status
    ) { }

    private final JTextField tfStaff = new JTextField(20);
    private final JComboBox<MemberItem> cbMember = new JComboBox<>();
    private final JComboBox<BookItem> cbBook = new JComboBox<>();
    private final JTextField tfSearch = new JTextField(20);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID Antrean", "Anggota", "Judul Buku", "Waktu Pengajuan", "Posisi / Giliran", "Status", "Batas Ambil"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
    private final JLabel lblSelected = new JLabel("Pilih baris antrean pada tabel untuk menerima penawaran atau membatalkan.");

    private final List<ReservationRow> activeRows = new ArrayList<>();
    private final ReservationService reservationService = new ReservationService();
    private final LoanService loanService = new LoanService();
    private long currentStaffId = 1;

    public ReservationFrame() {
        super("SmartLib — Kelola Antrean Buku (FIFO)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 580);
        setMinimumSize(new Dimension(860, 500));
        setLocationRelativeTo(null);

        initStaffInfo();
        initLayout();
        loadAllData();
    }

    private void initStaffInfo() {
        User u = AuthService.getInstance().getCurrentUser().orElse(null);
        if (u != null) {
            currentStaffId = u.getId();
            tfStaff.setText(u.getFullName() + " (ID: " + u.getId() + ")");
        } else {
            currentStaffId = 1;
            tfStaff.setText("Petugas (ID: 1)");
        }
        tfStaff.setEditable(false);
        tfStaff.setBackground(new Color(240, 240, 240));
    }

    private void initLayout() {
        // ===== PANEL ATAS: FORM TAMBAH ANTREAN BARU =====
        JPanel addPanel = new JPanel(new GridBagLayout());
        addPanel.setBorder(BorderFactory.createTitledBorder("Daftarkan Anggota ke Antrean Baru"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 8, 5, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; c.weightx = 0;
        addPanel.add(new JLabel("Petugas:"), c);
        c.gridx = 1; c.weightx = 1.0;
        addPanel.add(tfStaff, c);

        c.gridx = 2; c.weightx = 0;
        addPanel.add(new JLabel("Pilih Anggota:"), c);
        c.gridx = 3; c.weightx = 1.0;
        addPanel.add(cbMember, c);

        c.gridx = 0; c.gridy = 1; c.weightx = 0;
        addPanel.add(new JLabel("Judul Buku (Sedang Dipinjam):"), c);
        c.gridx = 1; c.gridwidth = 2; c.weightx = 1.0;
        addPanel.add(cbBook, c);

        JButton btnJoin = UiKit.accentButton("+ Masuk Antrean", new Color(25, 118, 210));
        btnJoin.addActionListener(e -> joinQueue());
        c.gridx = 3; c.gridwidth = 1; c.weightx = 0;
        addPanel.add(btnJoin, c);

        // ===== PANEL FILTER TABEL =====
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filterPanel.add(new JLabel("Cari Antrean (Anggota / Judul / Status):"));
        filterPanel.add(tfSearch);
        JButton btnFilter = new JButton("Filter");
        btnFilter.addActionListener(e -> applyFilter());
        JButton btnReset = new JButton("Reset");
        btnReset.addActionListener(e -> {
            tfSearch.setText("");
            sorter.setRowFilter(null);
        });
        JButton btnRefresh = new JButton("⟳ Muat Ulang");
        btnRefresh.addActionListener(e -> loadAllData());
        tfSearch.addActionListener(e -> applyFilter());

        filterPanel.add(btnFilter);
        filterPanel.add(btnReset);
        filterPanel.add(btnRefresh);

        JPanel topContainer = new JPanel(new BorderLayout(0, 4));
        topContainer.setBorder(BorderFactory.createEmptyBorder(10, 12, 4, 12));
        topContainer.add(addPanel, BorderLayout.NORTH);
        topContainer.add(filterPanel, BorderLayout.SOUTH);

        // ===== PANEL TENGAH: TABEL ANTREAN AKTIF =====
        table.setRowSorter(sorter);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateSelectionLabel();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 12, 0, 12),
                BorderFactory.createTitledBorder("Daftar Antrean Aktif (WAITING & OFFERED)")
        ));

        // ===== PANEL BAWAH: INFO TERPILIH & TOMBOL AKSI =====
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        lblSelected.setFont(lblSelected.getFont().deriveFont(Font.BOLD, 12f));
        bottomPanel.add(lblSelected, BorderLayout.NORTH);

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnExpire = UiKit.accentButton("⏱ Proses Kedaluwarsa (>24 Jam)", new Color(117, 117, 117));
        btnExpire.addActionListener(e -> processExpired());

        JButton btnCancel = UiKit.accentButton("✕ Batalkan Antrean Terpilih", new Color(198, 40, 40));
        btnCancel.addActionListener(e -> cancelSelectedQueue());

        JButton btnAccept = UiKit.accentButton("✓ Terima Penawaran & Pinjam", new Color(46, 125, 50));
        btnAccept.addActionListener(e -> acceptSelectedOffer());

        actionButtons.add(btnExpire);
        actionButtons.add(btnCancel);
        actionButtons.add(btnAccept);
        bottomPanel.add(actionButtons, BorderLayout.SOUTH);

        add(topContainer, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void applyFilter() {
        String text = tfSearch.getText().trim();
        if (text.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
        }
    }

    private void loadAllData() {
        loadDropdowns();
        loadActiveReservations();
    }

    private void loadDropdowns() {
        cbMember.removeAllItems();
        cbBook.removeAllItems();

        String sqlMembers = "SELECT m.id, m.member_code, m.full_name "
                + "FROM members m "
                + "LEFT JOIN users u ON u.id = m.user_id "
                + "WHERE m.status = 'ACTIVE' AND (u.status IS NULL OR u.status = 'ACTIVE') "
                + "ORDER BY m.member_code ASC";

        // Hanya judul buku yang layak diantrekan: tidak ada AVAILABLE, tidak ada RESERVED, dan ada BORROWED
        String sqlBooks = "SELECT i.id, i.title, "
                + "       SUM(CASE WHEN c.status = 'BORROWED' THEN 1 ELSE 0 END) AS borrowed_cnt "
                + "FROM library_items i "
                + "JOIN item_copies c ON c.item_id = i.id "
                + "WHERE i.item_type = 'BUKU' "
                + "GROUP BY i.id, i.title "
                + "HAVING SUM(CASE WHEN c.status = 'AVAILABLE' THEN 1 ELSE 0 END) = 0 "
                + "   AND SUM(CASE WHEN c.status = 'RESERVED' THEN 1 ELSE 0 END) = 0 "
                + "   AND SUM(CASE WHEN c.status = 'BORROWED' THEN 1 ELSE 0 END) > 0 "
                + "ORDER BY i.title ASC";

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlMembers);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cbMember.addItem(new MemberItem(
                            rs.getLong("id"),
                            rs.getString("member_code"),
                            rs.getString("full_name")));
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlBooks);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cbBook.addItem(new BookItem(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getInt("borrowed_cnt")));
                }
            }
        } catch (SQLException ex) {
            showError("Gagal memuat daftar anggota / buku: " + ex.getMessage());
        }
    }

    private void loadActiveReservations() {
        tableModel.setRowCount(0);
        activeRows.clear();

        String sql = "SELECT r.id AS reservation_id, r.member_id, m.member_code, m.full_name, "
                + "       i.title, r.requested_at, r.status, r.expires_at, "
                + "       (SELECT COUNT(*) FROM reservations w "
                + "        WHERE w.item_id = r.item_id AND w.status = 'WAITING' "
                + "          AND (w.requested_at < r.requested_at "
                + "               OR (w.requested_at = r.requested_at AND w.id <= r.id))) AS queue_pos "
                + "FROM reservations r "
                + "JOIN members m ON m.id = r.member_id "
                + "JOIN library_items i ON i.id = r.item_id "
                + "WHERE r.status IN ('WAITING', 'OFFERED') "
                + "ORDER BY CASE WHEN r.status = 'OFFERED' THEN 0 ELSE 1 END, "
                + "         r.requested_at ASC, r.id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                long resId = rs.getLong("reservation_id");
                long memberId = rs.getLong("member_id");
                String memberDisplay = rs.getString("member_code") + " - " + rs.getString("full_name");
                String title = rs.getString("title");
                Timestamp reqAt = rs.getTimestamp("requested_at");
                String status = rs.getString("status");
                Timestamp expAt = rs.getTimestamp("expires_at");
                int pos = rs.getInt("queue_pos");

                String reqText = reqAt != null ? reqAt.toLocalDateTime().format(FMT) : "-";
                String posText = "WAITING".equalsIgnoreCase(status) ? "Urutan ke-" + pos : "⭐ Siap Diambil";
                String expText = expAt != null ? expAt.toLocalDateTime().format(FMT) + " WIB" : "Menunggu giliran";

                activeRows.add(new ReservationRow(resId, memberId, memberDisplay, title, status));
                tableModel.addRow(new Object[]{resId, memberDisplay, title, reqText, posText, status, expText});
            }
            updateSelectionLabel();
        } catch (SQLException ex) {
            showError("Gagal memuat daftar antrean aktif: " + ex.getMessage());
        }
    }

    private ReservationRow getSelectedReservation() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= activeRows.size()) return null;
        return activeRows.get(modelRow);
    }

    private void updateSelectionLabel() {
        ReservationRow row = getSelectedReservation();
        if (row == null) {
            lblSelected.setText("Pilih baris antrean pada tabel untuk menerima penawaran atau membatalkan.");
        } else {
            lblSelected.setText("<html>Terpilih: <b>#" + row.reservationId() + "</b> — "
                    + row.memberDisplay() + " | Buku: <b>" + row.bookTitle()
                    + "</b> | Status: <b>" + row.status() + "</b></html>");
        }
    }

    private void joinQueue() {
        MemberItem member = (MemberItem) cbMember.getSelectedItem();
        BookItem book = (BookItem) cbBook.getSelectedItem();
        if (member == null) {
            showError("Pilih anggota terlebih dahulu.");
            return;
        }
        if (book == null) {
            showError("Tidak ada judul buku yang memenuhi syarat antrean saat ini.\n"
                    + "Antrean hanya berlaku untuk buku yang stoknya habis karena sedang dipinjam (bukan dicadangkan/rusak/hilang).");
            return;
        }

        try {
            ReservationReceipt receipt = reservationService.requestReservation(member.id(), book.id());
            JOptionPane.showMessageDialog(this,
                    "Berhasil masuk antrean.\n"
                            + "Anggota        : " + member + "\n"
                            + "Judul Buku     : " + book.title() + "\n"
                            + "ID Antrean     : #" + receipt.reservationId() + "\n"
                            + "Posisi Antrean : Urutan ke-" + receipt.queuePosition(),
                    "Antrean Berhasil", JOptionPane.INFORMATION_MESSAGE);
            loadAllData();
        } catch (BusinessRuleException ex) {
            showError(ex.getMessage());
        } catch (Exception ex) {
            showError("Gagal membuat antrean: " + ex.getMessage());
        }
    }

    private void acceptSelectedOffer() {
        ReservationRow selected = getSelectedReservation();
        if (selected == null) {
            showError("Pilih baris antrean berstatus OFFERED pada tabel terlebih dahulu.");
            return;
        }
        if (!"OFFERED".equalsIgnoreCase(selected.status())) {
            showError("Hanya antrean berstatus OFFERED (siap diambil) yang dapat diproses menjadi peminjaman.\n"
                    + "Status saat ini: " + selected.status());
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Konfirmasi peminjaman dari penawaran antrean?\n\n"
                        + "ID Antrean : #" + selected.reservationId() + "\n"
                        + "Anggota    : " + selected.memberDisplay() + "\n"
                        + "Judul Buku : " + selected.bookTitle(),
                "Terima Penawaran & Pinjam", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            BorrowReceipt receipt = loanService.borrowReserved(
                    selected.memberId(), selected.reservationId(), currentStaffId);
            JOptionPane.showMessageDialog(this,
                    "Penawaran berhasil diproses menjadi peminjaman!\n\n"
                            + "Anggota      : " + selected.memberDisplay() + "\n"
                            + "Judul Buku   : " + selected.bookTitle() + "\n"
                            + "ID Transaksi : #" + receipt.loanId() + "\n"
                            + "Jatuh Tempo  : " + receipt.dueDate(),
                    "Penawaran Diterima", JOptionPane.INFORMATION_MESSAGE);
            loadAllData();
        } catch (BusinessRuleException ex) {
            showError(ex.getMessage());
        } catch (Exception ex) {
            showError("Gagal memproses penawaran: " + ex.getMessage());
        }
    }

    private void cancelSelectedQueue() {
        ReservationRow selected = getSelectedReservation();
        if (selected == null) {
            showError("Pilih baris antrean pada tabel yang ingin dibatalkan.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Batalkan antrean berikut?\n\n"
                        + "ID Antrean : #" + selected.reservationId() + "\n"
                        + "Anggota    : " + selected.memberDisplay() + "\n"
                        + "Judul Buku : " + selected.bookTitle() + "\n"
                        + "Status     : " + selected.status(),
                "Konfirmasi Pembatalan Antrean", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            reservationService.cancelReservation(selected.memberId(), selected.reservationId());
            JOptionPane.showMessageDialog(this, "Antrean #" + selected.reservationId() + " berhasil dibatalkan.");
            loadAllData();
        } catch (BusinessRuleException ex) {
            showError(ex.getMessage());
        } catch (Exception ex) {
            showError("Gagal membatalkan antrean: " + ex.getMessage());
        }
    }

    private void processExpired() {
        try {
            int total = reservationService.processExpiredOffers();
            JOptionPane.showMessageDialog(this, total + " penawaran kedaluwarsa diproses.");
            loadAllData();
        } catch (Exception ex) {
            showError("Gagal memproses penawaran kedaluwarsa: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Antrean Buku", JOptionPane.WARNING_MESSAGE);
    }
}
```

### E. Pengujian Lokal (Royceyana)
1. Jalankan build & unit test:
   ```bash
   mvn test
   ```
2. Jalankan aplikasi, login sebagai **Admin** dan **Petugas**, lalu buka menu **📌 Antrean Buku**:
   - Pastikan **tidak ada lagi input ID manual** (`Petugas` otomatis read-only, pilih `Anggota` dan `Judul Buku` lewat dropdown).
   - Uji tambah antrean lewat tombol **+ Masuk Antrean** → baris langsung muncul di tabel.
   - Uji pencarian/filter pada tabel.
   - Uji klik baris berstatus `WAITING` → tekan **Batalkan Antrean Terpilih** → baris hilang dari daftar aktif.
   - Uji klik baris berstatus `OFFERED` → tekan **Terima Penawaran & Pinjam** → berhasil menjadi transaksi peminjaman.
   - Uji tombol **Proses Kedaluwarsa (>24 Jam)** → berjalan tanpa error dan tabel ter-refresh.

### F. Commit & Push ke GitHub (Royceyana)
```bash
git status
git add src/main/java/com/smartlib/ui/ReservationFrame.java
git commit -m "feat(ui): ubah form antrean admin dan petugas dari input manual ke tabel dan dropdown"
git push -u origin feat/reservation-admin-ui
```
Setelah push berhasil, buka repository GitHub dan buat **Pull Request** dari `feat/reservation-admin-ui` ke `master`.

---

## 3. Panduan untuk Morris — Validasi Status Buku (`RESERVED`, `DAMAGED`, `LOST`) pada Antrean

### A. Akar Masalah
1. Di **UI** (`BookDetailDialog.java` baris 66), tombol **"📌 Ajukan Antrean"** muncul selama `availableCopies == 0 && totalCopies > 0` tanpa memeriksa apakah buku tersebut benar-benar sedang `BORROWED` atau justru berstatus `RESERVED` / `DAMAGED` / `LOST`.
2. Di **Backend** (`ReservationService.java` baris 27–29), validasi hanya menolak jika `hasAvailableCopy(...) == true`. Buku yang seluruh eksemplarnya `DAMAGED`/`LOST` atau sedang `RESERVED` tetap lolos masuk database.

### B. Aturan Validasi yang Ditegakkan

| Kondisi Eksemplar Judul Buku | Boleh Ajukan Antrean? | Pesan / Perilaku Sistem |
|---|---|---|
| Ada minimal 1 eksemplar `AVAILABLE` | **Tidak** | *"Buku masih tersedia. Silakan ajukan peminjaman langsung."* |
| Ada eksemplar `RESERVED` (Dicadangkan) | **Tidak** | *"Buku sedang dalam status Dicadangkan (RESERVED) sehingga tidak dapat diajukan antrean."* |
| Tidak ada `AVAILABLE`, tidak ada `RESERVED`, tidak ada `BORROWED` (semua `DAMAGED` / `LOST` atau belum ada eksemplar) | **Tidak** | *"Buku tidak dapat diajukan antrean karena tidak ada eksemplar yang sedang dipinjam (eksemplar berstatus rusak, hilang, atau kosong)."* |
| Tidak ada `AVAILABLE`, tidak ada `RESERVED`, dan minimal 1 `BORROWED` | **Ya** | Tombol **"📌 Ajukan Antrean"** tampil di `BookDetailDialog` dan transaksi antrean diterima di `ReservationService`. |

### C. Langkah Persiapan Git (Morris)
Jalankan perintah berikut di terminal proyek:
```bash
git checkout master
git pull origin master
git checkout -b fix/reservation-status-validation
```

### D. Langkah Perubahan Kode

#### Langkah 1 — Edit `src/main/java/com/smartlib/dao/ReservationDAO.java`
Tambahkan dua method helper `hasReservedCopy` dan `hasBorrowedCopy` tepat di bawah method `hasAvailableCopy` (sekitar baris 28):

```java
    public static boolean hasReservedCopy(Connection connection, long itemId) throws SQLException {
        String sql = "SELECT EXISTS(SELECT 1 FROM item_copies WHERE item_id = ? AND status = 'RESERVED')";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, itemId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getBoolean(1); }
        }
    }

    public static boolean hasBorrowedCopy(Connection connection, long itemId) throws SQLException {
        String sql = "SELECT EXISTS(SELECT 1 FROM item_copies WHERE item_id = ? AND status = 'BORROWED')";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, itemId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getBoolean(1); }
        }
    }
```

#### Langkah 2 — Edit `src/main/java/com/smartlib/service/ReservationService.java`
Pada method `requestReservation(long memberId, long itemId)` (baris 27–32):

**Sebelum:**
```java
                if (ReservationDAO.hasAvailableCopy(connection, itemId)) {
                    throw new BusinessRuleException("Buku masih tersedia. Silakan ajukan peminjaman langsung.");
                }
                if (ReservationDAO.hasActiveReservation(connection, memberId, itemId)) {
                    throw new BusinessRuleException("Anda sudah memiliki antrean aktif untuk judul buku ini.");
                }
```

**Ubah menjadi:**
```java
                if (ReservationDAO.hasAvailableCopy(connection, itemId)) {
                    throw new BusinessRuleException("Buku masih tersedia. Silakan ajukan peminjaman langsung.");
                }
                if (ReservationDAO.hasReservedCopy(connection, itemId)) {
                    throw new BusinessRuleException(
                            "Buku sedang dalam status Dicadangkan (RESERVED) sehingga tidak dapat diajukan antrean.");
                }
                if (!ReservationDAO.hasBorrowedCopy(connection, itemId)) {
                    throw new BusinessRuleException(
                            "Buku tidak dapat diajukan antrean karena tidak ada eksemplar yang sedang dipinjam (eksemplar berstatus rusak, hilang, atau kosong).");
                }
                if (ReservationDAO.hasActiveReservation(connection, memberId, itemId)) {
                    throw new BusinessRuleException("Anda sudah memiliki antrean aktif untuk judul buku ini.");
                }
```

#### Langkah 3 — Edit `src/main/java/com/smartlib/ui/BookDetailDialog.java`
1. Tambahkan import `ItemStatus` di bagian atas file (sekitar baris 3):
   ```java
   import com.smartlib.enums.ItemStatus;
   ```
2. Ganti blok tombol antrean pada baris 65–102:

**Sebelum:**
```java
        // Tombol Reservasi / Antrean jika stok habis
        if (summary.availableCopies() == 0 && summary.totalCopies() > 0) {
            JButton btnQueue = UiKit.accentButton("📌 Ajukan Antrean", new Color(0xE65100));
            ...
            actionRow.add(btnQueue);
        }
```

**Ubah menjadi:**
```java
        // Antrean hanya dibuka bila stok habis karena sedang dipinjam (bukan dicadangkan/rusak/hilang)
        boolean hasAvailable = summary.availableCopies() > 0;
        boolean hasBorrowed = summary.borrowedCopies() > 0;
        boolean hasReserved = copies.stream().anyMatch(c -> c.getStatus() == ItemStatus.RESERVED);
        boolean canQueue = !hasAvailable && !hasReserved && hasBorrowed;

        if (canQueue) {
            JButton btnQueue = UiKit.accentButton("📌 Ajukan Antrean", new Color(0xE65100));
            btnQueue.addActionListener(e -> {
                Optional<User> currentUser = AuthService.getInstance().getCurrentUser();
                if (currentUser.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Silakan login terlebih dahulu.");
                    return;
                }
                User u = currentUser.get();
                MemberService memberService = new MemberService();
                Optional<Member> memberOpt = memberService.getMemberByUserId(u.getId());
                if (memberOpt.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog,
                            "Akun Anda belum ditautkan ke profil Anggota perpustakaan. Hubungi petugas.",
                            "Perhatian", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(dialog,
                        "Buku saat ini sedang habis dipinjam.\nApakah Anda ingin masuk ke dalam antrean (FIFO) untuk judul:\n\""
                                + b.getTitle() + "\"?",
                        "Konfirmasi Antrean", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        ReservationService reservationService = new ReservationService();
                        ReservationReceipt receipt = reservationService.requestReservation(memberOpt.get().getId(), b.getId());
                        JOptionPane.showMessageDialog(dialog,
                                "Berhasil masuk antrean!\nNomor ID Antrean: " + receipt.reservationId()
                                        + "\nPosisi antrean saat ini: " + receipt.queuePosition(),
                                "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog, "Gagal masuk antrean: " + ex.getMessage(),
                                "Peringatan", JOptionPane.WARNING_MESSAGE);
                    }
                }
            });
            actionRow.add(btnQueue);
        } else if (!hasAvailable) {
            String infoText;
            if (hasReserved) {
                infoText = "Antrean tidak dibuka: eksemplar sedang dicadangkan.";
            } else if (summary.totalCopies() == 0) {
                infoText = "Antrean tidak tersedia: belum ada eksemplar fisik.";
            } else {
                infoText = "Antrean tidak tersedia: eksemplar berstatus rusak/hilang.";
            }
            JLabel lblInfo = new JLabel(infoText);
            lblInfo.setForeground(new Color(180, 60, 40));
            lblInfo.setFont(lblInfo.getFont().deriveFont(Font.ITALIC, 12f));
            actionRow.add(lblInfo);
        }
```

### E. Pengujian Lokal (Morris)
1. Jalankan build & unit test:
   ```bash
   mvn test
   ```
2. Uji seluruh skenario di aplikasi (login sebagai **Anggota** lalu buka **Katalog Buku → Detail Buku**):
   - **Buku dengan eksemplar `DAMAGED` (Rusak) saja:** tombol **Ajukan Antrean** **tidak muncul**, tampil keterangan *"Antrean tidak tersedia: eksemplar berstatus rusak/hilang."*
   - **Buku dengan eksemplar `LOST` (Hilang) saja:** tombol **Ajukan Antrean** **tidak muncul**.
   - **Buku dengan eksemplar `RESERVED` (Dicadangkan):** tombol **Ajukan Antrean** **tidak muncul**, tampil keterangan *"Antrean tidak dibuka: eksemplar sedang dicadangkan."*
   - **Buku dengan seluruh eksemplar `BORROWED` (Dipinjam):** tombol **Ajukan Antrean** **muncul** dan berhasil masuk antrean FIFO.
   - **Uji validasi backend:** coba panggil antrean lewat menu petugas/service untuk buku `DAMAGED` atau `RESERVED` → sistem menolak dengan pesan `BusinessRuleException` yang sesuai.

### F. Commit & Push ke GitHub (Morris)
```bash
git status
git add src/main/java/com/smartlib/dao/ReservationDAO.java \
        src/main/java/com/smartlib/service/ReservationService.java \
        src/main/java/com/smartlib/ui/BookDetailDialog.java
git commit -m "fix(reservation): tolak pengajuan antrean untuk buku berstatus RESERVED, DAMAGED, dan LOST"
git push -u origin fix/reservation-status-validation
```
Setelah push berhasil, buka repository GitHub dan buat **Pull Request** dari `fix/reservation-status-validation` ke `master`.

---

## 4. Merge & Verifikasi Akhir Gabungan

Karena Royceyana hanya menyentuh `ReservationFrame.java` dan Morris hanya menyentuh `ReservationDAO.java`, `ReservationService.java`, serta `BookDetailDialog.java`, kedua Pull Request **dapat di-merge ke `master` dalam urutan mana saja tanpa konflik**.

Setelah keduanya di-merge ke `master`, lakukan verifikasi akhir:
```bash
git checkout master
git pull origin master
mvn clean test
```
Lalu cek cepat di aplikasi:
1. **Admin / Petugas → Antrean Buku:** tidak ada lagi input ID manual, dropdown buku otomatis hanya menampilkan buku yang sedang `BORROWED` (bukan `RESERVED`/`DAMAGED`/`LOST`).
2. **Anggota → Katalog Buku → Detail Buku:** tombol antrean hanya muncul pada buku yang habis karena sedang dipinjam (`BORROWED`).
