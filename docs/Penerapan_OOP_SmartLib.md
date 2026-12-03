# DOKUMENTASI PENERAPAN PEMROGRAMAN BERORIENTASI OBJEK (OOP)
## Sistem Manajemen Perpustakaan — SmartLib

Dokumen ini menjelaskan secara terstruktur seluruh konsep **Pemrograman Berorientasi Objek (OOP)** dan **Design Pattern** yang benar-benar diimplementasikan di dalam kode sumber **SmartLib**, lengkap dengan:
- Fitur aplikasi tempat konsep tersebut dipakai,
- Potongan kode nyata beserta lokasi file & barisnya, serta
- Penjelasan mekanisme bagaimana konsep OOP tersebut bekerja di dalam kode.

---

## DAFTAR ISI
1. [Gambaran Umum Arsitektur OOP SmartLib](#1-gambaran-umum-arsitektur-oop-smartlib)
2. [Penerapan 4 Pilar Utama OOP](#2-penerapan-4-pilar-utama-oop)
   - [2.1 Enkapsulasi (Encapsulation)](#21-enkapsulasi-encapsulation)
   - [2.2 Abstraksi (Abstraction — Abstract Class & Interface)](#22-abstraksi-abstraction--abstract-class--interface)
   - [2.3 Pewarisan (Inheritance)](#23-pewarisan-inheritance)
   - [2.4 Polimorfisme (Polymorphism — Overriding & Overloading)](#24-polimorfisme-polymorphism--overriding--overloading)
3. [Relasi Antar Objek (Composition, Aggregation & Dependency Injection)](#3-relasi-antar-objek-composition-aggregation--dependency-injection)
4. [Design Pattern & Konsep PBO Lanjutan](#4-design-pattern--konsep-pbo-lanjutan)
   - [4.1 Strategy Pattern (Kebijakan Denda & Rekomendasi Buku)](#41-strategy-pattern-kebijakan-denda--rekomendasi-buku)
   - [4.2 Singleton Pattern (Manajemen Sesi & Layanan Laporan)](#42-singleton-pattern-manajemen-sesi--layanan-laporan)
   - [4.3 DAO Pattern (Pemisahan Akses Basis Data)](#43-dao-pattern-pemisahan-akses-basis-data)
   - [4.4 Rich Enum untuk RBAC & Manajemen Status](#44-rich-enum-untuk-rbac--manajemen-status)
   - [4.5 Custom Exception Hierarchy & Immutable Java Record](#45-custom-exception-hierarchy--immutable-java-record)
5. [Diagram Kelas Ringkas (Class Diagram)](#5-diagram-kelas-ringkas-class-diagram)
6. [Ringkasan Naskah Presentasi (Siap Baca)](#6-ringkasan-naskah-presentasi-siap-baca)

---

## 1. Gambaran Umum Arsitektur OOP SmartLib

SmartLib dirancang menggunakan **arsitektur berlapis (*Layered Architecture*)** agar setiap kelas memiliki satu tanggung jawab yang jelas (*Single Responsibility Principle*):

| Package | Peran & Tanggung Jawab | Contoh Kelas |
|---|---|---|
| `com.smartlib.ui` | Antarmuka desktop Java Swing (tampilan & event pengguna) | `DashboardFrame`, `CatalogPanel`, `LoanFrame`, `ReturnFrame`, `ReservationFrame`, `PolicyManagementFrame` |
| `com.smartlib.service` | Logika bisnis, validasi aturan perpustakaan, transaksi, & cek RBAC | `AuthService`, `BookService`, `LoanService`, `ReservationService`, `FineService`, `ReportService` |
| `com.smartlib.dao` | Akses basis data MySQL melalui JDBC (`PreparedStatement`) | `BookDAO`, `LoanDAO`, `ReservationDAO`, `MemberDAO`, `UserDAO`, `FineDAO`, `ReportDAO` |
| `com.smartlib.model` | Entitas domain & objek transfer data (*immutable record*) | `LibraryItem`, `Book`, `EBook`, `Journal`, `BookCopy`, `Member`, `User`, `Role`, `BorrowReceipt` |
| `com.smartlib.interfaces` & `com.smartlib.policy` | Kontrak abstrak & strategi perilaku | `Borrowable`, `RecommendationStrategy`, `FinePolicy`, `DailyFinePolicy`, `GracePeriodFinePolicy` |
| `com.smartlib.enums` & `com.smartlib.exception` | Status bertipe aman (*type-safe*) & penanganan kesalahan terstruktur | `ItemStatus`, `LoanStatus`, `ReservationStatus`, `BusinessRuleException`, `AccessDeniedException` |

### Peta Ringkas Fitur ↔ Konsep OOP

| Fitur Aplikasi | Konsep OOP yang Diterapkan |
|---|---|
| Katalog Buku & Detail Koleksi | Abstract Class, Inheritance, Interface (`Borrowable`), Polymorphism, Composition/Aggregation |
| Kelola Anggota, Pengguna, & Eksemplar | Encapsulation (validasi setter & proteksi koleksi), Constructor Overloading |
| Login, Logout, & Menu Sidebar RBAC | Singleton Pattern (`AuthService`), Rich Enum (`Role` & `Permission`), Custom Exception |
| Peminjaman, Pengembalian, Denda & Aturan Admin | Strategy Pattern (`FinePolicy`), Runtime Polymorphism, Immutable `record`, `BusinessRuleException` |
| Dashboard Statistik & Laporan | Singleton Pattern (`ReportService`), DAO Pattern, Dependency Injection, UI Component Reuse (`CatalogPanel`) |

---

## 2. Penerapan 4 Pilar Utama OOP

### 2.1 Enkapsulasi (*Encapsulation*)

**Diterapkan pada fitur:** Kelola Koleksi Buku, Kelola Anggota, Kelola Pengguna, dan Kelola Eksemplar.

Enkapsulasi menyembunyikan data internal objek dengan modifier `private` dan memaksa setiap pembacaan atau perubahan melewati *getter/setter* yang memvalidasi aturan bisnis. Tujuannya agar tidak pernah ada objek yang berada dalam kondisi data rusak atau tidak valid (*invalid state*).

#### Contoh Kode 1 — Validasi Setter & Proteksi Koleksi Internal
**Lokasi:** `src/main/java/com/smartlib/model/LibraryItem.java` (baris 10–18, 54–67)

```java
public abstract class LibraryItem {
    private int id;                 // 0 = belum disimpan ke database
    private String title;
    private String isbn;
    private String publisher;
    private Integer publicationYear;
    private Category category;
    private String description;
    private final List<Author> authors = new ArrayList<>();

    public List<Author> getAuthors() { return Collections.unmodifiableList(authors); }

    public void assignId(int generatedId) {
        if (id != 0) throw new IllegalStateException("ID sudah ditetapkan.");
        if (generatedId <= 0) throw new IllegalArgumentException("ID hasil generate harus positif.");
        this.id = generatedId;
    }

    public final void setTitle(String title) {
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("Judul wajib diisi.");
        this.title = title.trim();
    }
}
```

#### Contoh Kode 2 — Validasi Format Data pada Model Anggota
**Lokasi:** `src/main/java/com/smartlib/model/Member.java` (baris 13–25, 65–72)

```java
public class Member {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9]{8,15}$");

    private int id;
    private String memberCode;
    private String fullName;
    private String email;
    private String phone;
    private AccountStatus status;

    public final void setMemberCode(String memberCode) {
        if (memberCode == null || memberCode.isBlank())
            throw new IllegalArgumentException("Kode anggota wajib diisi.");
        String code = memberCode.trim().toUpperCase();
        if (code.length() > 20)
            throw new IllegalArgumentException("Kode anggota maksimal 20 karakter.");
        this.memberCode = code;
    }
}
```

#### Penjelasan Cara Kerja OOP pada Kode di Atas:
1. **Penyembunyian Data (*Information Hiding*):** Semua field (`id`, `title`, `memberCode`, `authors`) dideklarasikan `private`, sehingga UI maupun Service tidak bisa mengubah nilai langsung seperti `book.title = ""`.
2. **Penjaga Integritas (*Invariant Enforcement*):** Method `setTitle` menolak judul kosong, `setMemberCode` otomatis menghapus spasi dan mengubah kode anggota ke huruf besar (`toUpperCase()`), serta `assignId` memastikan ID dari database hanya boleh diisi satu kali.
3. **Proteksi Koleksi (*Defensive Unmodifiable View*):** `getAuthors()` membungkus `authors` dengan `Collections.unmodifiableList(authors)` agar pemanggil luar tidak bisa melakukan `book.getAuthors().clear()` tanpa melewati method resmi `addAuthor()` / `removeAuthor()`.
4. **Modifier `final` pada Setter:** Karena setter dipanggil dari dalam konstruktor `LibraryItem`, keyword `final` mencegah *subclass* meng-override setter secara berbahaya saat konstruksi objek.

---

### 2.2 Abstraksi (*Abstraction* — Abstract Class & Interface)

**Diterapkan pada fitur:** Katalog Koleksi (`LibraryItem`), Peminjaman (`Borrowable`), Kebijakan Denda (`FinePolicy`), dan Rekomendasi Buku (`RecommendationStrategy`).

Abstraksi menyederhanakan kompleksitas sistem dengan hanya menampilkan perilaku penting (*apa yang bisa dilakukan*) dan menyembunyikan detail implementasinya (*bagaimana cara melakukannya*).

#### Contoh Kode 1 — Abstract Class `LibraryItem`
**Lokasi:** `src/main/java/com/smartlib/model/LibraryItem.java` (baris 10, 35–43)

```java
public abstract class LibraryItem {
    // ... atribut dan konstruktor ...

    public abstract String getItemType();

    public abstract String getDetails();

    public String getAuthorNames() {
        return authors.stream().map(Author::getName).collect(Collectors.joining(", "));
    }
}
```

#### Contoh Kode 2 — Interface `Borrowable`
**Lokasi:** `src/main/java/com/smartlib/interfaces/Borrowable.java` (baris 6–22)

```java
public interface Borrowable {

    int DEFAULT_LOAN_PERIOD_DAYS = 7;

    boolean isBorrowable();

    default int getLoanPeriodDays() { return DEFAULT_LOAN_PERIOD_DAYS; }

    default LocalDate calculateDueDate(LocalDate borrowDate) {
        if (borrowDate == null) throw new IllegalArgumentException("Tanggal pinjam wajib diisi.");
        return borrowDate.plusDays(getLoanPeriodDays());
    }
}
```

#### Penjelasan Cara Kerja OOP pada Kode di Atas:
1. **Mengapa `LibraryItem` dibuat `abstract`?** Di dunia nyata perpustakaan, tidak ada benda generik bernama "koleksi saja"—yang ada pasti jenis spesifiknya (`Book`, `EBook`, atau `Journal`). Karena `abstract`, Java mencegah pembuatan objek `new LibraryItem(...)` secara langsung, sekaligus mewajibkan setiap turunannya mengisi `getItemType()` dan `getDetails()`.
2. **Pemisahan Kemampuan dengan `interface Borrowable`:** Tidak semua `LibraryItem` boleh dipinjam pulang. Daripada memaksakan method peminjaman di kelas induk, kemampuan meminjam dipisahkan ke interface `Borrowable`. `Book` dan `EBook` mengimplementasikan `Borrowable`, sedangkan `Journal` **tidak**, karena jurnal hanya boleh dibaca di tempat.
3. **Pemanfaatan `default` Method pada Interface:** `Borrowable` menyediakan implementasi bawaan `getLoanPeriodDays()` (7 hari) dan `calculateDueDate()`, sehingga kelas yang mengimplementasikannya langsung mewarisi perhitungan jatuh tempo standar tetapi tetap bebas meng-override bila butuh durasi pinjam berbeda.

---

### 2.3 Pewarisan (*Inheritance*)

**Diterapkan pada fitur:** Hierarki Koleksi (`Book`, `EBook`, `Journal`), Custom Exception, dan Jendela UI Swing.

Pewarisan memungkinkan kelas anak (*subclass*) mewarisi seluruh atribut dan perilaku umum dari kelas induk (*superclass*) tanpa menulis ulang kode yang sama (*code reusability*).

#### Contoh Kode — Tiga Subclass Mewarisi `LibraryItem`
**Lokasi:**
- `src/main/java/com/smartlib/model/Book.java` (baris 7–32)
- `src/main/java/com/smartlib/model/EBook.java` (baris 7–35)
- `src/main/java/com/smartlib/model/Journal.java` (baris 6–28)

```java
// 1. Book mewarisi LibraryItem dan mengimplementasikan Borrowable
public class Book extends LibraryItem implements Borrowable {
    private String edition;

    public Book(int id, String title, String isbn, String publisher, Integer publicationYear,
                Category category, String description, List<Author> authors, String edition) {
        super(id, title, isbn, publisher, publicationYear, category, description, authors);
        setEdition(edition);
    }

    @Override public String getItemType() { return "Buku"; }
    @Override public String getDetails() {
        return edition.isEmpty() ? "Buku fisik" : "Buku fisik, edisi " + edition;
    }
    @Override public boolean isBorrowable() { return true; }
}

// 2. EBook mewarisi LibraryItem dan mengimplementasikan Borrowable
public class EBook extends LibraryItem implements Borrowable {
    private String fileFormat;
    private String downloadUrl;

    public EBook(int id, String title, String isbn, String publisher, Integer publicationYear,
                 Category category, String description, List<Author> authors,
                 String fileFormat, String downloadUrl) {
        super(id, title, isbn, publisher, publicationYear, category, description, authors);
        setFileFormat(fileFormat);
        setDownloadUrl(downloadUrl);
    }

    @Override public String getItemType() { return "E-Book"; }
    @Override public String getDetails() { return "Digital, format " + fileFormat; }
    @Override public boolean isBorrowable() { return true; }
}

// 3. Journal mewarisi LibraryItem, TIDAK mengimplementasikan Borrowable (baca di tempat)
public class Journal extends LibraryItem {
    private String volume;
    private String issue;

    public Journal(int id, String title, String isbn, String publisher, Integer publicationYear,
                   Category category, String description, List<Author> authors,
                   String volume, String issue) {
        super(id, title, isbn, publisher, publicationYear, category, description, authors);
        setVolume(volume);
        setIssue(issue);
    }

    @Override public String getItemType() { return "Jurnal"; }
    @Override public String getDetails() {
        return "Jurnal, vol. " + (volume.isEmpty() ? "-" : volume)
                + ", no. " + (issue.isEmpty() ? "-" : issue) + " (baca di tempat)";
    }
}
```

#### Penjelasan Cara Kerja OOP pada Kode di Atas:
1. **Keyword `extends` & `super(...)`:** Ketiga kelas tidak perlu mendeklarasikan ulang `title`, `isbn`, `publisher`, `authors`, maupun method `getAuthorNames()`. Semuanya otomatis diwarisi dari `LibraryItem`, dan inisialisasi serta validasinya didelegasikan ke konstruktor induk lewat `super(...)`.
2. **Spesialisasi Perilaku (*Specialization*):** Setiap turunan cukup menambahkan atribut khasnya masing-masing (`edition` untuk buku cetak, `fileFormat` & `downloadUrl` untuk e-book, `volume` & `issue` untuk jurnal).
3. **Pewarisan di Lapisan Lain:** Konsep pewarisan yang sama juga dipakai pada jendela GUI (`DashboardFrame extends JFrame`, `CatalogPanel extends JPanel`, `CopyManagerDialog extends JDialog`) serta pada kelas exception (`BusinessRuleException extends Exception`, `AccessDeniedException extends RuntimeException`).

---

### 2.4 Polimorfisme (*Polymorphism* — Overriding & Overloading)

**Diterapkan pada fitur:** Detail Koleksi Buku, Perhitungan Denda, serta Konstruksi Model `User`/`Member`/`BookCopy`.

Polimorfisme memungkinkan satu nama method atau satu tipe referensi induk menghasilkan perilaku yang berbeda-beda sesuai tipe objek nyatanya.

#### A. Runtime Polymorphism (*Method Overriding*)
**Lokasi:**
- `src/main/java/com/smartlib/model/LibraryItem.java` (baris 116–117)
- `src/main/java/com/smartlib/ui/BookDetailDialog.java` (baris 24–33)

```java
// Di LibraryItem.java: toString() memanggil getItemType() secara polimorfik
@Override
public String toString() { return "[" + getItemType() + "] " + title; }

// Di BookDetailDialog.java: menampilkan detail jenis koleksi
Book b = summary.book();
text.append("Jenis        : ").append(b.getDetails()).append('\n');
```

**Cara Kerja OOP:** Saat `toString()` atau `getDetails()` dipanggil pada sebuah referensi bertipe `LibraryItem`, JVM melakukan *dynamic method dispatch* (penentuan method saat runtime):
- Jika objek nyatanya `Book`, yang dijalankan adalah `Book.getDetails()` → `"Buku fisik, edisi ke-3"`.
- Jika objek nyatanya `EBook`, yang dijalankan adalah `EBook.getDetails()` → `"Digital, format PDF"`.
- Jika objek nyatanya `Journal`, yang dijalankan adalah `Journal.getDetails()` → `"Jurnal, vol. 10, no. 2 (baca di tempat)"`.

#### B. Compile-time Polymorphism (*Constructor Overloading*)
**Lokasi:** `src/main/java/com/smartlib/model/User.java` (baris 17–34)

```java
// Konstruktor 1: untuk data user ringkas (6 parameter)
public User(int id, String username, String passwordHash, String fullName,
            Role role, AccountStatus status) {
    this(id, username, passwordHash, fullName, role, status, null, null, null);
}

// Konstruktor 2: untuk data user lengkap dengan NIM, prodi, dan email (9 parameter)
public User(int id, String username, String passwordHash, String fullName,
            Role role, AccountStatus status, String nim, String studyProgram, String email) {
    if (id < 0) throw new IllegalArgumentException("ID tidak boleh negatif.");
    this.id = id;
    setUsername(username);
    setPasswordHash(passwordHash);
    setFullName(fullName);
    setRole(role);
    setStatus(status);
    setNim(nim);
    setStudyProgram(studyProgram);
    setEmail(email);
}
```

**Cara Kerja OOP:** Dua konstruktor memiliki nama yang sama (`User`) tetapi daftar parameternya berbeda. Konstruktor pendek memanggil konstruktor panjang memakai `this(...)` (*constructor chaining*) sehingga validasi tetap terpusat di satu tempat. Pola yang sama juga diterapkan pada `Member`, `BookCopy`, `AuthService`, `BookService`, dan `LoanService`.

---

## 3. Relasi Antar Objek (*Composition, Aggregation & Dependency Injection*)

**Diterapkan pada fitur:** Pengelompokan Koleksi (`LibraryItem` ↔ `Category` & `Author`), Ringkasan Stok (`BookStockSummary`), dan Layanan Koleksi (`BookService`).

#### Contoh Kode — Dependency Injection pada `BookService`
**Lokasi:** `src/main/java/com/smartlib/service/BookService.java` (baris 32–48)

```java
public class BookService {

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
}
```

#### Penjelasan Cara Kerja OOP pada Kode di Atas:
1. **Relasi *Has-A* (Composition & Aggregation):**
   - `LibraryItem` memiliki objek `Category` dan daftar `List<Author>` (relasi *many-to-many* di database, direpresentasikan sebagai objek di Java).
   - `BookStockSummary` membungkus objek `Book` bersama angka stok (`totalCopies`, `availableCopies`, `borrowedCopies`).
   - `User` memiliki objek `Role` dan `AccountStatus`.
2. **Constructor Dependency Injection:** `BookService` tidak mengunci dependensi DAO secara kaku di dalam setiap method, melainkan menyimpannya sebagai field `final` yang dapat disuntikkan lewat konstruktor. Ini menciptakan *loose coupling* dan memudahkan pengujian unit (*unit testing*).

---

## 4. Design Pattern & Konsep PBO Lanjutan

### 4.1 Strategy Pattern (Kebijakan Denda & Rekomendasi Buku)

**Diterapkan pada fitur:** Pengaturan Aturan Perpustakaan (Admin), Pengembalian Buku & Perhitungan Denda, serta Rekomendasi Koleksi.

Strategy Pattern memisahkan algoritma yang mudah berubah ke dalam kelas-kelas terpisah di balik satu interface yang sama, sehingga algoritma dapat diganti secara dinamis saat aplikasi berjalan (*runtime*) tanpa memodifikasi kode pemakainya.

#### Contoh Kode 1 — Interface & Implementasi Strategi Denda
**Lokasi:**
- `src/main/java/com/smartlib/policy/FinePolicy.java` (baris 7–11)
- `src/main/java/com/smartlib/policy/DailyFinePolicy.java` (baris 9–28)
- `src/main/java/com/smartlib/policy/GracePeriodFinePolicy.java` (baris 13–36)

```java
// Interface Strategy
public interface FinePolicy {
    int overdueDays(LocalDate dueDate, LocalDate returnDate);
    BigDecimal calculateFine(int overdueDays);
    BigDecimal ratePerDay();
}

// Strategi 1: Denda harian langsung setelah jatuh tempo
public class DailyFinePolicy implements FinePolicy {
    private final BigDecimal ratePerDay;

    @Override
    public int overdueDays(LocalDate dueDate, LocalDate returnDate) {
        return Math.toIntExact(Math.max(0, ChronoUnit.DAYS.between(dueDate, returnDate)));
    }

    @Override
    public BigDecimal calculateFine(int overdueDays) {
        return ratePerDay.multiply(BigDecimal.valueOf(overdueDays));
    }
}

// Strategi 2: Masa tenggang (misal 2 hari bebas denda sebelum tarif berlaku)
public class GracePeriodFinePolicy implements FinePolicy {
    private final BigDecimal ratePerDay;
    private final int gracePeriodDays;

    @Override
    public int overdueDays(LocalDate dueDate, LocalDate returnDate) {
        long days = ChronoUnit.DAYS.between(dueDate, returnDate) - gracePeriodDays;
        return Math.toIntExact(Math.max(0, days));
    }

    @Override
    public BigDecimal calculateFine(int overdueDays) {
        return ratePerDay.multiply(BigDecimal.valueOf(overdueDays));
    }
}
```

#### Contoh Kode 2 — Pergantian Strategi Saat Runtime & Pemakaiannya
**Lokasi:**
- `src/main/java/com/smartlib/ui/PolicyManagementFrame.java` (baris 81–86)
- `src/main/java/com/smartlib/service/LoanService.java` (baris 28, 39, 160–161)

```java
// Di PolicyManagementFrame.java: Admin memilih strategi denda dari GUI
if (cbPolicyStrategy.getSelectedIndex() == 0) {
    LoanService.setFinePolicy(new DailyFinePolicy(fineRate));
} else {
    LoanService.setFinePolicy(new GracePeriodFinePolicy(fineRate, 2));
}

// Di LoanService.java (method returnBook): menghitung denda tanpa perlu if-else jenis kebijakan
int overdueDays = finePolicy.overdueDays(item.dueDate(), returnDate);
BigDecimal fineAmount = finePolicy.calculateFine(overdueDays);
```

#### Contoh Kode 3 — Strategy Pattern untuk Rekomendasi Buku
**Lokasi:**
- `src/main/java/com/smartlib/interfaces/RecommendationStrategy.java` (baris 8–14)
- `src/main/java/com/smartlib/service/CategoryRecommendationStrategy.java` (baris 16–31)

```java
@FunctionalInterface
public interface RecommendationStrategy {
    List<LibraryItem> recommend(List<? extends LibraryItem> candidates,
                                Category preferredCategory, int limit);
}

public class CategoryRecommendationStrategy implements RecommendationStrategy {
    @Override
    public List<LibraryItem> recommend(List<? extends LibraryItem> candidates,
                                       Category preferredCategory, int limit) {
        if (candidates == null || candidates.isEmpty() || preferredCategory == null) {
            return Collections.emptyList();
        }
        return candidates.stream()
                .filter(Objects::nonNull)
                .filter(item -> item.getCategory() != null &&
                        item.getCategory().getId() == preferredCategory.getId())
                .limit(Math.max(1, limit))
                .collect(Collectors.toList());
    }
}
```

#### Penjelasan Cara Kerja OOP pada Kode di Atas:
1. **Prinsip *Open/Closed*:** Jika nanti perpustakaan ingin menambah kebijakan baru (misalnya `ProgressiveFinePolicy` yang tarifnya naik tiap minggu), kita cukup membuat 1 kelas baru yang mengimplementasikan `FinePolicy` tanpa menyentuh logika pengembalian di `LoanService`.
2. **Bebas Percabangan `if-else` di Context (`LoanService`):** `LoanService` hanya mengenal interface `FinePolicy`, bukan kelas konkretnya. Saat Admin mengganti pilihan di `PolicyManagementFrame`, perilaku perhitungan denda di seluruh sistem langsung berubah secara polimorfik.
3. **Generics *Wildcard* (`List<? extends LibraryItem>`):** Pada `RecommendationStrategy`, penggunaan *upper-bounded wildcard* memungkinkan kita memasukkan `List<Book>`, `List<EBook>`, maupun `List<LibraryItem>` ke method yang sama.

---

### 4.2 Singleton Pattern (Manajemen Sesi & Layanan Laporan)

**Diterapkan pada fitur:** Login/Logout (`AuthService`) dan Dashboard Statistik (`ReportService`).

Singleton Pattern memastikan hanya ada **satu objek tunggal** dari suatu kelas selama aplikasi berjalan, dengan titik akses global melalui `getInstance()`.

#### Contoh Kode — `AuthService` sebagai Singleton
**Lokasi:** `src/main/java/com/smartlib/service/AuthService.java` (baris 40–67)

```java
public class AuthService {
    private static AuthService instance;

    private final UserDAO userDAO;
    private final MemberDAO memberDAO;

    private volatile User currentUser;

    public static synchronized AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService(
                    new UserDAO(),
                    new MemberDAO()
            );
        }
        return instance;
    }
}
```

#### Penjelasan Cara Kerja OOP pada Kode di Atas:
1. **Satu Sesi Login Terpusat:** Ketika pengguna login di `LoginFrame`, objek `currentUser` disimpan di instance tunggal `AuthService`. Saat pengguna membuka `DashboardFrame`, `LoanFrame`, atau `BookService`, semuanya memanggil `AuthService.getInstance()` dan mendapatkan data pengguna login yang sama persis.
2. **Thread-Safe:** Keyword `synchronized` pada `getInstance()` dan `volatile` pada `currentUser` menjaga agar pembuatan instance dan pembacaan sesi aman dari *race condition* (termasuk saat `DashboardFrame` memuat statistik menggunakan `SwingWorker` di *background thread*).
3. Pola Singleton yang sama juga diterapkan pada [ReportService.java](file:///D:/PBOL/smartli/src/main/java/com/smartlib/service/ReportService.java#L15-L26) (`ReportService.getInstance()`).

---

### 4.3 DAO Pattern (Pemisahan Akses Basis Data)

**Diterapkan pada fitur:** Seluruh operasi baca/tulis database MySQL (Katalog, Anggota, Peminjaman, Pengembalian, Antrean, Denda, Laporan).

#### Contoh Kode — Transaksi Terenkapsulasi di `BookDAO`
**Lokasi:** `src/main/java/com/smartlib/dao/BookDAO.java` (baris 32–35, 153–171, 376–390)

```java
@FunctionalInterface
private interface SqlWork<T> {
    T run(Connection connection) throws SQLException;
}

public Book insert(Book book) {
    int newId = inTransaction("Gagal menyimpan buku.", c -> {
        String sql = "INSERT INTO library_items (item_type, title, isbn, publisher, publication_year, "
                + "category_id, description, edition) VALUES ('BUKU', ?, ?, ?, ?, ?, ?, ?)";
        // ... simpan library_items + relasi item_authors dalam 1 transaksi atomik ...
        replaceAuthors(c, id, book);
        return id;
    });
    book.assignId(newId);
    return book;
}

private <T> T inTransaction(String errorMessage, SqlWork<T> work) {
    try (Connection c = DatabaseConnection.getConnection()) {
        c.setAutoCommit(false);
        try {
            T result = work.run(c);
            c.commit();
            return result;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        }
    } catch (SQLException e) {
        throw new DataAccessException(errorMessage, e);
    }
}
```

#### Penjelasan Cara Kerja OOP pada Kode di Atas:
1. **Isolasi SQL:** Tidak ada query SQL di `BookService` atau `BookManagementFrame`; seluruh komunikasi JDBC dibungkus di `BookDAO`.
2. **Generics + Functional Interface + Lambda:** Helper `inTransaction<T>` menggunakan tipe generik `<T>` dan `@FunctionalInterface SqlWork<T>` sehingga pola transaksi (`setAutoCommit(false)` → `commit()` / `rollback()`) cukup ditulis sekali dan digunakan ulang oleh `insert`, `update`, maupun `delete`.
3. **Exception Translation:** `SQLException` dibungkus menjadi `DataAccessException` agar lapisan atas tidak perlu bergantung pada paket `java.sql`.

---

### 4.4 Rich Enum untuk RBAC & Manajemen Status

**Diterapkan pada fitur:** Hak Akses Menu Sidebar (`Role` & `Permission`), Status Eksemplar (`ItemStatus`), dan Status Antrean (`ReservationStatus`).

Di Java, `enum` adalah kelas penuh yang dapat memiliki field `private`, konstruktor, dan method perilaku sendiri.

#### Contoh Kode — RBAC di `Role` & Status di `ItemStatus`
**Lokasi:**
- `src/main/java/com/smartlib/model/Role.java` (baris 13–31)
- `src/main/java/com/smartlib/enums/ItemStatus.java` (baris 3–21)

```java
// Role mengikat setiap peran dengan himpunan Permission-nya
public enum Role {
    ADMIN("Admin", EnumSet.complementOf(EnumSet.of(VIEW_OWN_HISTORY, REQUEST_QUEUE, VIEW_OWN_FINE))),
    PETUGAS("Petugas", EnumSet.of(MANAGE_COLLECTION, MANAGE_MEMBERS, VIEW_CATALOG, PROCESS_LOAN,
            PROCESS_RETURN, VIEW_ALL_TRANSACTIONS, RECORD_FINE_PAYMENT, VIEW_REPORTS)),
    ANGGOTA("Anggota", EnumSet.of(VIEW_CATALOG, VIEW_OWN_HISTORY, REQUEST_QUEUE, VIEW_OWN_FINE));

    private final String label;
    private final Set<Permission> permissions;

    Role(String label, Set<Permission> permissions) {
        this.label = label;
        this.permissions = Collections.unmodifiableSet(permissions);
    }

    public boolean can(Permission permission) { return permissions.contains(permission); }
}

// ItemStatus menyimpan label Indonesia dan aturan apakah status boleh dipinjam
public enum ItemStatus {
    AVAILABLE("Tersedia", true),
    BORROWED("Dipinjam", false),
    RESERVED("Dicadangkan", false),
    DAMAGED("Rusak", false),
    LOST("Hilang", false);

    private final String label;
    private final boolean loanable;

    ItemStatus(String label, boolean loanable) {
        this.label = label;
        this.loanable = loanable;
    }

    public boolean isLoanable() { return loanable; }
}
```

#### Penjelasan Cara Kerja OOP pada Kode di Atas:
1. **Perilaku Melekat pada Data (*Tell, Don't Ask*):** Aturan izin akses diletakkan langsung di `Role.can(Permission)` dan dienkapsulasi ke `User.hasPermission(Permission)`. Di `DashboardFrame`, menampilkan tombol menu cukup dengan `user.hasPermission(Permission.PROCESS_LOAN)` tanpa `if (role.equals("ADMIN") || role.equals("PETUGAS"))`.
2. **Keamanan Tipe (*Type Safety*):** Status buku tidak lagi berupa `String` mentah yang rawan salah ketik (`"AVAILBLE"`), melainkan konstanta `ItemStatus` yang langsung tahu label tampilannya dan apakah boleh dipinjam (`isLoanable()`).

---

### 4.5 Custom Exception Hierarchy & Immutable Java `record`

**Diterapkan pada fitur:** Validasi Transaksi Peminjaman/Pengembalian/Antrean, Otorisasi, dan Bukti Transaksi (*Receipt*).

#### Contoh Kode — Custom Exception & Java `record`
**Lokasi:**
- `src/main/java/com/smartlib/exception/BusinessRuleException.java` (baris 4–9)
- `src/main/java/com/smartlib/exception/AccessDeniedException.java` (baris 4–6)
- `src/main/java/com/smartlib/model/BorrowReceipt.java` (baris 5–6)
- `src/main/java/com/smartlib/model/BookStockSummary.java` (baris 8–41)

```java
// Checked exception: wajib ditangani pemanggil untuk aturan bisnis (kuota penuh, denda belum lunas, dll.)
public class BusinessRuleException extends Exception {
    private static final long serialVersionUID = 1L;
    public BusinessRuleException(String message) { super(message); }
}

// Unchecked exception: pelanggaran hak akses RBAC
public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) { super(message); }
}

// Immutable record untuk bukti peminjaman
public record BorrowReceipt(long loanId, long loanItemId, LocalDate dueDate, boolean fromReservation) {
}

// Immutable record dengan validasi (compact constructor) & method turunan
public record BookStockSummary(Book book, int totalCopies, int availableCopies, int borrowedCopies) {
    public BookStockSummary {
        if (book == null) throw new IllegalArgumentException("Data buku tidak boleh kosong.");
        if (totalCopies < 0 || availableCopies < 0 || borrowedCopies < 0)
            throw new IllegalArgumentException("Jumlah eksemplar tidak boleh negatif.");
        if (availableCopies + borrowedCopies > totalCopies)
            throw new IllegalArgumentException("Jumlah stok tidak sesuai.");
    }

    public int otherCopies() {
        return totalCopies - availableCopies - borrowedCopies;
    }
}
```

#### Penjelasan Cara Kerja OOP pada Kode di Atas:
1. **Pemisahan Jenis Kesalahan:** UI dapat membedakan *peringatan aturan bisnis* (`catch (BusinessRuleException)`) dengan *error sistem/database* (`catch (SQLException)` / `DataAccessException`) sehingga pesan ke pengguna selalu informatif.
2. **Immutability dengan `record`:** `BorrowReceipt`, `ReturnReceipt`, `ReservationReceipt`, dan `BookStockSummary` otomatis bersifat `final` (tidak bisa diubah setelah dibuat) serta sudah otomatis memiliki `equals()`, `hashCode()`, dan `toString()` tanpa kode *boilerplate*.

---

## 5. Diagram Kelas Ringkas (*Class Diagram*)

```mermaid
classDiagram
    direction TB

    class LibraryItem {
        <<abstract>>
        -int id
        -String title
        -Category category
        -List~Author~ authors
        +getItemType()* String
        +getDetails()* String
        +getAuthors() List~Author~
    }

    class Borrowable {
        <<interface>>
        +DEFAULT_LOAN_PERIOD_DAYS : int = 7
        +isBorrowable() boolean
        +getLoanPeriodDays() int
        +calculateDueDate(LocalDate) LocalDate
    }

    class Book {
        -String edition
        +getItemType() String
        +getDetails() String
        +isBorrowable() boolean
    }

    class EBook {
        -String fileFormat
        -String downloadUrl
        +getItemType() String
        +getDetails() String
        +isBorrowable() boolean
    }

    class Journal {
        -String volume
        -String issue
        +getItemType() String
        +getDetails() String
    }

    class Category {
        -int id
        -String name
    }

    class Author {
        -int id
        -String name
    }

    LibraryItem <|-- Book
    LibraryItem <|-- EBook
    LibraryItem <|-- Journal
    Borrowable <|.. Book
    Borrowable <|.. EBook
    LibraryItem --> Category : belongs to
    LibraryItem o-- Author : written by

    class FinePolicy {
        <<interface>>
        +overdueDays(LocalDate, LocalDate) int
        +calculateFine(int) BigDecimal
        +ratePerDay() BigDecimal
    }

    class DailyFinePolicy {
        -BigDecimal ratePerDay
        +overdueDays(LocalDate, LocalDate) int
        +calculateFine(int) BigDecimal
    }

    class GracePeriodFinePolicy {
        -BigDecimal ratePerDay
        -int gracePeriodDays
        +overdueDays(LocalDate, LocalDate) int
        +calculateFine(int) BigDecimal
    }

    class LoanService {
        -FinePolicy finePolicy
        +borrow(long, long, long) BorrowReceipt
        +returnBook(long) ReturnReceipt
        +setFinePolicy(FinePolicy) void
    }

    FinePolicy <|.. DailyFinePolicy
    FinePolicy <|.. GracePeriodFinePolicy
    LoanService --> FinePolicy : uses Strategy
```

---

## 6. Ringkasan Naskah Presentasi (Siap Baca)

> *"Pada sistem SmartLib, konsep Pemrograman Berorientasi Objek diterapkan secara menyeluruh di seluruh fitur utama. Pada fitur katalog dan pengelolaan koleksi, kami menggunakan **Abstract Class** `LibraryItem` yang diwarisi oleh `Book`, `EBook`, dan `Journal`, serta **Interface** `Borrowable` yang memisahkan koleksi yang dapat dipinjam dengan jurnal yang hanya dibaca di tempat. Melalui **Polimorfisme**, pemanggilan `getDetails()` pada detail katalog otomatis menyesuaikan informasi tiap jenis koleksi.*
>
> *Untuk menjaga keamanan dan validitas data anggota, akun pengguna, dan eksemplar, kami menerapkan **Enkapsulasi** penuh berupa atribut `private`, validasi pada setiap setter, dan pembungkusan list menjadi `unmodifiable`. Pada fitur autentikasi dan otorisasi menu, kami menerapkan **Singleton Pattern** pada `AuthService` agar sesi pengguna terpusat, dikombinasikan dengan **Rich Enum** `Role` dan `Permission` untuk kontrol akses RBAC.*
>
> *Pada fitur pengembalian buku dan pengaturan kebijakan Admin, kami menerapkan **Strategy Pattern** melalui interface `FinePolicy` (`DailyFinePolicy` dan `GracePeriodFinePolicy`) sehingga Admin dapat mengganti kebijakan perhitungan denda secara langsung saat aplikasi berjalan tanpa mengubah kode transaksi di `LoanService`. Terakhir, seluruh query database MySQL dipisahkan menggunakan **DAO Pattern**, dilengkapi **Dependency Injection**, **Custom Exception**, dan **Java Record** yang bersifat immutable untuk bukti transaksi."*
