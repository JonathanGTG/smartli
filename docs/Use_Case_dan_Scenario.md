# DOKUMEN PERANCANGAN USE CASE & USE CASE SCENARIO
## LAPORAN AKHIR TUGAS BESAR PEMROGRAMAN BERORIENTASI OBJEK LANJUTAN
### SISTEM MANAJEMEN PERPUSTAKAAN (SMARTLIB) — KELOMPOK SMARTLIB

---

## 2.3 Use Case

### 2.3.1 Diagram Use Case
Diagram Use Case berikut menggambarkan interaksi fungsional antara tiga aktor utama (**Admin**, **Petugas Perpustakaan**, dan **Anggota**) dengan sistem **SmartLib**, termasuk batasan sistem (*system boundary*) serta relasi *dependency* (`<<include>>` dan `<<extend>>`).

```mermaid
graph LR
    %% Actors
    Admin["fa:fa-user-tie Admin"]
    Petugas["fa:fa-user Petugas"]
    Anggota["fa:fa-graduation-cap Anggota"]

    %% Use Cases
    subgraph SmartLib System ["Sistem SmartLib (Smart Library Management System)"]
        UC1(["1. Login & Logout (Autentikasi)"])
        UC2(["2. Mengelola Akun & Role Pengguna"])
        UC3(["3. Mengelola Data Koleksi & Eksemplar"])
        UC4(["4. Mengelola Data Anggota"])
        UC5(["5. Melihat & Mencari Katalog Buku"])
        UC6(["6. Memproses Peminjaman Buku"])
        UC7(["7. Memproses Pengembalian Buku"])
        UC8(["8. Mengajukan & Membatalkan Antrean (FIFO)"])
        UC9(["9. Mengelola & Mencatat Denda"])
        UC10(["10. Melihat Dashboard & Laporan"])

        %% Sub-usecases (Include / Extend)
        UC_Val(["Validasi Syarat Peminjaman"]):::sub
        UC_Fine(["Perhitungan Denda Keterlambatan"]):::sub
        UC_Queue(["Penawaran Antrean Buku FIFO"]):::sub
    end

    classDef sub fill:#f9f,stroke:#333,stroke-width:1px,stroke-dasharray: 5 5;

    %% Admin Connections
    Admin --> UC1
    Admin --> UC2
    Admin --> UC3
    Admin --> UC4
    Admin --> UC5
    Admin --> UC6
    Admin --> UC7
    Admin --> UC9
    Admin --> UC10

    %% Petugas Connections
    Petugas --> UC1
    Petugas --> UC3
    Petugas --> UC4
    Petugas --> UC5
    Petugas --> UC6
    Petugas --> UC7
    Petugas --> UC9
    Petugas --> UC10

    %% Anggota Connections
    Anggota --> UC1
    Anggota --> UC5
    Anggota --> UC8
    Anggota -.->|"Melihat Riwayat Pinjam"| UC6
    Anggota -.->|"Melihat Informasi Denda"| UC9

    %% Include & Extend
    UC6 -.->|"<<include>>"| UC_Val
    UC7 -.->|"<<include>>"| UC_Fine
    UC7 -.->|"<<extend>>"| UC_Queue
```

*Gambar 2. Use Case Diagram SmartLib*

---

### 2.3.2 Analisis Aktor
Sistem SmartLib mengidentifikasi 3 (tiga) aktor utama yang berinteraksi langsung dengan aplikasi desktop:

1. **Anggota (Mahasiswa / Pengguna Perpustakaan)**
   - Melakukan autentikasi (login dan logout) ke dalam sistem.
   - Melihat dan mencari daftar koleksi buku pada katalog secara *real-time*.
   - Melihat informasi ketersediaan eksemplar buku.
   - Mengajukan antrean peminjaman buku (*reservation*) apabila seluruh eksemplar suatu judul buku sedang dipinjam (`BORROWED`).
   - Memantau status antrean (*Waiting*, *Offered*, *Fulfilled*, *Expired*, *Cancelled*).
   - Membatalkan antrean buku miliknya sendiri selama masih berstatus *Waiting*.
   - Melihat riwayat transaksi peminjaman buku pribadi (sedang dipinjam maupun telah dikembalikan).
   - Melihat rincian denda keterlambatan pribadi.

2. **Petugas Perpustakaan**
   - Melakukan login dan logout ke sistem operasional.
   - Mengelola master data buku (judul, kategori, penulis, dan eksemplar fisik).
   - Mengelola data anggota perpustakaan (pendaftaran anggota baru dan pembaruan informasi anggota).
   - Memproses transaksi peminjaman buku atas nama anggota dengan validasi aturan perpustakaan.
   - Memproses transaksi pengembalian buku dan memeriksa kondisi fisik eksemplar.
   - Mengelola antrean buku dan mengawasi proses penawaran eksemplar kepada antrean terdepan.
   - Mencatat pembayaran atau pembebasan denda keterlambatan buku.
   - Melihat riwayat transaksi peminjaman dan pengembalian perpustakaan.
   - Mengakses ringkasan informasi dashboard dan laporan operasional perpustakaan.

3. **Admin (Administrator Sistem)**
   - Melakukan login dan logout menggunakan kredensial administrator.
   - Mengelola akun pengguna sistem (membuat, mengubah, menonaktifkan akun pengguna, serta menetapkan peran *Admin*, *Petugas*, atau *Anggota*).
   - Mengelola master data perpustakaan (kategori, buku, penulis, eksemplar) dan data anggota.
   - Mengonfigurasi kebijakan operasional peminjaman (batas kuota buku, masa pinjam, tarif denda per hari, masa berlaku penawaran antrean).
   - Memantau seluruh aktivitas peminjaman, pengembalian, dan antrean buku FIFO.
   - Mengelola data denda dan otorisasi pembebasan (*waive*) denda.
   - Menghasilkan laporan menyeluruh mengenai aktivitas perpustakaan untuk bahan evaluasi.

---

### 2.3.3 Identifikasi Use Case

1. **Autentikasi (Login & Logout)**  
   *Aktor Terlibat:* Admin, Petugas Perpustakaan, Anggota  
   *Deskripsi:* Memungkinkan pengguna masuk ke sistem menggunakan *username* dan *password* yang dienkripsi hash (PBKDF2), memvalidasi status akun aktif, serta mengarahkan ke menu sesuai peran (*role*). Pengguna juga dapat melakukan logout untuk keluar dari sesi aplikasi.

2. **Pengelolaan Akun dan Role Pengguna**  
   *Aktor Terlibat:* Admin  
   *Deskripsi:* Memfasilitasi Admin untuk menambah pengguna baru, memperbarui profil/role, serta menonaktifkan akun pengguna yang tidak aktif agar tidak dapat mengakses sistem.

3. **Pengelolaan Data Koleksi dan Eksemplar**  
   *Aktor Terlibat:* Admin, Petugas Perpustakaan  
   *Deskripsi:* Menangani operasi penambahan, pengubahan, dan pemantauan data kategori, data penulis, judul koleksi (*LibraryItem*), serta kode unik tiap eksemplar fisik (*ItemCopy*) beserta statusnya (`AVAILABLE`, `BORROWED`, `RESERVED`, `DAMAGED`, `LOST`).

4. **Pengelolaan Data Anggota**  
   *Aktor Terlibat:* Admin, Petugas Perpustakaan  
   *Deskripsi:* Menangani pendaftaran anggota perpustakaan baru, pembaruan kontak, pengaturan masa berlaku keanggotaan, serta pemantauan keaktifan anggota.

5. **Melihat dan Mencari Katalog Buku**  
   *Aktor Terlibat:* Admin, Petugas Perpustakaan, Anggota  
   *Deskripsi:* Menampilkan daftar katalog buku perpustakaan secara lengkap dan menyediakan filter pencarian berdasarkan judul, penulis, kategori, atau ISBN beserta status ketersediaan eksemplar secara *real-time*.

6. **Memproses Peminjaman Buku**  
   *Aktor Terlibat:* Admin, Petugas Perpustakaan (atas nama Anggota)  
   *Deskripsi:* Memproses transaksi peminjaman buku untuk anggota setelah melewati pemeriksaan kelayakan pinjam. Sistem secara otomatis menetapkan tanggal jatuh tempo (7 hari kalender) dan mengubah status eksemplar menjadi `BORROWED`.

7. **Memproses Pengembalian Buku**  
   *Aktor Terlibat:* Admin, Petugas Perpustakaan  
   *Deskripsi:* Memproses pengembalian eksemplar buku, mencatat tanggal kembali, mengecek kondisi fisik buku, menghitung denda keterlambatan secara otomatis, dan memperbarui status eksemplar.

8. **Pengajuan dan Pembatalan Antrean Buku (FIFO)**  
   *Aktor Terlibat:* Anggota  
   *Deskripsi:* Memfasilitasi anggota untuk memesan antrean bagi judul buku yang seluruh stok eksemplarnya sedang kosong (`BORROWED`). Sistem mengatur antrean secara FIFO dan memberikan hak pembatalan antrean selama status masih *Waiting*.

9. **Pengelolaan dan Pembayaran Denda**  
   *Aktor Terlibat:* Admin, Petugas Perpustakaan, Anggota  
   *Deskripsi:* Menampilkan rincian denda akibat keterlambatan pengembalian buku (Rp2.000/hari). Anggota dapat melihat denda miliknya, sedangkan Admin dan Petugas dapat mencatat pelunasan denda (*PAID*) atau pembebasan denda (*WAIVED*).

10. **Melihat Dashboard dan Laporan Perpustakaan**  
    *Aktor Terlibat:* Admin, Petugas Perpustakaan  
    *Deskripsi:* Menampilkan visualisasi data statistik (total koleksi, eksemplar tersedia, peminjaman aktif, peminjaman terlambat) dan menyajikan laporan mendalam (buku terpopuler, anggota aktif, dan tren peminjaman bulanan).

---

### 2.3.4 Hubungan Antar Use Case (Include & Extend)

- **`<<include>>` Memproses Peminjaman Buku ke Validasi Syarat Peminjaman:**  
  Use Case *Memproses Peminjaman Buku* memiliki hubungan *include* dengan *Validasi Syarat Peminjaman* karena setiap transaksi pinjam mutlak harus melewati verifikasi status keaktifan anggota, masa berlaku keanggotaan, kuota pinjaman aktif (maksimal 3 eksemplar), ketiadaan tunggakan denda keterlambatan, dan kepastian status eksemplar berstatus `AVAILABLE`.
- **`<<include>>` Memproses Pengembalian Buku ke Perhitungan Denda Keterlambatan:**  
  Use Case *Memproses Pengembalian Buku* memiliki hubungan *include* dengan *Perhitungan Denda Keterlambatan* karena sistem secara otomatis mengevaluasi tanggal pengembalian terhadap tanggal jatuh tempo untuk menentukan ada tidaknya denda denda (Rp2.000/hari/eksemplar).
- **`<<extend>>` Memproses Pengembalian Buku ke Penawaran Antrean Buku (FIFO):**  
  Use Case *Memproses Pengembalian Buku* memiliki relasi *extend* dengan *Penawaran Antrean Buku (FIFO)* karena alur penawaran antrean hanya akan dipicu secara kondisional, yaitu apabila buku yang dikembalikan memiliki daftar pemohon antrean berstatus `WAITING`. Jika ada, status buku langsung dialokasikan menjadi `RESERVED` dengan tenggat 24 jam untuk anggota antrean pertama.

---

## 2.5 Use Case Scenario

**Use Case Title :** Sistem Manajemen Perpustakaan (SmartLib)  
**Primary Actor :** Admin, Petugas Perpustakaan, dan Anggota  
**Description :** Use case scenario ini mendokumentasikan secara rinci langkah interaksi antara aktor (Admin, Petugas, dan Anggota) dengan sistem SmartLib, mulai dari skenario normal (berhasil) hingga skenario alternatif (penanganan kesalahan/validasi gagal) pada seluruh proses bisnis perpustakaan.

---

### 2.5.1 Use Case Login

- **Aktor Terlibat :** Admin, Petugas Perpustakaan, Anggota
- **Tujuan :** Melakukan verifikasi identitas pengguna dan memberikan hak akses menu utama sesuai role masing-masing.
- **Pra-kondisi :** Pengguna telah terdaftar di database dengan status `ACTIVE` dan aplikasi SmartLib dalam kondisi menyala.
- **Pasca-kondisi :** Pengguna berhasil masuk ke antarmuka aplikasi sesuai dengan hak akses perannya (*Dashboard Router*).

**Alur Utama :**
1. Pengguna membuka aplikasi SmartLib dan sistem menampilkan form Login.
2. Pengguna memasukkan *username* dan *password*.
3. Pengguna menekan tombol "Login".
4. Sistem memverifikasi kredensial pengguna dengan mencocokkan *username* dan verifikasi *hash* password (PBKDF2).
5. Sistem memeriksa status akun pengguna (harus `ACTIVE`).
6. Sistem menyimpan data sesi pengguna saat ini (*session/currentUser*).
7. Sistem membuka halaman Dashboard utama sesuai dengan role pengguna.

**Alur Alternatif :**
- 4a. *Username tidak ditemukan atau password salah:* Sistem menampilkan pesan "Username atau password salah" dan kursor kembali ke form input.
- 5a. *Akun berstatus nonaktif (INACTIVE):* Sistem menampilkan pesan "Akun Anda berstatus nonaktif. Silakan hubungi Administrator" dan membatalkan proses login.

**Tabel Skenario Use Case Login :**

| Aktor | Sistem |
|---|---|
| **Skenario Normal:** | |
| 1. Memasukkan *username* dan *password* | |
| 2. Menekan tombol "Login" | |
| | 3. Memverifikasi kredensial pengguna (*PBKDF2 Password Verification*) |
| | 4. Memeriksa status akun pengguna (`ACTIVE`) |
| | 5. Menyimpan sesi login pengguna |
| | 6. Menampilkan halaman Dashboard sesuai role pengguna (*Admin/Petugas/Anggota*) |
| **Skenario Alternatif:** | |
| 1. Memasukkan *username* atau *password* yang salah | |
| | 2. Menampilkan pesan error "Username atau password salah" |
| 3. Akun pengguna berstatus `INACTIVE` | |
| | 4. Menampilkan pesan penolakan "Akun Anda berstatus nonaktif" |

---

### 2.5.2 Use Case Melihat dan Mencari Katalog Buku

- **Aktor :** Anggota, Petugas Perpustakaan, Admin
- **Tujuan :** Memperoleh informasi rincian koleksi buku serta memantau jumlah eksemplar yang tersedia secara *real-time*.
- **Pra-kondisi :** Pengguna telah berhasil login ke dalam sistem.
- **Pasca-kondisi :** Sistem menampilkan daftar buku dan status ketersediaan masing-masing eksemplar.

**Alur Utama :**
1. Pengguna memilih menu "Katalog Buku".
2. Sistem menampilkan daftar seluruh koleksi buku yang mencakup informasi judul, penulis, kategori, penerbit, dan jumlah stok tersedia.
3. Pengguna memasukkan kata kunci pencarian pada kolom pencarian (judul/penulis/kategori/ISBN).
4. Pengguna menekan tombol "Cari".
5. Sistem memfilter data buku dan menampilkan daftar koleksi yang relevan beserta ketersediaan eksemplar fisiknya.

**Alur Alternatif :**
- 5a. *Buku tidak ditemukan:* Sistem menampilkan informasi bahwa data buku yang dicari tidak tersedia dalam koleksi.

**Tabel Skenario Use Case Melihat dan Mencari Katalog Buku :**

| Aktor | Sistem |
|---|---|
| **Skenario Normal:** | |
| 1. Memilih menu "Katalog Buku" | |
| | 2. Menampilkan tabel koleksi buku dan jumlah ketersediaan eksemplar |
| 3. Memasukkan kata kunci pencarian (judul/penulis/kategori) | |
| 4. Menekan tombol "Cari" | |
| | 5. Menampilkan hasil pencarian buku sesuai kata kunci |
| **Skenario Alternatif:** | |
| 1. Kata kunci yang dimasukkan tidak cocok dengan koleksi apa pun | |
| | 2. Menampilkan pesan informasi "Data koleksi buku tidak ditemukan" |

---

### 2.5.3 Use Case Mengelola Data Koleksi dan Eksemplar

- **Aktor :** Admin, Petugas Perpustakaan
- **Tujuan :** Menambah, memperbarui, atau menghapus judul buku serta mengelola nomor kode eksemplar fisik buku.
- **Pra-kondisi :** Pengguna telah login sebagai Admin atau Petugas yang memiliki hak akses pengelolaan buku.
- **Pasca-kondisi :** Perubahan data buku dan eksemplar tersimpan ke dalam database MySQL.

**Alur Utama :**
1. Pengguna membuka menu "Kelola Koleksi".
2. Pengguna memilih aksi: Tambah Judul Baru, Edit Judul, atau Tambah Eksemplar Buku.
3. Pengguna mengisi form data buku (ISBN, judul, penerbit, tahun terbit, kategori, penulis) atau mengisi nomor barcode eksemplar fisik.
4. Pengguna menekan tombol "Simpan".
5. Sistem memvalidasi kelengkapan data isian dan keunikan kode buku/eksemplar.
6. Sistem menyimpan data ke database dan me-refresh daftar koleksi.

**Alur Alternatif :**
- 5a. *Kolom isian wajib tidak lengkap atau ISBN duplikat:* Sistem menampilkan pesan peringatan data belum valid.
- 5b. *Mencoba menghapus buku yang memiliki transaksi peminjaman aktif:* Sistem menolak penghapusan data dan menampilkan pesan "Buku tidak dapat dihapus karena eksemplar sedang dalam peminjaman".

**Tabel Skenario Use Case Mengelola Data Koleksi dan Eksemplar :**

| Aktor | Sistem |
|---|---|
| **Skenario Normal:** | |
| 1. Membuka menu "Kelola Koleksi" | |
| 2. Memilih aksi Tambah/Edit dan mengisi formulir data buku/eksemplar | |
| 3. Menekan tombol "Simpan" | |
| | 4. Melakukan validasi data isian dan integritas database |
| | 5. Menyimpan data ke database MySQL |
| | 6. Menampilkan pesan sukses dan memperbarui tabel koleksi |
| **Skenario Alternatif:** | |
| 1. Input kode ISBN atau eksemplar sudah pernah terdaftar | |
| | 2. Menampilkan pesan error "Kode identitas buku sudah terdaftar" |
| 3. Menghapus data buku yang sedang dipinjam | |
| | 4. Menampilkan pesan penolakan penghapusan data |

---

### 2.5.4 Use Case Mengelola Data Anggota

- **Aktor :** Admin, Petugas Perpustakaan
- **Tujuan :** Mendaftarkan anggota baru, memperbarui informasi profil anggota, serta memverifikasi masa aktif keanggotaan.
- **Pra-kondisi :** Pengguna telah login sebagai Admin atau Petugas.
- **Pasca-kondisi :** Data anggota tersimpan di database dan terhubung dengan akun pengguna.

**Alur Utama :**
1. Pengguna membuka menu "Kelola Anggota".
2. Pengguna menekan tombol "Tambah Anggota" atau memilih anggota yang ada untuk diedit.
3. Pengguna memasukkan data: nomor identitas anggota, nama lengkap, kontak/telepon, email, dan masa berlaku keanggotaan.
4. Pengguna menekan tombol "Simpan".
5. Sistem memvalidasi kelengkapan data dan keunikan kode anggota.
6. Sistem menyimpan data ke tabel `members` dan menampilkan pesan konfirmasi.

**Alur Alternatif :**
- 5a. *Kode anggota sudah digunakan:* Sistem menampilkan pesan penolakan dan meminta kode anggota lain.

**Tabel Skenario Use Case Mengelola Data Anggota :**

| Aktor | Sistem |
|---|---|
| **Skenario Normal:** | |
| 1. Membuka menu "Kelola Anggota" | |
| 2. Mengisi formulir data profil anggota | |
| 3. Menekan tombol "Simpan" | |
| | 4. Memverifikasi keunikan data dan kelengkapan kolom wajib |
| | 5. Menyimpan data anggota ke database |
| | 6. Menampilkan pesan notifikasi berhasil |
| **Skenario Alternatif:** | |
| 1. Data kode anggota sudah ada di sistem | |
| | 2. Menampilkan pesan error "Kode anggota telah terdaftar" |

---

### 2.5.5 Use Case Memproses Peminjaman Buku

- **Aktor :** Petugas Perpustakaan, Admin (atas permintaan Anggota)
- **Tujuan :** Mencatat transaksi peminjaman buku untuk anggota setelah seluruh syarat peminjaman divalidasi oleh sistem.
- **Pra-kondisi :** Petugas telah login ke sistem, anggota berstatus `ACTIVE`, dan buku yang dipilih berstatus `AVAILABLE`.
- **Pasca-kondisi :** Transaksi peminjaman tersimpan di tabel `loans`, status eksemplar berubah menjadi `BORROWED`, dan tanggal jatuh tempo ditentukan 7 hari ke depan.

**Alur Utama :**
1. Petugas membuka menu "Transaksi Peminjaman".
2. Petugas memilih atau memasukkan kode anggota perpustakaan.
3. Petugas memasukkan kode eksemplar buku yang ingin dipinjam.
4. Petugas menekan tombol "Proses Peminjaman".
5. Sistem menjalankan validasi syarat peminjaman:
   - Memastikan status anggota adalah `ACTIVE` dan kartu masih berlaku.
   - Memastikan jumlah buku yang sedang dipinjam anggota kurang dari batas maksimum (maks. 3 eksemplar).
   - Memastikan anggota tidak memiliki tanggungan denda keterlambatan (`UNPAID`).
   - Memastikan eksemplar buku berstatus `AVAILABLE`.
6. Sistem melakukan transaksi database atomik: mencatat transaksi pinjam, menetapkan tanggal jatuh tempo (7 hari kalender), dan mengubah status eksemplar menjadi `BORROWED`.
7. Sistem menampilkan ringkasan transaksi berhasil beserta tanggal jatuh tempo.

**Alur Alternatif :**
- 5a. *Batas kuota pinjaman terlampaui:* Sistem menolak dan menampilkan pesan "Peminjaman ditolak: Anggota telah mencapai batas maksimal 3 eksemplar pinjaman".
- 5b. *Terdapat tunggakan denda:* Sistem menolak dan menampilkan pesan "Peminjaman ditolak: Anggota masih memiliki tagihan denda keterlambatan".
- 5c. *Eksemplar sedang dipinjam / tidak berstatus AVAILABLE:* Sistem menolak dan menampilkan pesan "Eksemplar sedang tidak tersedia untuk dipinjam".

**Tabel Skenario Use Case Memproses Peminjaman Buku :**

| Aktor | Sistem |
|---|---|
| **Skenario Normal:** | |
| 1. Membuka menu "Transaksi Peminjaman" | |
| 2. Memasukkan kode anggota dan kode eksemplar buku | |
| 3. Menekan tombol "Proses Peminjaman" | |
| | 4. Memvalidasi seluruh syarat peminjaman (*include: Validasi*) |
| | 5. Menghitung tanggal jatuh tempo (tanggal pinjam + 7 hari) |
| | 6. Menyimpan transaksi dan memperbarui status eksemplar menjadi `BORROWED` (Atomic Transaction) |
| | 7. Menampilkan rincian transaksi peminjaman yang sukses |
| **Skenario Alternatif:** | |
| 1. Anggota melanggar syarat (kuota penuh / denda aktif / buku dipinjam) | |
| | 2. Menampilkan pesan penolakan spesifik dan membatalkan peminjaman |

---

### 2.5.6 Use Case Memproses Pengembalian Buku

- **Aktor :** Petugas Perpustakaan, Admin
- **Tujuan :** Mencatat pengembalian eksemplar buku, memeriksa keterlambatan, menghitung denda otomatis, dan memperbarui status ketersediaan atau meneruskannya ke antrean.
- **Pra-kondisi :** Petugas telah login dan eksemplar buku berstatus sedang dipinjam (`BORROWED`).
- **Pasca-kondisi :** Status peminjaman menjadi `RETURNED`, denda tercatat (jika terlambat), dan status eksemplar diperbarui (`AVAILABLE` atau `RESERVED`).

**Alur Utama :**
1. Petugas membuka menu "Pengembalian Buku".
2. Petugas menginputkan kode eksemplar buku yang dikembalikan.
3. Sistem menampilkan data peminjaman aktif yang terkait dengan eksemplar tersebut.
4. Petugas memeriksa kondisi buku dan menekan tombol "Proses Pengembalian".
5. Sistem memeriksa tanggal pengembalian terhadap tanggal jatuh tempo:
   - Jika kembali tepat waktu: Keterlambatan = 0 hari, denda = Rp0.
   - Jika terlambat: Sistem menghitung denda secara otomatis dengan rumus `Hari Keterlambatan × Rp2.000` dan mencatat status denda `UNPAID`.
6. Sistem memperbarui status detail peminjaman menjadi `RETURNED`.
7. Sistem memeriksa daftar antrean (*extend: Penawaran Antrean FIFO*):
   - Jika ada antrean `WAITING`: Status eksemplar diubah menjadi `RESERVED` dan penawaran diberikan kepada anggota terdepan selama 24 jam.
   - Jika tidak ada antrean: Status eksemplar dikembalikan menjadi `AVAILABLE`.
8. Sistem menampilkan bukti konfirmasi pengembalian buku beserta rincian denda jika ada.

**Alur Alternatif :**
- 4a. *Buku dalam kondisi rusak atau hilang:* Petugas menandai kondisi buku sebagai `DAMAGED` atau `LOST`, sistem mencatat status tersebut tanpa mengubah status buku menjadi `AVAILABLE`.

**Tabel Skenario Use Case Memproses Pengembalian Buku :**

| Aktor | Sistem |
|---|---|
| **Skenario Normal:** | |
| 1. Membuka menu "Pengembalian Buku" | |
| 2. Menginputkan kode eksemplar buku | |
| | 3. Menampilkan rincian data peminjam dan jatuh tempo |
| 4. Memeriksa kondisi buku dan menekan "Proses Pengembalian" | |
| | 5. Menghitung hari keterlambatan dan kalkulasi denda (*include: Hitung Denda*) |
| | 6. Memperbarui status peminjaman menjadi `RETURNED` |
| | 7. Mengecek antrean buku FIFO (*extend: Penawaran Antrean*) |
| | 8. Mengubah status eksemplar (`AVAILABLE` atau `RESERVED`) |
| | 9. Menampilkan konfirmasi pengembalian dan informasi tagihan denda |
| **Skenario Alternatif:** | |
| 1. Eksemplar buku rusak atau hilang | |
| | 2. Memperbarui status eksemplar menjadi `DAMAGED` / `LOST` dan menerbitkan tagihan penggantian |

---

### 2.5.7 Use Case Mengajukan dan Membatalkan Antrean Buku (FIFO)

- **Aktor :** Anggota
- **Tujuan :** Mengajukan pemesanan antrean untuk judul buku yang stoknya sedang habis, atau membatalkan antrean yang telah diajukan sebelumnya.
- **Pra-kondisi :** Anggota telah login dan seluruh eksemplar pada judul buku yang diinginkan berstatus `BORROWED`.
- **Pasca-kondisi :** Permintaan antrean tersimpan dengan status *Waiting* sesuai urutan FIFO, atau berstatus *Cancelled* jika dibatalkan.

**Alur Utama (Pengajuan Antrean) :**
1. Anggota melihat buku pada katalog yang memiliki stok ketersediaan 0.
2. Anggota menekan tombol "Ajukan Antrean".
3. Sistem memeriksa bahwa anggota belum memiliki antrean aktif untuk judul buku yang sama.
4. Sistem mencatat antrean ke dalam tabel `reservations` dengan waktu pengajuan sistem, status `WAITING`, dan nomor urut FIFO.
5. Sistem menampilkan konfirmasi pengajuan antrean berhasil beserta nomor urut antrean.

**Alur Alternatif (Pembatalan Antrean) :**
- 1a. Anggota membuka menu "Antrean Saya".
- 2a. Anggota memilih antrean buku yang masih berstatus `WAITING` dan menekan "Batalkan Antrean".
- 3a. Sistem memperbarui status antrean menjadi `CANCELLED` dan menampilkan pesan pembatalan berhasil.

**Alur Alternatif (Validasi Gagal) :**
- 3b. *Anggota telah memiliki antrean aktif pada buku tersebut:* Sistem menolak pengajuan dan menampilkan pesan "Anda sudah memiliki antrean aktif untuk judul buku ini".

**Tabel Skenario Use Case Mengajukan dan Membatalkan Antrean Buku :**

| Aktor | Sistem |
|---|---|
| **Skenario Normal (Pengajuan):** | |
| 1. Memilih judul buku yang sedang habis pada katalog | |
| 2. Menekan tombol "Ajukan Antrean" | |
| | 3. Memeriksa ketiadaan antrean ganda oleh anggota |
| | 4. Menyimpan data antrean dengan status `WAITING` (FIFO) |
| | 5. Menampilkan nomor antrean dan konfirmasi sukses |
| **Skenario Normal (Pembatalan):** | |
| 1. Membuka menu "Antrean Saya" | |
| 2. Memilih antrean berstatus `WAITING` dan menekan "Batalkan Antrean" | |
| | 3. Mengubah status antrean menjadi `CANCELLED` |
| | 4. Menampilkan konfirmasi pembatalan antrean |
| **Skenario Alternatif:** | |
| 1. Anggota mengajukan antrean kedua pada judul buku yang sama | |
| | 2. Menampilkan pesan penolakan antrean duplikat |

---

### 2.5.8 Use Case Mengelola dan Mencatat Denda

- **Aktor :** Petugas Perpustakaan, Admin (Anggota dapat melihat denda miliknya)
- **Tujuan :** Mengelola data denda keterlambatan dan mencatat status pembayaran denda.
- **Pra-kondisi :** Terdapat catatan denda keterlambatan berstatus `UNPAID` di database.
- **Pasca-kondisi :** Status denda diperbarui menjadi `PAID` (Lunas) atau `WAIVED` (Dibebaskan).

**Alur Utama :**
1. Petugas membuka menu "Manajemen Denda".
2. Petugas mencari data denda berdasarkan nama anggota atau nomor transaksi.
3. Sistem menampilkan daftar denda aktif (`UNPAID`) beserta nominal tagihan dan jumlah hari keterlambatan.
4. Anggota membayar tagihan denda secara tunai ke petugas.
5. Petugas menekan tombol "Bayar Denda".
6. Sistem memvalidasi transaksi dan mengubah status denda menjadi `PAID` serta mencatat waktu pelunasan.
7. Sistem menampilkan bukti penerimaan pelunasan denda.

**Alur Alternatif :**
- 5a. *Pembebasan denda oleh Admin (Waive):* Admin memilih opsi "Bebaskan Denda", sistem memperbarui status denda menjadi `WAIVED` sesuai wewenang khusus Admin.

**Tabel Skenario Use Case Mengelola dan Mencatat Denda :**

| Aktor | Sistem |
|---|---|
| **Skenario Normal:** | |
| 1. Membuka menu "Manajemen Denda" | |
| 2. Memilih data denda anggota yang berstatus `UNPAID` | |
| | 3. Menampilkan rincian hari keterlambatan dan nominal tagihan |
| 4. Menerima pembayaran dan menekan tombol "Bayar Denda" | |
| | 5. Memperbarui status denda menjadi `PAID` di database |
| | 6. Menampilkan bukti konfirmasi pelunasan denda |
| **Skenario Alternatif:** | |
| 1. Admin memberikan kebijakan pembebasan denda (*Waive*) | |
| | 2. Memperbarui status denda menjadi `WAIVED` dan menyimpan riwayat otorisasi |

---

### 2.5.9 Use Case Melihat Dashboard dan Laporan Perpustakaan

- **Aktor :** Admin, Petugas Perpustakaan
- **Tujuan :** Memantau indikator operasional perpustakaan secara terpadu dan melihat rekapitulasi laporan aktivitas.
- **Pra-kondisi :** Pengguna telah login sebagai Admin atau Petugas.
- **Pasca-kondisi :** Tampilan visual statistik dan tabel laporan berkala berhasil disajikan kepada pengguna.

**Alur Utama :**
1. Pengguna membuka tampilan Dashboard aplikasi.
2. Sistem secara otomatis memuat kartu ringkasan statistik: total judul buku, total anggota, total peminjaman aktif, dan jumlah buku yang terlambat.
3. Pengguna memilih menu "Laporan".
4. Sistem membuka antarmuka Laporan (*ReportFrame*) dengan kategori tab:
   - Tab 1: Daftar Peminjaman Terlambat (*Overdue*).
   - Tab 2: Buku Populer (Top-10 buku paling sering dipinjam).
   - Tab 3: Rangkuman Aktivitas Anggota.
   - Tab 4: Statistik Tren Peminjaman Bulanan.
5. Pengguna menavigasi tab laporan yang diinginkan untuk melakukan pemantauan atau evaluasi data.

**Alur Alternatif :**
- 2a. *Koneksi database terputus saat memuat dashboard:* Sistem menampilkan notifikasi peringatan kegagalan pemuatan data.

**Tabel Skenario Use Case Melihat Dashboard dan Laporan Perpustakaan :**

| Aktor | Sistem |
|---|---|
| **Skenario Normal:** | |
| 1. Mengakses menu Dashboard utama SmartLib | |
| | 2. Menghitung dan menyajikan kartu metrik statistik secara *real-time* |
| 3. Memilih menu "Laporan" | |
| | 4. Menampilkan antarmuka Laporan dengan tab kategori |
| 5. Memilih salah satu tab laporan | |
| | 6. Menampilkan tabel rincian data laporan yang terstruktur |
| **Skenario Alternatif:** | |
| 1. Gangguan komunikasi dengan basis data MySQL | |
| | 2. Menampilkan pesan error "Gagal memuat data laporan dari basis data" |

---

### 2.5.10 Use Case Mengelola Akun dan Role Pengguna

- **Aktor :** Admin
- **Tujuan :** Mengontrol akun pengguna sistem, mendaftarkan staf perpustakaan baru, dan mengelola hak akses (*Role-Based Access Control*).
- **Pra-kondisi :** Pengguna login dengan peran khusus sebagai Admin (*Role: ADMIN*).
- **Pasca-kondisi :** Data akun pengguna tersimpan di database dengan password terenkripsi hash PBKDF2.

**Alur Utama :**
1. Admin membuka menu "Kelola Pengguna".
2. Admin menekan tombol "Tambah Pengguna Baru".
3. Admin mengisikan data: *username*, *password*, nama lengkap, dan menentukan peran (*Admin*, *Petugas*, atau *Anggota*).
4. Admin menekan tombol "Simpan".
5. Sistem meng-hash password menggunakan PBKDF2 dengan *salt* acak unik.
6. Sistem menyimpan data ke tabel `users` dan memetakan hak akses ke tabel `roles`.
7. Sistem memperbarui tabel pengguna dan menampilkan pesan konfirmasi berhasil.

**Alur Alternatif :**
- 5a. *Username sudah digunakan:* Sistem menolak penyimpanan dan menampilkan pesan "Username sudah terdaftar".
- 5b. *Admin mencoba menonaktifkan akun Admin aktif terakhir:* Sistem menolak tindakan dengan pesan keamanan "Tidak dapat menonaktifkan akun admin aktif terakhir".

**Tabel Skenario Use Case Mengelola Akun dan Role Pengguna :**

| Aktor | Sistem |
|---|---|
| **Skenario Normal:** | |
| 1. Membuka menu "Kelola Pengguna" | |
| 2. Mengisi formulir data pengguna baru dan memilih *role* | |
| 3. Menekan tombol "Simpan" | |
| | 4. Melakukan enkripsi hash pada password (PBKDF2) |
| | 5. Menyimpan data akun dan peran ke database |
| | 6. Menampilkan notifikasi sukses dan memperbarui tabel pengguna |
| **Skenario Alternatif:** | |
| 1. *Username* yang dimasukkan telah digunakan | |
| | 2. Menampilkan pesan error "Username sudah terdaftar" |
| 3. Mencoba menonaktifkan akun Admin aktif terakhir | |
| | 4. Menolak aksi dan menampilkan pesan peringatan keamanan |
