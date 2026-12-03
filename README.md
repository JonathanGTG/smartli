# 📚 SmartLib — Sistem Informasi Manajemen Perpustakaan

**SmartLib (*Smart Library Management System*)** adalah aplikasi desktop manajemen perpustakaan berbasis **Java 17 (Java Swing)** dan **MySQL (JDBC)** yang dirancang dengan mekanisme **Antrean Peminjaman *First In, First Out* (FIFO)** berbatas penawaran 24 jam, kontrol akses berbasis peran (**RBAC**), serta **perhitungan denda keterlambatan otomatis**.

Proyek ini disusun untuk memenuhi Tugas Besar mata kuliah **Pemrograman Berorientasi Objek Lanjutan (PBOL)**.

---

## 👥 Identitas Kelompok (Kelompok 6 — KOM C)

- **Mata Kuliah:** Pemrograman Berorientasi Objek Lanjutan (PBOL)
- **Dosen Pengampu:** Umaya Ramadhani Putri Nasution, S.TI., M.Kom.
- **Program Studi:** Teknologi Informasi — Fakultas Ilmu Komputer dan Teknologi Informasi, Universitas Sumatera Utara (2026)

| No | Nama Lengkap | NIM | Peran | GitHub / Kontributor |
|:--:|---|:--:|---|---|
| 1 | **Royceyana Yosephine Silaban** | `251402042` | Anggota Tim | `Royceyana` |
| 2 | **Jonathan Mulianta Brema Ginting Suka** | `251402057` | **Project Manager** | `JonathanGTG` |
| 3 | **Deby Yasmin Nabila** | `251402060` | Anggota Tim | `abcdeby` |
| 4 | **Novita Barti Br Barus** | `251402115` | Anggota Tim | `novtbrtiii` |
| 5 | **Morris Vincent Abbiel Situmorang** | `251402139` | Anggota Tim | `morris` |

---

## 🛠️ Pembagian Tugas Anggota Kelompok

Pengembangan sistem dibagi ke dalam modul fungsional dan lapisan arsitektur sehingga setiap anggota mengerjakan bagian fitur dari model, akses basis data (DAO), logika bisnis (Service), hingga antarmuka pengguna (UI):

### 1. Royceyana Yosephine Silaban (`251402042`)
**Fokus Bagian:** Autentikasi, Keamanan Akun & Hak Akses RBAC, Relasi Akun–Anggota, serta UI Antrean Buku & Pembebasan Denda (*Waive Fine*).
- **Model, Enum & Exception:**
  - `src/main/java/com/smartlib/model/User.java`
  - `src/main/java/com/smartlib/model/Role.java`
  - `src/main/java/com/smartlib/model/Permission.java`
  - `src/main/java/com/smartlib/enums/AccountStatus.java`
  - `src/main/java/com/smartlib/exception/AuthenticationException.java`
  - `src/main/java/com/smartlib/exception/AccessDeniedException.java`
  - `src/main/java/com/smartlib/exception/DataAccessException.java`
- **DAO, Service & Keamanan:**
  - `src/main/java/com/smartlib/dao/UserDAO.java`
  - `src/main/java/com/smartlib/service/AuthService.java` (login, logout, session, validasi RBAC)
  - `src/main/java/com/smartlib/util/PasswordHasher.java` (hashing `PBKDF2-HMAC-SHA256` + salt acak)
  - Integrasi relasi `user_id` ke profil anggota pada `MemberDAO.java` & `MemberService.java`
- **Antarmuka Pengguna (UI):**
  - `src/main/java/com/smartlib/ui/LoginFrame.java` & `UserManagementFrame.java`
  - `src/main/java/com/smartlib/ui/DashboardRouter.java`
  - `src/main/java/com/smartlib/ui/MemberQueueFrame.java` (pemantauan & pembatalan antrean mandiri anggota)
  - `src/main/java/com/smartlib/ui/ReservationFrame.java` (form antrean Admin/Petugas berbasis dropdown & tabel interaktif)
  - Penambahan fitur pembebasan denda (*Waive Fine*) pada `FineFrame.java`
- **Basis Data & Pengujian:** `sql/auth_schema.sql`, `AuthServiceTest.java`, `PasswordHasherTest.java`

---

### 2. Jonathan Mulianta Brema Ginting Suka (`251402057`) — *Project Manager*
**Fokus Bagian:** Mengkoordinasi pekerjaan kelompok, Manajemen Proyek & Koordinasi Repositori Git (*Code Review* & Integrasi Branch), Arsitektur Proyek & Koneksi Basis Data, Logika Transaksi Sirkulasi (Peminjaman, Pengembalian, Antrean FIFO & Kebijakan Denda), serta Registrasi Mandiri & Kelola Profil.
- **Konfigurasi & Entry Point:**
  - `pom.xml`, `src/main/java/com/smartlib/app/Main.java`
  - `src/main/java/com/smartlib/config/DatabaseConnection.java` & `DatabaseTest.java`
- **Kebijakan Denda & Strategi Rekomendasi:**
  - `src/main/java/com/smartlib/policy/FinePolicy.java`
  - `src/main/java/com/smartlib/policy/DailyFinePolicy.java`
  - `src/main/java/com/smartlib/policy/GracePeriodFinePolicy.java`
  - `src/main/java/com/smartlib/service/CategoryRecommendationStrategy.java`
- **Model Transaksi, DAO & Service Sirkulasi:**
  - `BorrowReceipt.java`, `ReturnReceipt.java`, `ReservationReceipt.java`, `FineRecord.java`, `BusinessRuleException.java`
  - `LoanDAO.java`, `ReservationDAO.java`, `FineDAO.java`
  - `LoanService.java`, `ReservationService.java`, `FineService.java`
  - Perluasan fitur registrasi mandiri & kelola akun pada `AuthService.java`, serta *auto-provision* akun login pada `MemberService.java`
- **Antarmuka Pengguna (UI) & Pengujian:**
  - `src/main/java/com/smartlib/ui/RegisterFrame.java` & `ManageAccountFrame.java`
  - Kerangka awal transaksi & penyempurnaan `FineFrame.java`
  - `FinePolicyManualTest.java` & perluasan `AuthServiceTest.java`

---

### 3. Deby Yasmin Nabila (`251402060`)
**Fokus Bagian:** Hierarki Model Koleksi OOP, Kontrak Interface & Enum Status, UI Pengembalian Buku Interaktif, serta Sistem Tema & Desain Visual (*GUI Styling*).
- **Model Domain Koleksi:**
  - `src/main/java/com/smartlib/model/LibraryItem.java`
  - `src/main/java/com/smartlib/model/Book.java`
  - `src/main/java/com/smartlib/model/EBook.java`
  - `src/main/java/com/smartlib/model/Journal.java`
  - `src/main/java/com/smartlib/model/Author.java` & `Category.java`
- **Interface & Enum Status:**
  - `src/main/java/com/smartlib/interfaces/Borrowable.java` & `RecommendationStrategy.java`
  - `src/main/java/com/smartlib/enums/ItemStatus.java`, `LoanStatus.java`, `ReservationStatus.java`, `EnumParser.java`
- **Antarmuka Pengguna (UI) & Design System:**
  - `src/main/java/com/smartlib/ui/Theme.java`, `Icons.java`, & pembaruan `UiKit.java`
  - `src/main/java/com/smartlib/ui/ReturnFrame.java` (tabel peminjaman aktif interaktif dengan pencarian *real-time*)
  - Pembaruan tata letak & tema pada `DashboardFrame.java`, `DashboardRouter.java`, `LoginFrame.java`, `StatCard.java`, dan `ReportTablePanel.java`

---

### 4. Novita Barti Br Barus (`251402115`)
**Fokus Bagian:** Manajemen Koleksi Buku, Kategori, Penulis, Eksemplar Fisik, Data Anggota & Katalog Buku, Otomatisasi Form Peminjaman, serta *Auto-Offer* Antrean FIFO Saat Stok Bertambah.
- **Model Master & Ringkasan Katalog:**
  - `src/main/java/com/smartlib/model/Member.java`
  - `src/main/java/com/smartlib/model/BookCopy.java`
  - `src/main/java/com/smartlib/model/BookFilter.java` & `BookStockSummary.java`
- **DAO & Service Koleksi/Anggota:**
  - `BookDAO.java`, `CategoryDAO.java`, `AuthorDAO.java`, `MemberDAO.java`, `SchemaInspector.java`
  - `BookService.java` (CRUD koleksi & pemicu otomatis penawaran stok baru ke antrean `WAITING`)
  - `MemberService.java` & method `offerAvailableCopyIfWaiting(...)` pada `ReservationService.java`
- **Antarmuka Pengguna (UI):**
  - `CatalogFrame.java`, `CatalogPanel.java`, & `BookDetailDialog.java` (pengajuan antrean FIFO langsung dari detail katalog)
  - `BookManagementFrame.java`, `CategoryManagementFrame.java`, `CopyManagerDialog.java`, `MemberManagementFrame.java`
  - `LoanFrame.java` (otomatisasi ID petugas & pemilih dropdown anggota/eksemplar tersedia)
- **Basis Data & Pengujian:** `sql/book_member_schema.sql`, `DaoManualCheck.java`, `ServiceManualCheck.java`

---

### 5. Morris Vincent Abbiel Situmorang (`251402139`)
**Fokus Bagian:** Dashboard Statistik, Laporan Operasional, Skema Basis Data Terpadu, Riwayat Peminjaman Anggota, Pengaturan Kebijakan Admin, Validasi Status Antrean, serta *Unit Testing* Sirkulasi.
- **Model, DAO & Service Laporan:**
  - `src/main/java/com/smartlib/model/Loan.java` & `Fine.java`
  - `src/main/java/com/smartlib/dao/ReportDAO.java`
  - `src/main/java/com/smartlib/service/ReportService.java`
- **Antarmuka Pengguna (UI) & Komponen Reusable:**
  - `src/main/java/com/smartlib/ui/DashboardFrame.java` (kartu statistik & integrasi navigasi sidebar Admin)
  - `src/main/java/com/smartlib/ui/ReportFrame.java` (laporan keterlambatan, buku populer, aktivitas anggota, rekap bulanan)
  - `src/main/java/com/smartlib/ui/components/StatCard.java` & `ReportTablePanel.java`
  - `src/main/java/com/smartlib/ui/MemberHistoryFrame.java` (riwayat peminjaman & denda mandiri anggota)
  - `src/main/java/com/smartlib/ui/PolicyManagementFrame.java` (pengaturan batas pinjam, tarif, & strategi denda oleh Admin)
- **Validasi Aturan Antrean:**
  - Validasi penolakan pengajuan antrean untuk eksemplar berstatus `RESERVED`, `DAMAGED`, dan `LOST` pada `ReservationDAO.java`, `ReservationService.java`, dan `BookDetailDialog.java`
- **Basis Data & Pengujian:** `sql/loan_fine_schema.sql`, `sql/smartlib_complete_schema.sql`, `LoanServiceTest.java`, `FineServiceTest.java`

---

## 🧩 Penerapan 4 Konsep Utama OOP pada Kode Sumber

Seluruh **4 pilar utama Pemrograman Berorientasi Objek (OOP)** diterapkan secara nyata di dalam kode sumber SmartLib pada file-file berikut:

### 1. Enkapsulasi (*Encapsulation*)
Menyembunyikan atribut internal objek menggunakan akses `private` dan membatasi modifikasi melalui *getter/setter* tervalidasi serta koleksi yang tidak dapat dimodifikasi dari luar (*unmodifiable view*) guna menjaga integritas data.

| File | Bentuk Penerapan Enkapsulasi |
|---|---|
| `src/main/java/com/smartlib/model/LibraryItem.java` | Seluruh field (`id`, `title`, `isbn`, `authors`, dll.) bersifat `private`; setter `final` memvalidasi input kosong; `assignId()` memastikan ID hanya dapat diisi satu kali; `getAuthors()` mengembalikan `Collections.unmodifiableList(authors)`. |
| `src/main/java/com/smartlib/model/Member.java` | Field `private` dengan validasi pola Regex `EMAIL` & `PHONE`, normalisasi otomatis `memberCode` ke huruf kapital (`toUpperCase()`), serta validasi tanggal masa berlaku keanggotaan pada setter. |
| `src/main/java/com/smartlib/model/User.java` | Menyembunyikan kredensial `passwordHash` sebagai atribut `private` (tidak pernah ditampilkan pada `toString()`), memvalidasi panjang & format username/email, serta mengenkapsulasi pengecekan izin lewat `hasPermission(Permission)`. |
| `src/main/java/com/smartlib/model/BookCopy.java` | Mengenkapsulasi `barcode`, `status`, dan `shelfLocation` sebagai field `private` dengan validasi barcode wajib isi dan status tidak boleh `null`. |
| `src/main/java/com/smartlib/model/Role.java` | Menyimpan daftar hak akses dalam `private final Set<Permission>` yang dibungkus `Collections.unmodifiableSet(...)` dan hanya diekspos melalui metode `can(Permission)`. |
| `src/main/java/com/smartlib/service/AuthService.java` | Menyembunyikan sesi pengguna aktif (`private volatile User currentUser`) dan konstruktor `private` sehingga status login hanya dapat diubah melalui metode resmi `login()` dan `logout()`. |

---

### 2. Abstraksi (*Abstraction*)
Menyederhanakan kompleksitas domain dengan mendefinisikan **kontrak perilaku** melalui *Abstract Class* dan *Interface*, memisahkan *apa yang dapat dilakukan objek* dari *bagaimana detail implementasinya*.

| File | Bentuk Penerapan Abstraksi |
|---|---|
| `src/main/java/com/smartlib/model/LibraryItem.java` | **Abstract Class** yang merepresentasikan konsep umum koleksi perpustakaan (tidak dapat diinstansiasi langsung dengan `new LibraryItem(...)`) dan mewajibkan kelas turunan mengimplementasikan metode abstrak `getItemType()` serta `getDetails()`. |
| `src/main/java/com/smartlib/interfaces/Borrowable.java` | **Interface** yang mengabstraksikan kemampuan koleksi untuk dipinjam (`isBorrowable()`, `getLoanPeriodDays()`, `calculateDueDate()`), memisahkan item yang boleh dipinjam pulang (`Book`, `EBook`) dari yang hanya baca di tempat (`Journal`). |
| `src/main/java/com/smartlib/policy/FinePolicy.java` | **Interface** kontrak perhitungan denda (`overdueDays()`, `calculateFine()`, `ratePerDay()`) sehingga `LoanService` dapat menghitung denda tanpa perlu mengetahui rumus spesifik di baliknya. |
| `src/main/java/com/smartlib/interfaces/RecommendationStrategy.java` | **Functional Interface** yang mengabstraksikan algoritma pemberian rekomendasi koleksi buku (`recommend(...)`) berdasarkan preferensi kategori anggota. |

---

### 3. Pewarisan (*Inheritance*)
Mewariskan atribut dan metode umum dari kelas induk (*superclass*) ke kelas anak (*subclass*) menggunakan kata kunci `extends` dan `super(...)` untuk menghindari duplikasi kode (*code reuse*) sekaligus mendukung spesialisasi perilaku.

| File | Bentuk Penerapan Pewarisan |
|---|---|
| `src/main/java/com/smartlib/model/Book.java` | `extends LibraryItem` — mewarisi atribut umum koleksi (judul, ISBN, penerbit, tahun, kategori, daftar penulis) dan menambahkan atribut spesifik buku cetak (`edition`). |
| `src/main/java/com/smartlib/model/EBook.java` | `extends LibraryItem` — mewarisi `LibraryItem` dan menambahkan atribut khusus koleksi digital (`fileFormat`, `downloadUrl`). |
| `src/main/java/com/smartlib/model/Journal.java` | `extends LibraryItem` — mewarisi `LibraryItem` dan menambahkan atribut khusus publikasi ilmiah (`volume`, `issue`) tanpa mengimplementasikan `Borrowable`. |
| `src/main/java/com/smartlib/exception/BusinessRuleException.java`<br>`src/main/java/com/smartlib/exception/AuthenticationException.java` | `extends Exception` — mewarisi *checked exception* standar Java untuk memaksa penanganan pelanggaran aturan bisnis perpustakaan dan kegagalan autentikasi. |
| `src/main/java/com/smartlib/exception/AccessDeniedException.java`<br>`src/main/java/com/smartlib/exception/DataAccessException.java` | `extends RuntimeException` — mewarisi *unchecked exception* untuk penanganan penolakan otorisasi RBAC dan pembungkusan kesalahan akses JDBC/SQL. |
| `src/main/java/com/smartlib/ui/*Frame.java`, `CatalogPanel.java`, `CopyManagerDialog.java`, `StatCard.java`, `ReportTablePanel.java` | Mewarisi komponen dasar Java Swing (`extends JFrame`, `extends JPanel`, `extends JDialog`) untuk membangun jendela aplikasi dan komponen UI *reusable*. |

---

### 4. Polimorfisme (*Polymorphism*)
Memungkinkan satu referensi bertipe induk/interface atau nama metode yang sama menghasilkan perilaku yang berbeda sesuai tipe objek saat *runtime* (**Method Overriding**) maupun variasi daftar parameter saat *compile-time* (**Method / Constructor Overloading**).

| File | Jenis Polimorfisme & Bentuk Penerapan |
|---|---|
| `src/main/java/com/smartlib/model/Book.java`<br>`src/main/java/com/smartlib/model/EBook.java`<br>`src/main/java/com/smartlib/model/Journal.java` | **Runtime Polymorphism (*Overriding*):** Ketiga kelas meng-*override* `getItemType()` dan `getDetails()` dari `LibraryItem`. Saat `LibraryItem.toString()` atau `BookDetailDialog.java` memanggil metode tersebut, JVM mengeksekusi implementasi sesuai objek aktualnya. |
| `src/main/java/com/smartlib/policy/DailyFinePolicy.java`<br>`src/main/java/com/smartlib/policy/GracePeriodFinePolicy.java`<br>`src/main/java/com/smartlib/service/LoanService.java`<br>`src/main/java/com/smartlib/ui/PolicyManagementFrame.java` | **Runtime Polymorphism (*Strategy Dispatch*):** `LoanService` memegang referensi bertipe interface `FinePolicy`. Saat Admin mengganti kebijakan di `PolicyManagementFrame`, pemanggilan `finePolicy.overdueDays(...)` dan `finePolicy.calculateFine(...)` di `LoanService.returnBook()` otomatis berubah perilakunya tanpa `if-else` (denda harian langsung vs masa tenggang 2 hari). |
| `src/main/java/com/smartlib/service/CategoryRecommendationStrategy.java` | **Runtime Polymorphism + Generics Wildcard:** Meng-*override* `RecommendationStrategy.recommend(...)` dan menerima `List<? extends LibraryItem>` sehingga dapat memproses daftar `Book`, `EBook`, maupun `Journal` secara polimorfik. |
| `src/main/java/com/smartlib/model/User.java`<br>`src/main/java/com/smartlib/model/Member.java`<br>`src/main/java/com/smartlib/model/BookCopy.java` | **Compile-time Polymorphism (*Constructor Overloading*):** Menyediakan beberapa konstruktor dengan jumlah parameter berbeda (misal objek baru tanpa ID vs objek hasil pembacaan database lengkap dengan ID/profil) menggunakan *constructor chaining* `this(...)`. |
| `src/main/java/com/smartlib/service/BookService.java`<br>`src/main/java/com/smartlib/service/LoanService.java`<br>`src/main/java/com/smartlib/service/AuthService.java` | **Compile-time Polymorphism (*Constructor Overloading*):** Menyediakan konstruktor *default* untuk pemakaian produksi di UI sekaligus konstruktor berparameter (*Dependency Injection*) untuk menyuntikkan DAO/strategi tiruan pada pengujian unit JUnit 5. |

---

## 🏗️ Arsitektur Paket & Design Pattern Tambahan

Selain keempat pilar utama OOP di atas, SmartLib menerapkan pola desain perangkat lunak (*Design Patterns*) berikut:

- **Layered Architecture:** Pemisahan tanggung jawab ke dalam paket `model`, `enums`, `interfaces`, `policy`, `dao`, `service`, `ui`, `exception`, `config`, dan `util`.
- **Strategy Pattern:** Pergantian algoritma kebijakan denda (`FinePolicy`) saat aplikasi berjalan dan strategi rekomendasi koleksi (`RecommendationStrategy`).
- **Singleton Pattern:** Pengelolaan sesi login terpusat pada `AuthService.getInstance()` dan layanan laporan pada `ReportService.getInstance()`.
- **DAO (*Data Access Object*) Pattern:** Isolasi seluruh kueri SQL JDBC (`PreparedStatement` & transaksi atomik `commit`/`rollback`) di dalam paket `com.smartlib.dao`.
- **Immutable Java `record`:** Digunakan pada objek bukti transaksi dan ringkasan stok (`BorrowReceipt`, `ReturnReceipt`, `ReservationReceipt`, `FineRecord`, `BookStockSummary`).

---