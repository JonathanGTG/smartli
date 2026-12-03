-- =====================================================================
-- SmartLib — Seeder Terbaru (Isi Ulang Database dengan 10 Data)
-- Database : smartlib
--
-- Password akun bawaan (PBKDF2):
--   admin                : Admin#123
--   petugas1, petugas2   : Petugas#123
--   anggota1 .. anggota7 : Anggota#123
--   (anggota7 berstatus INACTIVE di tabel users & members untuk uji blokir login)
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
-- 1. roles (3 role utama)
-- ---------------------------------------------------------------------
INSERT INTO roles (id, name) VALUES
(1, 'ADMIN'),
(2, 'PETUGAS'),
(3, 'ANGGOTA');

-- ---------------------------------------------------------------------
-- 2. users (10 akun: 1 Admin, 2 Petugas, 7 Anggota)
-- ---------------------------------------------------------------------
INSERT INTO users (id, username, password_hash, full_name, role_id, status, nim, study_program, email) VALUES
(1,  'admin',    'pbkdf2$120000$MQOxu4SQd1Vnu3cRM1x77A==$YPlW+7f0btNdSV9P5d4EPQnZJCT38QTP4SfAQqIX6E4=', 'Administrator SmartLib', 1, 'ACTIVE',   NULL,        NULL,                  'admin@smartlib.ac.id'),
(2,  'petugas1', 'pbkdf2$120000$jtzUX6uBaWSfClV4IEnCYg==$O5gogG/x6McUo15Y2COq5GyxPyz0vVj6erWnM2YMaY0=', 'Rina Kartika',           2, 'ACTIVE',   NULL,        NULL,                  'petugas1@smartlib.ac.id'),
(3,  'petugas2', 'pbkdf2$120000$jtzUX6uBaWSfClV4IEnCYg==$O5gogG/x6McUo15Y2COq5GyxPyz0vVj6erWnM2YMaY0=', 'Hendrik Situmorang',     2, 'ACTIVE',   NULL,        NULL,                  'petugas2@smartlib.ac.id'),
(4,  'anggota1', 'pbkdf2$120000$w/xL04VPxT1xIMAjKw8RFA==$jUxt8XIuf6yLH0hL8XKKZr13DQicoDx/dpxBXlwTARY=', 'Andi Pratama',           3, 'ACTIVE',   '251402001', 'Teknologi Informasi', 'andi.pratama@smartlib.ac.id'),
(5,  'anggota2', 'pbkdf2$120000$w/xL04VPxT1xIMAjKw8RFA==$jUxt8XIuf6yLH0hL8XKKZr13DQicoDx/dpxBXlwTARY=', 'Budi Santoso',           3, 'ACTIVE',   '251402002', 'Ilmu Komputer',       'budi.santoso@smartlib.ac.id'),
(6,  'anggota3', 'pbkdf2$120000$w/xL04VPxT1xIMAjKw8RFA==$jUxt8XIuf6yLH0hL8XKKZr13DQicoDx/dpxBXlwTARY=', 'Citra Dewi Lestari',     3, 'ACTIVE',   '251402003', 'Sistem Informasi',    'citra.dewi@smartlib.ac.id'),
(7,  'anggota4', 'pbkdf2$120000$w/xL04VPxT1xIMAjKw8RFA==$jUxt8XIuf6yLH0hL8XKKZr13DQicoDx/dpxBXlwTARY=', 'Dimas Saputra',          3, 'ACTIVE',   '251402004', 'Teknologi Informasi', 'dimas.saputra@smartlib.ac.id'),
(8,  'anggota5', 'pbkdf2$120000$w/xL04VPxT1xIMAjKw8RFA==$jUxt8XIuf6yLH0hL8XKKZr13DQicoDx/dpxBXlwTARY=', 'Eka Putri Ramadhani',    3, 'ACTIVE',   '251402005', 'Ilmu Komputer',       'eka.putri@smartlib.ac.id'),
(9,  'anggota6', 'pbkdf2$120000$w/xL04VPxT1xIMAjKw8RFA==$jUxt8XIuf6yLH0hL8XKKZr13DQicoDx/dpxBXlwTARY=', 'Fajar Nugroho',          3, 'ACTIVE',   '251402006', 'Teknik Elektro',      'fajar.nugroho@smartlib.ac.id'),
(10, 'anggota7', 'pbkdf2$120000$w/xL04VPxT1xIMAjKw8RFA==$jUxt8XIuf6yLH0hL8XKKZr13DQicoDx/dpxBXlwTARY=', 'Gita Permatasari',       3, 'INACTIVE', '251402007', 'Manajemen',           'gita.permata@smartlib.ac.id');

-- ---------------------------------------------------------------------
-- 3. members (10 anggota perpustakaan)
--    AGT-0001..AGT-0007 tertaut ke users (status sinkron)
--    AGT-0008..AGT-0010 anggota offline tanpa akun login (AGT-0010 nonaktif/kedaluwarsa)
-- ---------------------------------------------------------------------
INSERT INTO members (id, member_code, full_name, email, phone, address, join_date, valid_until, status, user_id) VALUES
(1,  '251402001', 'Andi Pratama',        'andi.pratama@smartlib.ac.id',  '081200000001', 'Jl. Dr. Mansyur No. 10, Medan',     DATE_SUB(CURDATE(), INTERVAL 180 DAY), DATE_ADD(CURDATE(), INTERVAL 185 DAY), 'ACTIVE',   4),
(2,  '251402002', 'Budi Santoso',        'budi.santoso@smartlib.ac.id',  '081200000002', 'Jl. Setia Budi No. 22, Medan',      DATE_SUB(CURDATE(), INTERVAL 150 DAY), DATE_ADD(CURDATE(), INTERVAL 215 DAY), 'ACTIVE',   5),
(3,  '251402003', 'Citra Dewi Lestari',  'citra.dewi@smartlib.ac.id',    '081200000003', 'Jl. Jamin Ginting No. 45, Medan',   DATE_SUB(CURDATE(), INTERVAL 120 DAY), DATE_ADD(CURDATE(), INTERVAL 245 DAY), 'ACTIVE',   6),
(4,  '251402004', 'Dimas Saputra',       'dimas.saputra@smartlib.ac.id', '081200000004', 'Jl. Iskandar Muda No. 8, Medan',    DATE_SUB(CURDATE(), INTERVAL 100 DAY), DATE_ADD(CURDATE(), INTERVAL 265 DAY), 'ACTIVE',   7),
(5,  '251402005', 'Eka Putri Ramadhani', 'eka.putri@smartlib.ac.id',     '081200000005', 'Jl. Gatot Subroto No. 19, Medan',   DATE_SUB(CURDATE(), INTERVAL 90 DAY),  DATE_ADD(CURDATE(), INTERVAL 275 DAY), 'ACTIVE',   8),
(6,  '251402006', 'Fajar Nugroho',       'fajar.nugroho@smartlib.ac.id', '081200000006', 'Jl. Sisingamangaraja No. 31, Medan',DATE_SUB(CURDATE(), INTERVAL 60 DAY),  DATE_ADD(CURDATE(), INTERVAL 305 DAY), 'ACTIVE',   9),
(7,  '251402007', 'Gita Permatasari',    'gita.permata@smartlib.ac.id',  '081200000007', 'Jl. Ring Road No. 14, Medan',       DATE_SUB(CURDATE(), INTERVAL 200 DAY), DATE_ADD(CURDATE(), INTERVAL 165 DAY), 'INACTIVE', 10),
(8,  'AGT-0008',  'Hadi Wijaya',         'hadi.wijaya@contoh.local',     '081200000008', 'Jl. Karya Wisata No. 7, Medan',     DATE_SUB(CURDATE(), INTERVAL 45 DAY),  DATE_ADD(CURDATE(), INTERVAL 320 DAY), 'ACTIVE',   NULL),
(9,  'AGT-0009',  'Indah Kusuma',        'indah.kusuma@contoh.local',    '081200000009', 'Jl. Padang Bulan No. 52, Medan',    DATE_SUB(CURDATE(), INTERVAL 30 DAY),  DATE_ADD(CURDATE(), INTERVAL 335 DAY), 'ACTIVE',   NULL),
(10, 'AGT-0010',  'Joko Susilo',         'joko.susilo@contoh.local',     '081200000010', 'Jl. Medan Johor No. 88, Medan',     DATE_SUB(CURDATE(), INTERVAL 400 DAY), DATE_SUB(CURDATE(), INTERVAL 35 DAY),  'INACTIVE', NULL);

-- ---------------------------------------------------------------------
-- 4. categories (10 kategori)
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
-- 5. authors (10 penulis)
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
-- 6. library_items (10 koleksi: 8 BUKU, 1 EBOOK, 1 JURNAL)
-- ---------------------------------------------------------------------
INSERT INTO library_items
    (id, item_type, title, isbn, publisher, publication_year, category_id, description, edition, file_format, download_url, volume, issue)
VALUES
(1,  'BUKU',   'Laskar Pelangi',                 '978-602-0001-01-1', 'Bentang Pustaka',    2005, 1, 'Kisah inspiratif sepuluh anak Belitung mengejar mimpi.',                 'Edisi ke-1', NULL,  NULL,                                             NULL, NULL),
(2,  'BUKU',   'Bumi Manusia',                   '978-602-0001-02-8', 'Lentera Dipantara',  1980, 1, 'Roman sejarah pertama dari Tetralogi Buru.',                             'Edisi ke-2', NULL,  NULL,                                             NULL, NULL),
(3,  'BUKU',   'Clean Code',                     '978-013-2350-88-4', 'Prentice Hall',      2008, 2, 'Panduan praktis menulis kode yang bersih dan mudah dirawat.',            'Edisi ke-1', NULL,  NULL,                                             NULL, NULL),
(4,  'BUKU',   'Introduction to Algorithms',     '978-026-2033-84-8', 'MIT Press',          2009, 2, 'Referensi komprehensif algoritma dan struktur data.',                    'Edisi ke-3', NULL,  NULL,                                             NULL, NULL),
(5,  'BUKU',   'Refactoring',                    '978-013-4757-59-9', 'Addison-Wesley',     2018, 2, 'Teknik memperbaiki desain kode yang sudah ada secara sistematis.',       'Edisi ke-2', NULL,  NULL,                                             NULL, NULL),
(6,  'BUKU',   'Sapiens: Riwayat Singkat Umat Manusia', '978-602-4244-16-3', 'KPG',       2017, 3, 'Sejarah evolusi manusia dari zaman purba hingga era modern.',            'Edisi ke-1', NULL,  NULL,                                             NULL, NULL),
(7,  'BUKU',   'Effective Java',                 '978-013-4685-99-1', 'Addison-Wesley',     2018, 2, 'Praktik terbaik pemrograman bahasa Java modern.',                        'Edisi ke-3', NULL,  NULL,                                             NULL, NULL),
(8,  'BUKU',   'Bumi',                           '978-602-0301-12-9', 'Gramedia Pustaka',   2014, 1, 'Petualangan fantasi tiga sahabat di dunia paralel.',                     'Edisi ke-1', NULL,  NULL,                                             NULL, NULL),
(9,  'EBOOK',  'Domain-Driven Design (Digital)', '978-032-1125-21-7', 'Addison-Wesley',     2003, 2, 'Pendekatan pemodelan perangkat lunak kompleks berbasis domain.',         NULL,         'PDF', 'https://smartlib.local/ebooks/ddd-evans.pdf',    NULL, NULL),
(10, 'JURNAL', 'Jurnal Sains & Komputasi',       '2540-9001',         'Universitas SmartLib',2025, 4, 'Kumpulan artikel ilmiah di bidang sains dan teknologi komputasi.',       NULL,         NULL,  NULL,                                             '12', '1');

-- ---------------------------------------------------------------------
-- 7. item_authors (10 relasi koleksi - penulis)
-- ---------------------------------------------------------------------
INSERT INTO item_authors (item_id, author_id) VALUES
(1,  1),
(2,  2),
(3,  3),
(4,  4),
(5,  5),
(6,  6),
(7,  7),
(8,  8),
(9,  9),
(10, 10);

-- ---------------------------------------------------------------------
-- 8. item_copies (10 eksemplar fisik untuk 8 judul buku)
--    Catatan:
--      - Clean Code (item 3) & Refactoring (item 5) seluruh eksemplarnya BORROWED -> siap uji antrean
--      - Effective Java (item 7) berstatus RESERVED -> ditawarkan ke antrean OFFERED
-- ---------------------------------------------------------------------
INSERT INTO item_copies (id, item_id, barcode, status, shelf_location) VALUES
(1,  1, 'BC-0001', 'AVAILABLE', 'Rak A1'),
(2,  1, 'BC-0002', 'BORROWED',  'Rak A1'),
(3,  2, 'BC-0003', 'AVAILABLE', 'Rak A2'),
(4,  2, 'BC-0004', 'DAMAGED',   'Rak A2'),
(5,  3, 'BC-0005', 'BORROWED',  'Rak B1'),
(6,  4, 'BC-0006', 'AVAILABLE', 'Rak B2'),
(7,  5, 'BC-0007', 'BORROWED',  'Rak B3'),
(8,  6, 'BC-0008', 'AVAILABLE', 'Rak C1'),
(9,  7, 'BC-0009', 'RESERVED',  'Rak B4'),
(10, 8, 'BC-0010', 'AVAILABLE', 'Rak A3');

-- ---------------------------------------------------------------------
-- 9. loans (10 transaksi: 3 ACTIVE, 7 COMPLETED)
-- ---------------------------------------------------------------------
INSERT INTO loans (id, member_id, user_id, processed_by, borrow_date, due_date, return_date, copy_id, status) VALUES
(1,  1, 4,    2, DATE_SUB(CURDATE(), INTERVAL 2 DAY),  DATE_ADD(CURDATE(), INTERVAL 5 DAY),  NULL,                                  2,  'ACTIVE'),
(2,  2, 5,    2, DATE_SUB(CURDATE(), INTERVAL 10 DAY), DATE_SUB(CURDATE(), INTERVAL 3 DAY),  NULL,                                  5,  'ACTIVE'),
(3,  3, 6,    3, DATE_SUB(CURDATE(), INTERVAL 12 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY),  NULL,                                  7,  'ACTIVE'),
(4,  1, 4,    2, DATE_SUB(CURDATE(), INTERVAL 25 DAY), DATE_SUB(CURDATE(), INTERVAL 18 DAY), DATE_SUB(CURDATE(), INTERVAL 16 DAY),  3,  'COMPLETED'),
(5,  4, 7,    2, DATE_SUB(CURDATE(), INTERVAL 22 DAY), DATE_SUB(CURDATE(), INTERVAL 15 DAY), DATE_SUB(CURDATE(), INTERVAL 14 DAY),  6,  'COMPLETED'),
(6,  5, 8,    3, DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_SUB(CURDATE(), INTERVAL 23 DAY), DATE_SUB(CURDATE(), INTERVAL 19 DAY),  8,  'COMPLETED'),
(7,  6, 9,    3, DATE_SUB(CURDATE(), INTERVAL 18 DAY), DATE_SUB(CURDATE(), INTERVAL 11 DAY), DATE_SUB(CURDATE(), INTERVAL 9 DAY),   10, 'COMPLETED'),
(8,  8, NULL, 2, DATE_SUB(CURDATE(), INTERVAL 16 DAY), DATE_SUB(CURDATE(), INTERVAL 9 DAY),  DATE_SUB(CURDATE(), INTERVAL 10 DAY),  1,  'COMPLETED'),
(9,  9, NULL, 3, DATE_SUB(CURDATE(), INTERVAL 14 DAY), DATE_SUB(CURDATE(), INTERVAL 7 DAY),  DATE_SUB(CURDATE(), INTERVAL 8 DAY),   6,  'COMPLETED'),
(10, 4, 7,    2, DATE_SUB(CURDATE(), INTERVAL 12 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY),  DATE_SUB(CURDATE(), INTERVAL 6 DAY),   8,  'COMPLETED');

-- ---------------------------------------------------------------------
-- 10. loan_items (10 detail peminjaman sesuai 10 transaksi di atas)
-- ---------------------------------------------------------------------
INSERT INTO loan_items (id, loan_id, copy_id, due_date, returned_at, status) VALUES
(1,  1,  2,  DATE_ADD(CURDATE(), INTERVAL 5 DAY),  NULL,                                 'BORROWED'),
(2,  2,  5,  DATE_SUB(CURDATE(), INTERVAL 3 DAY),  NULL,                                 'BORROWED'),
(3,  3,  7,  DATE_SUB(CURDATE(), INTERVAL 5 DAY),  NULL,                                 'BORROWED'),
(4,  4,  3,  DATE_SUB(CURDATE(), INTERVAL 18 DAY), DATE_SUB(CURDATE(), INTERVAL 16 DAY), 'RETURNED'),
(5,  5,  6,  DATE_SUB(CURDATE(), INTERVAL 15 DAY), DATE_SUB(CURDATE(), INTERVAL 14 DAY), 'RETURNED'),
(6,  6,  8,  DATE_SUB(CURDATE(), INTERVAL 23 DAY), DATE_SUB(CURDATE(), INTERVAL 19 DAY), 'RETURNED'),
(7,  7,  10, DATE_SUB(CURDATE(), INTERVAL 11 DAY), DATE_SUB(CURDATE(), INTERVAL 9 DAY),  'RETURNED'),
(8,  8,  1,  DATE_SUB(CURDATE(), INTERVAL 9 DAY),  DATE_SUB(CURDATE(), INTERVAL 10 DAY), 'RETURNED'),
(9,  9,  6,  DATE_SUB(CURDATE(), INTERVAL 7 DAY),  DATE_SUB(CURDATE(), INTERVAL 8 DAY),  'RETURNED'),
(10, 10, 8,  DATE_SUB(CURDATE(), INTERVAL 5 DAY),  DATE_SUB(CURDATE(), INTERVAL 6 DAY),  'RETURNED');

-- ---------------------------------------------------------------------
-- 11. fines (6 data denda: 2 UNPAID untuk pinjaman aktif terlambat, 3 PAID, 1 WAIVED)
-- ---------------------------------------------------------------------
INSERT INTO fines (id, loan_item_id, overdue_days, rate_per_day, amount, status, assessed_at, paid_at) VALUES
(1, 2, 3, 2000.00,  6000.00, 'UNPAID', NOW(),                                  NULL),
(2, 3, 5, 2000.00, 10000.00, 'UNPAID', NOW(),                                  NULL),
(3, 4, 2, 2000.00,  4000.00, 'PAID',   DATE_SUB(NOW(), INTERVAL 16 DAY),       DATE_SUB(NOW(), INTERVAL 16 DAY)),
(4, 5, 1, 2000.00,  2000.00, 'PAID',   DATE_SUB(NOW(), INTERVAL 14 DAY),       DATE_SUB(NOW(), INTERVAL 14 DAY)),
(5, 6, 4, 2000.00,  8000.00, 'PAID',   DATE_SUB(NOW(), INTERVAL 19 DAY),       DATE_SUB(NOW(), INTERVAL 18 DAY)),
(6, 7, 2, 2000.00,  4000.00, 'WAIVED', DATE_SUB(NOW(), INTERVAL 9 DAY),        NULL);

-- ---------------------------------------------------------------------
-- 12. reservations (10 data antrean FIFO: 1 OFFERED, 4 WAITING, 3 FULFILLED, 1 CANCELLED, 1 EXPIRED)
-- ---------------------------------------------------------------------
INSERT INTO reservations (id, member_id, item_id, offered_copy_id, requested_at, status, offered_at, expires_at) VALUES
(1,  4, 7, 9,    DATE_SUB(NOW(), INTERVAL 2 DAY),  'OFFERED',   NOW(),                            DATE_ADD(NOW(), INTERVAL 24 HOUR)),
(2,  1, 3, NULL, DATE_SUB(NOW(), INTERVAL 2 DAY),  'WAITING',   NULL,                             NULL),
(3,  5, 3, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY),  'WAITING',   NULL,                             NULL),
(4,  6, 5, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY),  'WAITING',   NULL,                             NULL),
(5,  8, 5, NULL, DATE_SUB(NOW(), INTERVAL 6 HOUR), 'WAITING',   NULL,                             NULL),
(6,  1, 2, NULL, DATE_SUB(NOW(), INTERVAL 27 DAY), 'FULFILLED', DATE_SUB(NOW(), INTERVAL 26 DAY), DATE_SUB(NOW(), INTERVAL 25 DAY)),
(7,  4, 4, NULL, DATE_SUB(NOW(), INTERVAL 24 DAY), 'FULFILLED', DATE_SUB(NOW(), INTERVAL 23 DAY), DATE_SUB(NOW(), INTERVAL 22 DAY)),
(8,  5, 6, NULL, DATE_SUB(NOW(), INTERVAL 32 DAY), 'FULFILLED', DATE_SUB(NOW(), INTERVAL 31 DAY), DATE_SUB(NOW(), INTERVAL 30 DAY)),
(9,  9, 1, NULL, DATE_SUB(NOW(), INTERVAL 10 DAY), 'CANCELLED', NULL,                             NULL),
(10, 6, 3, NULL, DATE_SUB(NOW(), INTERVAL 15 DAY), 'EXPIRED',   DATE_SUB(NOW(), INTERVAL 14 DAY), DATE_SUB(NOW(), INTERVAL 13 DAY));
