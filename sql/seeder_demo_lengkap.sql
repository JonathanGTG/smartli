-- =====================================================================
-- SmartLib — Master Seeder Demo Lengkap (Seluruh Fitur & Edge Case)
-- Database : smartlib
--
-- Akun Login Siap Pakai:
--   Admin   : admin      / Admin#123
--   Petugas : petugas1   / Petugas#123  (Rina Kartika)
--             petugas2   / Petugas#123  (Hendrik Situmorang)
--             kevin      / (password akun kevin sebelumnya)
--   Anggota : anggota1 .. anggota6 / Anggota#123 (Aktif)
--             anggota7   / Anggota#123  (Nonaktif - uji blokir login)
--             251402057  / (password akun Jonathan Ginting sebelumnya)
--             rio2       / (password akun Rio sebelumnya)
-- =====================================================================

USE smartlib;

SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE fines;
TRUNCATE TABLE reservations;
TRUNCATE TABLE loan_items;
TRUNCATE TABLE loans;
TRUNCATE TABLE item_copies;
TRUNCATE TABLE item_authors;
TRUNCATE TABLE library_items;
TRUNCATE TABLE authors;
TRUNCATE TABLE categories;
TRUNCATE TABLE members;
TRUNCATE TABLE users;
TRUNCATE TABLE roles;

SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- 1. roles
-- ---------------------------------------------------------------------
INSERT INTO roles (id, name) VALUES
(1, 'ADMIN'),
(2, 'PETUGAS'),
(3, 'ANGGOTA');

-- ---------------------------------------------------------------------
-- 2. users
-- ---------------------------------------------------------------------
INSERT INTO users (id, username, password_hash, full_name, role_id, status, nim, study_program, email) VALUES
(1,  'admin',     'pbkdf2$120000$MQOxu4SQd1Vnu3cRM1x77A==$YPlW+7f0btNdSV9P5d4EPQnZJCT38QTP4SfAQqIX6E4=', 'Administrator SmartLib', 1, 'ACTIVE',   NULL,        NULL,                   'admin@smartlib.ac.id'),
(2,  'petugas1',  'pbkdf2$120000$jtzUX6uBaWSfClV4IEnCYg==$O5gogG/x6McUo15Y2COq5GyxPyz0vVj6erWnM2YMaY0=', 'Rina Kartika',           2, 'ACTIVE',   NULL,        NULL,                   'petugas1@smartlib.ac.id'),
(3,  'petugas2',  'pbkdf2$120000$jtzUX6uBaWSfClV4IEnCYg==$O5gogG/x6McUo15Y2COq5GyxPyz0vVj6erWnM2YMaY0=', 'Hendrik Situmorang',     2, 'ACTIVE',   NULL,        NULL,                   'petugas2@smartlib.ac.id'),
(4,  'anggota1',  'pbkdf2$120000$w/xL04VPxT1xIMAjKw8RFA==$jUxt8XIuf6yLH0hL8XKKZr13DQicoDx/dpxBXlwTARY=', 'Andi Pratama',           3, 'ACTIVE',   '251402001', 'Teknologi Informasi',  'andi.pratama@smartlib.ac.id'),
(5,  'anggota2',  'pbkdf2$120000$w/xL04VPxT1xIMAjKw8RFA==$jUxt8XIuf6yLH0hL8XKKZr13DQicoDx/dpxBXlwTARY=', 'Budi Santoso',           3, 'ACTIVE',   '251402002', 'Ilmu Komputer',        'budi.santoso@smartlib.ac.id'),
(6,  'anggota3',  'pbkdf2$120000$w/xL04VPxT1xIMAjKw8RFA==$jUxt8XIuf6yLH0hL8XKKZr13DQicoDx/dpxBXlwTARY=', 'Citra Dewi Lestari',     3, 'ACTIVE',   '251402003', 'Sistem Informasi',     'citra.dewi@smartlib.ac.id'),
(7,  'anggota4',  'pbkdf2$120000$w/xL04VPxT1xIMAjKw8RFA==$jUxt8XIuf6yLH0hL8XKKZr13DQicoDx/dpxBXlwTARY=', 'Dimas Saputra',          3, 'ACTIVE',   '251402004', 'Teknologi Informasi',  'dimas.saputra@smartlib.ac.id'),
(8,  'anggota5',  'pbkdf2$120000$w/xL04VPxT1xIMAjKw8RFA==$jUxt8XIuf6yLH0hL8XKKZr13DQicoDx/dpxBXlwTARY=', 'Eka Putri Ramadhani',    3, 'ACTIVE',   '251402005', 'Ilmu Komputer',        'eka.putri@smartlib.ac.id'),
(9,  'anggota6',  'pbkdf2$120000$w/xL04VPxT1xIMAjKw8RFA==$jUxt8XIuf6yLH0hL8XKKZr13DQicoDx/dpxBXlwTARY=', 'Fajar Nugroho',          3, 'ACTIVE',   '251402006', 'Teknik Elektro',       'fajar.nugroho@smartlib.ac.id'),
(10, 'anggota7',  'pbkdf2$120000$w/xL04VPxT1xIMAjKw8RFA==$jUxt8XIuf6yLH0hL8XKKZr13DQicoDx/dpxBXlwTARY=', 'Gita Permatasari',       3, 'INACTIVE', '251402007', 'Manajemen',            'gita.permata@smartlib.ac.id'),
(11, '251402057', 'pbkdf2$120000$v2wwyg3hDxVBi5G6MkCj2w==$Kj0ztP3M5DBXh1GcCsiUpYyq1GjW6LMPfbDHhYW5XzQ=', 'Jonathan Ginting',       3, 'ACTIVE',   '251402057', 'Teknologi Informasi',  'jonathan@gmail.com'),
(12, 'kevin',     'pbkdf2$120000$gZhWPbG6fdELIb3DCPK83A==$S219OW7I0AstZTb9OhX1enR7Kd72w9qCIvf8nsX97RE=', 'Kevin Rod',              2, 'ACTIVE',   NULL,        NULL,                   NULL),
(13, 'rio2',      'pbkdf2$120000$sLi6TwcxmLFyLW3hRu8t+g==$vXh+Th+YLx6dPnobGx6GkDsqrRPOElTmU30gQGmtcD4=', 'Rio',                    3, 'ACTIVE',   '2514',      'Teknik Informatika',   'rio@gmail.com');

-- ---------------------------------------------------------------------
-- 3. members
-- ---------------------------------------------------------------------
INSERT INTO members (id, member_code, full_name, email, phone, address, join_date, valid_until, status, user_id) VALUES
(1,  '251402001', 'Andi Pratama',        'andi.pratama@smartlib.ac.id',  '081200000001', 'Jl. Dr. Mansyur No. 10, Medan',      DATE_SUB(CURDATE(), INTERVAL 180 DAY), DATE_ADD(CURDATE(), INTERVAL 185 DAY), 'ACTIVE',   4),
(2,  '251402002', 'Budi Santoso',        'budi.santoso@smartlib.ac.id',  '081200000002', 'Jl. Setia Budi No. 22, Medan',       DATE_SUB(CURDATE(), INTERVAL 150 DAY), DATE_ADD(CURDATE(), INTERVAL 215 DAY), 'ACTIVE',   5),
(3,  '251402003', 'Citra Dewi Lestari',  'citra.dewi@smartlib.ac.id',    '081200000003', 'Jl. Jamin Ginting No. 45, Medan',    DATE_SUB(CURDATE(), INTERVAL 120 DAY), DATE_ADD(CURDATE(), INTERVAL 245 DAY), 'ACTIVE',   6),
(4,  '251402004', 'Dimas Saputra',       'dimas.saputra@smartlib.ac.id', '081200000004', 'Jl. Iskandar Muda No. 8, Medan',     DATE_SUB(CURDATE(), INTERVAL 100 DAY), DATE_ADD(CURDATE(), INTERVAL 265 DAY), 'ACTIVE',   7),
(5,  '251402005', 'Eka Putri Ramadhani', 'eka.putri@smartlib.ac.id',     '081200000005', 'Jl. Gatot Subroto No. 19, Medan',    DATE_SUB(CURDATE(), INTERVAL 90 DAY),  DATE_ADD(CURDATE(), INTERVAL 275 DAY), 'ACTIVE',   8),
(6,  '251402006', 'Fajar Nugroho',       'fajar.nugroho@smartlib.ac.id', '081200000006', 'Jl. Sisingamangaraja No. 31, Medan', DATE_SUB(CURDATE(), INTERVAL 60 DAY),  DATE_ADD(CURDATE(), INTERVAL 305 DAY), 'ACTIVE',   9),
(7,  '251402007', 'Gita Permatasari',    'gita.permata@smartlib.ac.id',  '081200000007', 'Jl. Ring Road No. 14, Medan',        DATE_SUB(CURDATE(), INTERVAL 200 DAY), DATE_ADD(CURDATE(), INTERVAL 165 DAY), 'INACTIVE', 10),
(8,  'AGT-0008',  'Hadi Wijaya',         'hadi.wijaya@contoh.local',     '081200000008', 'Jl. Karya Wisata No. 7, Medan',      DATE_SUB(CURDATE(), INTERVAL 45 DAY),  DATE_ADD(CURDATE(), INTERVAL 320 DAY), 'ACTIVE',   NULL),
(9,  'AGT-0009',  'Indah Kusuma',        'indah.kusuma@contoh.local',    '081200000009', 'Jl. Padang Bulan No. 52, Medan',     DATE_SUB(CURDATE(), INTERVAL 30 DAY),  DATE_ADD(CURDATE(), INTERVAL 335 DAY), 'ACTIVE',   NULL),
(10, '251402057', 'Jonathan Ginting',    'jonathan@gmail.com',           '081200000057', 'Medan',                              DATE_SUB(CURDATE(), INTERVAL 20 DAY),  DATE_ADD(CURDATE(), INTERVAL 345 DAY), 'ACTIVE',   11),
(11, '2514',      'Rio',                 'rio@gmail.com',                '081200002514', 'Medan',                              DATE_SUB(CURDATE(), INTERVAL 15 DAY),  DATE_ADD(CURDATE(), INTERVAL 350 DAY), 'ACTIVE',   13);

-- ---------------------------------------------------------------------
-- 4. categories
-- ---------------------------------------------------------------------
INSERT INTO categories (id, name, description) VALUES
(1,  'Fiksi',               'Novel, cerpen, dan karya sastra fiksi'),
(2,  'Teknologi Informasi', 'Pemrograman, algoritma, dan rekayasa perangkat lunak'),
(3,  'Sejarah',             'Sejarah dunia, nusantara, dan biografi tokoh'),
(4,  'Sains',               'Fisika, kimia, biologi, dan ilmu pengetahuan alam'),
(5,  'Ekonomi & Bisnis',    'Manajemen, akuntansi, keuangan, dan kewirausahaan'),
(6,  'Psikologi',           'Psikologi perkembangan, sosial, dan perilaku manusia'),
(7,  'Pendidikan',          'Metodologi pengajaran, kurikulum, dan pedagogi'),
(8,  'Hukum',               'Ilmu hukum, perundang-undangan, dan tata negara'),
(9,  'Kesehatan',           'Kedokteran dasar, gizi, dan kesehatan masyarakat'),
(10, 'Seni & Desain',       'Desain grafis, arsitektur, dan fotografi');

-- ---------------------------------------------------------------------
-- 5. authors
-- ---------------------------------------------------------------------
INSERT INTO authors (id, name, biography) VALUES
(1,  'Andrea Hirata',         'Novelis Indonesia penulis tetralogi Laskar Pelangi.'),
(2,  'Pramoedya Ananta Toer', 'Sastrawan besar Indonesia penulis Tetralogi Buru.'),
(3,  'Robert C. Martin',      'Pakar rekayasa perangkat lunak dan prinsip Clean Code.'),
(4,  'Thomas H. Cormen',      'Profesor ilmu komputer dan penulis utama CLRS.'),
(5,  'Martin Fowler',         'Arsitek perangkat lunak dan penulis buku Refactoring.'),
(6,  'Yuval Noah Harari',     'Sejarawan dan penulis buku sejarah umat manusia Sapiens.'),
(7,  'Joshua Bloch',          'Perancang Java Collections Framework dan penulis Effective Java.'),
(8,  'Tere Liye',             'Penulis produktif novel fiksi populer Indonesia.'),
(9,  'Eric Evans',            'Pencetus konsep Domain-Driven Design.'),
(10, 'Carl Sagan',            'Astrofisikawan dan komunikator sains populer.');

-- ---------------------------------------------------------------------
-- 6. library_items (13 koleksi: 11 BUKU, 1 EBOOK, 1 JURNAL)
-- ---------------------------------------------------------------------
INSERT INTO library_items
    (id, item_type, title, isbn, publisher, publication_year, category_id, description, edition, file_format, download_url, volume, issue)
VALUES
(1,  'BUKU',   'Laskar Pelangi',                        '978-602-0001-01-1', 'Bentang Pustaka',     2005, 1, 'Kisah inspiratif sepuluh anak Belitung mengejar mimpi.',              'Edisi ke-1', NULL,  NULL,                                          NULL, NULL),
(2,  'BUKU',   'Bumi Manusia',                          '978-602-0001-02-8', 'Lentera Dipantara',   1980, 1, 'Roman sejarah pertama dari Tetralogi Buru.',                          'Edisi ke-2', NULL,  NULL,                                          NULL, NULL),
(3,  'BUKU',   'Clean Code',                            '978-013-2350-88-4', 'Prentice Hall',       2008, 2, 'Panduan praktis menulis kode yang bersih dan mudah dirawat.',         'Edisi ke-1', NULL,  NULL,                                          NULL, NULL),
(4,  'BUKU',   'Introduction to Algorithms',            '978-026-2033-84-8', 'MIT Press',           2009, 2, 'Referensi komprehensif algoritma dan struktur data.',                 'Edisi ke-3', NULL,  NULL,                                          NULL, NULL),
(5,  'BUKU',   'Refactoring',                           '978-013-4757-59-9', 'Addison-Wesley',      2018, 2, 'Teknik memperbaiki desain kode yang sudah ada secara sistematis.',    'Edisi ke-2', NULL,  NULL,                                          NULL, NULL),
(6,  'BUKU',   'Sapiens: Riwayat Singkat Umat Manusia', '978-602-4244-16-3', 'KPG',                 2017, 3, 'Sejarah evolusi manusia dari zaman purba hingga era modern.',         'Edisi ke-1', NULL,  NULL,                                          NULL, NULL),
(7,  'BUKU',   'Effective Java',                        '978-013-4685-99-1', 'Addison-Wesley',      2018, 2, 'Praktik terbaik pemrograman bahasa Java modern.',                     'Edisi ke-3', NULL,  NULL,                                          NULL, NULL),
(8,  'BUKU',   'Bumi',                                  '978-602-0301-12-9', 'Gramedia Pustaka',    2014, 1, 'Petualangan fantasi tiga sahabat di dunia paralel.',                  'Edisi ke-1', NULL,  NULL,                                          NULL, NULL),
(9,  'EBOOK',  'Domain-Driven Design (Digital)',        '978-032-1125-21-7', 'Addison-Wesley',      2003, 2, 'Pendekatan pemodelan perangkat lunak kompleks berbasis domain.',      NULL,         'PDF', 'https://smartlib.local/ebooks/ddd-evans.pdf', NULL, NULL),
(10, 'JURNAL', 'Jurnal Sains & Komputasi',              '2540-9001',         'Universitas SmartLib',2025, 4, 'Kumpulan artikel ilmiah di bidang sains dan teknologi komputasi.',    NULL,         NULL,  NULL,                                          '12', '1'),
(11, 'BUKU',   'Design Patterns',                       '978-020-1633-61-0', 'Addison-Wesley',      1994, 2, 'Pola desain berorientasi objek klasik (stok berstatus Rusak).',       'Edisi ke-1', NULL,  NULL,                                          NULL, NULL),
(12, 'BUKU',   'Algoritma & Pemrograman Dasar',         '978-602-9999-02-1', 'Informatika',         2022, 2, 'Buku dasar pemrograman untuk mahasiswa (stok berstatus Hilang).',     'Edisi ke-1', NULL,  NULL,                                          NULL, NULL),
(13, 'BUKU',   'Java Fundamental',                      '978-602-9999-04-5', 'Elex Media',          2023, 2, ' Dasar-dasar pemrograman Java modern dan OOP.',                       'Edisi ke-1', NULL,  NULL,                                          NULL, NULL);

-- ---------------------------------------------------------------------
-- 7. item_authors
-- ---------------------------------------------------------------------
INSERT INTO item_authors (item_id, author_id) VALUES
(1, 1), (2, 2), (3, 3), (4, 4), (5, 5), (6, 6), (7, 7), (8, 8), (9, 9), (10, 10), (11, 5), (12, 4), (13, 7);

-- ---------------------------------------------------------------------
-- 8. item_copies (18 eksemplar mencakup semua 5 status: AVAILABLE, BORROWED, RESERVED, DAMAGED, LOST)
-- ---------------------------------------------------------------------
INSERT INTO item_copies (id, item_id, barcode, status, shelf_location) VALUES
-- Laskar Pelangi: 2 AVAILABLE + 1 BORROWED (oleh Jonathan Ginting)
(1,  1,  'BC-0001', 'AVAILABLE', 'Rak A1'),
(2,  1,  'BC-0002', 'AVAILABLE', 'Rak A1'),
(3,  1,  'BC-0003', 'BORROWED',  'Rak A1'),
-- Bumi Manusia: 1 BORROWED (oleh Dimas) + 1 AVAILABLE + 1 DAMAGED
(4,  2,  'BC-0004', 'BORROWED',  'Rak A2'),
(5,  2,  'BC-0005', 'AVAILABLE', 'Rak A2'),
-- Clean Code: 2 BORROWED semua (habis dipinjam -> punya antrean WAITING Rio & Eka)
(6,  3,  'BC-0006', 'BORROWED',  'Rak B1'),
(7,  3,  'BC-0007', 'BORROWED',  'Rak B1'),
-- Introduction to Algorithms: AVAILABLE
(8,  4,  'BC-0008', 'AVAILABLE', 'Rak B2'),
-- Refactoring: RESERVED (ditawarkan OFFERED ke Fajar Nugroho -> siap klik Terima Penawaran!)
(9,  5,  'BC-0009', 'RESERVED',  'Rak B3'),
-- Sapiens: 1 BORROWED TERLAMBAT 4 HARI (Andi Pratama) + 1 AVAILABLE
(10, 6,  'BC-0010', 'BORROWED',  'Rak C1'),
(11, 6,  'BC-0011', 'AVAILABLE', 'Rak C1'),
-- Effective Java: 1 BORROWED TERLAMBAT 3 HARI (Rio)
(12, 7,  'BC-0012', 'BORROWED',  'Rak B4'),
-- Bumi: 1 BORROWED tepat waktu (Fajar Nugroho), BELUM ada antrean -> siap demo Ajukan Antrean baru!
(13, 8,  'BC-0013', 'BORROWED',  'Rak A3'),
-- Design Patterns: 1 DAMAGED saja -> siap demo penolakan antrean buku rusak
(14, 11, 'BC-0014', 'DAMAGED',   'Rak B5'),
-- Algoritma & Pemrograman Dasar: 1 LOST saja -> siap demo penolakan antrean buku hilang
(15, 12, 'BC-0015', 'LOST',      'Rak B5'),
-- Java Fundamental: 1 BORROWED (Dimas ke-3) + 1 AVAILABLE
(16, 13, 'BC-0016', 'BORROWED',  'Rak B6'),
(17, 13, 'BC-0017', 'AVAILABLE', 'Rak B6');

-- ---------------------------------------------------------------------
-- 9. loans (8 ACTIVE + 8 COMPLETED lintas 3 bulan terakhir untuk grafik Laporan)
-- ---------------------------------------------------------------------
INSERT INTO loans (id, member_id, user_id, processed_by, borrow_date, due_date, return_date, copy_id, status) VALUES
-- Pinjaman AKTIF TERLAMBAT (menguji Denda Berjalan Live + Blokir Pinjam/Antre):
(1,  1,  4,    2, DATE_SUB(CURDATE(), INTERVAL 11 DAY), DATE_SUB(CURDATE(), INTERVAL 4 DAY),  NULL, 10, 'ACTIVE'), -- Andi Pratama: Sapiens (terlambat 4 hari -> Rp8.000 berjalan)
(2,  11, 13,   2, DATE_SUB(CURDATE(), INTERVAL 10 DAY), DATE_SUB(CURDATE(), INTERVAL 3 DAY),  NULL, 12, 'ACTIVE'), -- Rio: Effective Java (terlambat 3 hari -> Rp6.000 berjalan)
-- Pinjaman AKTIF TEPAT WAKTU Dimas Saputra (3 buku penuh -> menguji batas maksimal 3 buku!):
(3,  4,  7,    2, DATE_SUB(CURDATE(), INTERVAL 2 DAY),  DATE_ADD(CURDATE(), INTERVAL 5 DAY),  NULL, 4,  'ACTIVE'), -- Dimas #1: Bumi Manusia
(4,  4,  7,    2, DATE_SUB(CURDATE(), INTERVAL 3 DAY),  DATE_ADD(CURDATE(), INTERVAL 4 DAY),  NULL, 6,  'ACTIVE'), -- Dimas #2: Clean Code
(5,  4,  7,    3, DATE_SUB(CURDATE(), INTERVAL 1 DAY),  DATE_ADD(CURDATE(), INTERVAL 6 DAY),  NULL, 16, 'ACTIVE'), -- Dimas #3: Java Fundamental
-- Pinjaman AKTIF TEPAT WAKTU Fajar Nugroho (2 buku -> masih bisa Terima Penawaran Refactoring!):
(6,  6,  9,    2, DATE_SUB(CURDATE(), INTERVAL 2 DAY),  DATE_ADD(CURDATE(), INTERVAL 5 DAY),  NULL, 7,  'ACTIVE'), -- Fajar #1: Clean Code
(7,  6,  9,    3, DATE_SUB(CURDATE(), INTERVAL 1 DAY),  DATE_ADD(CURDATE(), INTERVAL 6 DAY),  NULL, 13, 'ACTIVE'), -- Fajar #2: Bumi
-- Pinjaman AKTIF TEPAT WAKTU Jonathan Ginting (1 buku -> menguji tolak pinjam judul sama Laskar Pelangi):
(8,  10, 11,   2, DATE_SUB(CURDATE(), INTERVAL 2 DAY),  DATE_ADD(CURDATE(), INTERVAL 5 DAY),  NULL, 3,  'ACTIVE'), -- Jonathan: Laskar Pelangi
-- Riwayat COMPLETED (untuk denda UNPAID/PAID/WAIVED & laporan bulanan/populer):
(9,  2,  5,    2, DATE_SUB(CURDATE(), INTERVAL 18 DAY), DATE_SUB(CURDATE(), INTERVAL 11 DAY), DATE_SUB(CURDATE(), INTERVAL 8 DAY),  6,  'COMPLETED'), -- Budi Santoso (terlambat 3 hari -> UNPAID Rp6.000)
(10, 3,  6,    3, DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 13 DAY), DATE_SUB(CURDATE(), INTERVAL 8 DAY),  9,  'COMPLETED'), -- Citra Dewi (terlambat 5 hari -> UNPAID Rp10.000)
(11, 1,  4,    2, DATE_SUB(CURDATE(), INTERVAL 35 DAY), DATE_SUB(CURDATE(), INTERVAL 28 DAY), DATE_SUB(CURDATE(), INTERVAL 26 DAY), 5,  'COMPLETED'), -- Andi (PAID Rp4.000)
(12, 5,  8,    3, DATE_SUB(CURDATE(), INTERVAL 42 DAY), DATE_SUB(CURDATE(), INTERVAL 35 DAY), DATE_SUB(CURDATE(), INTERVAL 31 DAY), 11, 'COMPLETED'), -- Eka Putri (PAID Rp8.000)
(13, 6,  9,    2, DATE_SUB(CURDATE(), INTERVAL 25 DAY), DATE_SUB(CURDATE(), INTERVAL 18 DAY), DATE_SUB(CURDATE(), INTERVAL 16 DAY), 1,  'COMPLETED'), -- Fajar (WAIVED Rp4.000)
(14, 8,  NULL, 2, DATE_SUB(CURDATE(), INTERVAL 65 DAY), DATE_SUB(CURDATE(), INTERVAL 58 DAY), DATE_SUB(CURDATE(), INTERVAL 59 DAY), 8,  'COMPLETED'), -- Hadi Wijaya (punya riwayat -> kalau dihapus jadi INACTIVE)
(15, 10, 11,   2, DATE_SUB(CURDATE(), INTERVAL 50 DAY), DATE_SUB(CURDATE(), INTERVAL 43 DAY), DATE_SUB(CURDATE(), INTERVAL 44 DAY), 8,  'COMPLETED'), -- Jonathan (tepat waktu)
(16, 5,  8,    3, DATE_SUB(CURDATE(), INTERVAL 15 DAY), DATE_SUB(CURDATE(), INTERVAL 8 DAY),  DATE_SUB(CURDATE(), INTERVAL 9 DAY),  1,  'COMPLETED'); -- Eka Putri (tepat waktu, saat ini 0 aktif & 0 denda!)

-- ---------------------------------------------------------------------
-- 10. loan_items
-- ---------------------------------------------------------------------
INSERT INTO loan_items (id, loan_id, copy_id, due_date, returned_at, status) VALUES
(1,  1,  10, DATE_SUB(CURDATE(), INTERVAL 4 DAY),  NULL,                                 'BORROWED'),
(2,  2,  12, DATE_SUB(CURDATE(), INTERVAL 3 DAY),  NULL,                                 'BORROWED'),
(3,  3,  4,  DATE_ADD(CURDATE(), INTERVAL 5 DAY),  NULL,                                 'BORROWED'),
(4,  4,  6,  DATE_ADD(CURDATE(), INTERVAL 4 DAY),  NULL,                                 'BORROWED'),
(5,  5,  16, DATE_ADD(CURDATE(), INTERVAL 6 DAY),  NULL,                                 'BORROWED'),
(6,  6,  7,  DATE_ADD(CURDATE(), INTERVAL 5 DAY),  NULL,                                 'BORROWED'),
(7,  7,  13, DATE_ADD(CURDATE(), INTERVAL 6 DAY),  NULL,                                 'BORROWED'),
(8,  8,  3,  DATE_ADD(CURDATE(), INTERVAL 5 DAY),  NULL,                                 'BORROWED'),
(9,  9,  6,  DATE_SUB(CURDATE(), INTERVAL 11 DAY), DATE_SUB(CURDATE(), INTERVAL 8 DAY),  'RETURNED'),
(10, 10, 9,  DATE_SUB(CURDATE(), INTERVAL 13 DAY), DATE_SUB(CURDATE(), INTERVAL 8 DAY),  'RETURNED'),
(11, 11, 5,  DATE_SUB(CURDATE(), INTERVAL 28 DAY), DATE_SUB(CURDATE(), INTERVAL 26 DAY), 'RETURNED'),
(12, 12, 11, DATE_SUB(CURDATE(), INTERVAL 35 DAY), DATE_SUB(CURDATE(), INTERVAL 31 DAY), 'RETURNED'),
(13, 13, 1,  DATE_SUB(CURDATE(), INTERVAL 18 DAY), DATE_SUB(CURDATE(), INTERVAL 16 DAY), 'RETURNED'),
(14, 14, 8,  DATE_SUB(CURDATE(), INTERVAL 58 DAY), DATE_SUB(CURDATE(), INTERVAL 59 DAY), 'RETURNED'),
(15, 15, 8,  DATE_SUB(CURDATE(), INTERVAL 43 DAY), DATE_SUB(CURDATE(), INTERVAL 44 DAY), 'RETURNED'),
(16, 16, 1,  DATE_SUB(CURDATE(), INTERVAL 8 DAY),  DATE_SUB(CURDATE(), INTERVAL 9 DAY),  'RETURNED');

-- ---------------------------------------------------------------------
-- 11. fines (2 UNPAID resmi, 2 PAID, 1 WAIVED; ditambah 2 denda BERJALAN otomatis dari loan_items 1 & 2)
-- ---------------------------------------------------------------------
INSERT INTO fines (id, loan_item_id, overdue_days, rate_per_day, amount, status, assessed_at, paid_at) VALUES
(1, 9,  3, 2000.00,  6000.00, 'UNPAID', DATE_SUB(NOW(), INTERVAL 8 DAY),  NULL),                            -- Budi Santoso: siap demo Tandai Lunas (PAID) & blokir pinjam
(2, 10, 5, 2000.00, 10000.00, 'UNPAID', DATE_SUB(NOW(), INTERVAL 8 DAY),  NULL),                            -- Citra Dewi: siap demo Bebaskan Denda (WAIVED)
(3, 11, 2, 2000.00,  4000.00, 'PAID',   DATE_SUB(NOW(), INTERVAL 26 DAY), DATE_SUB(NOW(), INTERVAL 25 DAY)),
(4, 12, 4, 2000.00,  8000.00, 'PAID',   DATE_SUB(NOW(), INTERVAL 31 DAY), DATE_SUB(NOW(), INTERVAL 30 DAY)),
(5, 13, 2, 2000.00,  4000.00, 'WAIVED', DATE_SUB(NOW(), INTERVAL 16 DAY), DATE_SUB(NOW(), INTERVAL 16 DAY));

-- ---------------------------------------------------------------------
-- 12. reservations (1 OFFERED aktif untuk Fajar, 2 WAITING berurutan pada Clean Code, + riwayat)
-- ---------------------------------------------------------------------
INSERT INTO reservations (id, member_id, item_id, offered_copy_id, requested_at, status, offered_at, expires_at) VALUES
-- Fajar Nugroho (anggota6): OFFERED pada Refactoring (BC-0009) -> siap demo Terima Penawaran & Pinjam + Banner Siap Diambil!
(1, 6,  5, 9,    DATE_SUB(NOW(), INTERVAL 1 DAY),   'OFFERED',   NOW(),                            DATE_ADD(NOW(), INTERVAL 24 HOUR)),
-- Clean Code (semua BORROWED): Urutan #1 Eka Putri (anggota5, bersih!), Urutan #2 Jonathan Ginting (251402057, bersih!)
-- Begitu Clean Code dikembalikan atau ditambah stok baru, otomatis ditawarkan ke Eka Putri!
(2, 5,  3, NULL, DATE_SUB(NOW(), INTERVAL 5 HOUR),  'WAITING',   NULL,                             NULL),
(3, 10, 3, NULL, DATE_SUB(NOW(), INTERVAL 2 HOUR),  'WAITING',   NULL,                             NULL),
-- Riwayat antrean masa lalu
(4, 1,  2, NULL, DATE_SUB(NOW(), INTERVAL 36 DAY),  'FULFILLED', DATE_SUB(NOW(), INTERVAL 35 DAY), DATE_SUB(NOW(), INTERVAL 34 DAY)),
(5, 4,  4, NULL, DATE_SUB(NOW(), INTERVAL 25 DAY),  'CANCELLED', NULL,                             NULL),
(6, 3,  3, NULL, DATE_SUB(NOW(), INTERVAL 15 DAY),  'EXPIRED',   DATE_SUB(NOW(), INTERVAL 14 DAY), DATE_SUB(NOW(), INTERVAL 13 DAY));
