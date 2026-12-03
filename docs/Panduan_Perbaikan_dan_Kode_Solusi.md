# DOKUMEN PANDUAN PERBAIKAN, KODE SOLUSI & PELENGKAP LAPORAN
## SmartLib — Smart Library Management System
**Tanggal Dokumen:** 25 November 2026  
**Status:** Draf Solusi Kode & Materi Pelengkap Laporan (Belum diterapkan langsung ke kode proyek)

---

## DAFTAR ISI
1. [Ringkasan Perubahan per Anggota Kelompok](#1-ringkasan-perubahan-per-anggota-kelompok)
2. [Solusi Anggota 1: OOP, Strategy Pattern & Penyelarasan Interface](#2-solusi-anggota-1-oop-strategy-pattern--penyelarasan-interface)
3. [Solusi Anggota 2: Relasi User ke Member (`MemberDAO.findByUserId`)](#3-solusi-anggota-2-relasi-user-ke-member-memberdaofindbyuserid)
4. [Solusi Anggota 3: Tombol "Ajukan Antrean" di Detail Katalog Buku](#4-solusi-anggota-3-tombol-ajukan-antrean-di-detail-katalog-buku)
5. [Solusi Anggota 4: Penyempurnaan Form Transaksi (`LoanFrame` & `ReturnFrame`)](#5-solusi-anggota-4-penyempurnaan-form-transaksi-loanframe--returnframe)
6. [Solusi Anggota 5: Integrasi Navigasi (`DashboardRouter`, `DashboardFrame` & `MemberHistoryFrame`)](#6-solusi-anggota-5-integrasi-navigasi-dashboardrouter-dashboardframe--memberhistoryframe)
7. [Pelengkap Laporan: Sub-bab 2.4.2 DFD Level 1 & Sub-bab 3.1 Kesimpulan](#7-pelengkap-laporan-sub-bab-242-dfd-level-1--sub-bab-31-kesimpulan)

---

## 1. RINGKASAN PERUBAHAN PER ANGGOTA KELOMPOK

| No | Anggota | File yang Dibuat / Diubah | Deskripsi Singkat Solusi |
|---|---|---|---|
| 1 | **Anggota 1** (Royceyana Y. Silaban) | `com/smartlib/service/CategoryRecommendationStrategy.java`<br>`com/smartlib/interfaces/FinePolicy.java` | Membuat implementasi konkret Strategy Pattern untuk rekomendasi buku, serta merapikan duplikasi interface FinePolicy. |
| 2 | **Anggota 2** (Jonathan M. B. Ginting Suka) | `com/smartlib/dao/MemberDAO.java`<br>`com/smartlib/service/MemberService.java` | Menambahkan fungsi pencarian data Member berdasarkan `user_id` sesi login aktif. |
| 3 | **Anggota 3** (Deby Yasmin Nabila) | `com/smartlib/ui/BookDetailDialog.java` | Menambahkan tombol interaktif *"Ajukan Antrean"* pada dialog buku jika eksemplar tersedia = 0. |
| 4 | **Anggota 4** (Novita Barti Br Barus) | `com/smartlib/ui/LoanFrame.java`<br>`com/smartlib/ui/ReturnFrame.java` | Mengotomatiskan ID Petugas dari sesi login, serta menyediakan tabel pemilih buku yang sedang dipinjam saat pengembalian (tanpa tebak ID). |
| 5 | **Anggota 5** (Morris Vincent A. Situmorang) | `com/smartlib/ui/DashboardRouter.java`<br>`com/smartlib/ui/DashboardFrame.java`<br>`com/smartlib/ui/MemberHistoryFrame.java` | Mengaktifkan `DashboardFrame` sebagai tampilan utama, menghubungkan seluruh tombol menu transaksi, dan membuat jendela riwayat khusus Anggota. |

---

## 2. SOLUSI ANGGOTA 1: OOP, STRATEGY PATTERN & PENYELARASAN INTERFACE

### 2.1 Menghapus Redundansi Interface `FinePolicy`
* **Masalah:** Ada 2 file dengan nama sama:
  1. `src/main/java/com/smartlib/interfaces/FinePolicy.java` (tidak terpakai).
  2. `src/main/java/com/smartlib/policy/FinePolicy.java` (digunakan oleh `DailyFinePolicy`, `GracePeriodFinePolicy`, dan `FineService`).
* **Tindakan:** File `com/smartlib/interfaces/FinePolicy.java` dapat dihapus atau dialihkan untuk mereferensikan `com.smartlib.policy.FinePolicy`.

### 2.2 Membuat Implementasi Strategy Pattern: `CategoryRecommendationStrategy.java`
* **Lokasi Baru:** `src/main/java/com/smartlib/service/CategoryRecommendationStrategy.java`
* **Tujuan:** Memenuhi syarat penerapan Design Pattern Strategy pada PRD Bab 13.

```java
package com.smartlib.service;

import com.smartlib.interfaces.RecommendationStrategy;
import com.smartlib.model.Category;
import com.smartlib.model.LibraryItem;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Penerapan Design Pattern: Strategy Pattern untuk Rekomendasi Buku.
 * Merekomendasikan buku berdasarkan kesamaan kategori yang diminati anggota.
 */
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

---

## 3. SOLUSI ANGGOTA 2: RELASI USER KE MEMBER (`MemberDAO.findByUserId`)

### 3.1 Penambahan Method pada `MemberDAO.java`
* **Lokasi:** `src/main/java/com/smartlib/dao/MemberDAO.java`
* **Tujuan:** Memungkinkan sistem mengambil profil `Member` dari akun `User` yang sedang login saat ini.

```java
    /**
     * Mencari profil anggota berdasarkan ID akun login pengguna (user_id).
     * Digunakan untuk sinkronisasi sesi login anggota dengan riwayat peminjaman dan denda.
     */
    public Optional<Member> findByUserId(int userId) {
        String sql = "SELECT id, member_code, full_name, email, phone, address, join_date, valid_until, status, user_id "
                   + "FROM members WHERE user_id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mencari anggota berdasarkan user_id: " + userId, e);
        }
    }
```

### 3.2 Penambahan Method pada `MemberService.java`
* **Lokasi:** `src/main/java/com/smartlib/service/MemberService.java`

```java
    public Optional<Member> getMemberByUserId(int userId) {
        return memberDAO.findByUserId(userId);
    }
```

---

## 4. SOLUSI ANGGOTA 3: TOMBOL "AJUKAN ANTREAN" DI DETAIL KATALOG BUKU

### 4.1 Modifikasi `BookDetailDialog.java`
* **Lokasi:** `src/main/java/com/smartlib/ui/BookDetailDialog.java`
* **Tujuan:** Ketika buku stoknya `0` (semua eksemplar sedang dipinjam), tombol **"Ajukan Antrean"** akan aktif, sehingga anggota bisa langsung memesan antrean FIFO sesuai Use Case 2.5.7.

```java
package com.smartlib.ui;

import com.smartlib.model.*;
import com.smartlib.service.AuthService;
import com.smartlib.service.BookService;
import com.smartlib.service.MemberService;
import com.smartlib.service.ReservationService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Optional;

final class BookDetailDialog {

    private BookDetailDialog() { }

    static void show(Component parent, BookService service, int bookId) {
        BookStockSummary summary = UiKit.call(parent, () -> service.getSummary(bookId));
        List<BookCopy> copies = UiKit.call(parent, () -> service.listCopies(bookId));
        if (summary == null || copies == null) return;

        Book b = summary.book();
        StringBuilder text = new StringBuilder();
        text.append("Judul        : ").append(b.getTitle()).append('\n');
        text.append("Penulis      : ").append(b.getAuthorNames().isEmpty() ? "-" : b.getAuthorNames()).append('\n');
        text.append("Kategori     : ").append(b.getCategory().getName()).append('\n');
        text.append("ISBN         : ").append(b.getIsbn() == null ? "-" : b.getIsbn()).append('\n');
        text.append("Penerbit     : ").append(b.getPublisher() == null ? "-" : b.getPublisher()).append('\n');
        text.append("Tahun terbit : ").append(b.getPublicationYear() == null ? "-" : b.getPublicationYear()).append('\n');
        text.append("Jenis        : ").append(b.getDetails()).append('\n');
        text.append("Deskripsi    : ").append(b.getDescription().isEmpty() ? "-" : b.getDescription()).append('\n');
        text.append('\n');
        text.append("Stok: Total ").append(summary.totalCopies())
                .append(" | Tersedia ").append(summary.availableCopies())
                .append(" | Dipinjam ").append(summary.borrowedCopies())
                .append(" | Cadangan/Rusak ").append(summary.otherCopies());

        JTextArea area = new JTextArea(text.toString());
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        DefaultTableModel model = UiKit.model("Barcode", "Status", "Lokasi Rak");
        for (BookCopy c : copies) {
            model.addRow(new Object[]{c.getBarcode(), c.getStatus().getLabel(),
                    c.getShelfLocation().isEmpty() ? "-" : c.getShelfLocation()});
        }
        JScrollPane copyScroll = new JScrollPane(UiKit.table(model));
        copyScroll.setBorder(BorderFactory.createTitledBorder("Eksemplar Fisik"));
        copyScroll.setPreferredSize(new Dimension(560, 140));

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), "Detail Koleksi Buku",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.add(new JScrollPane(area), BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        south.add(copyScroll, BorderLayout.CENTER);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));

        // Tombol Reservasi / Antrean jika stok habis
        if (summary.availableCopies() == 0 && summary.totalCopies() > 0) {
            JButton btnQueue = new JButton("📌 Ajukan Antrean (FIFO)");
            btnQueue.setBackground(new Color(0xE65100));
            btnQueue.setForeground(Color.WHITE);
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
        }

        JButton close = UiKit.button("Tutup", dialog::dispose);
        actionRow.add(close);

        south.add(actionRow, BorderLayout.SOUTH);
        dialog.add(south, BorderLayout.SOUTH);
        dialog.setSize(620, 540);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
```

---

## 5. SOLUSI ANGGOTA 4: PENYEMPURNAAN FORM TRANSAKSI (`LoanFrame` & `ReturnFrame`)

### 5.1 Penyempurnaan `LoanFrame.java`
* **Perbaikan:**
  1. `ID User Petugas` otomatis terisi dari user yang login (`AuthService.getInstance().getCurrentUser()`) dan dibuat *non-editable*.
  2. Menampilkan informasi nama petugas yang bertugas memproses.

```java
package com.smartlib.ui;

import com.smartlib.exception.BusinessRuleException;
import com.smartlib.model.BorrowReceipt;
import com.smartlib.model.User;
import com.smartlib.service.AuthService;
import com.smartlib.service.LoanService;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

/** Form transaksi peminjaman buku oleh Petugas / Admin. */
public class LoanFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final JTextField memberIdField = new JTextField(16);
    private final JTextField copyIdField = new JTextField(16);
    private final JTextField staffUserIdField = new JTextField(16);
    private final LoanService loanService = new LoanService();

    public LoanFrame() {
        super("SmartLib — Transaksi Peminjaman Buku");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(480, 280);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 15, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, c, 0, "ID Anggota (Peminjam):", memberIdField);
        addRow(form, c, 1, "ID Eksemplar Buku:", copyIdField);
        addRow(form, c, 2, "ID Petugas Pemroses:", staffUserIdField);

        // Auto-fill ID Petugas dari session login saat ini
        Optional<User> currentUser = AuthService.getInstance().getCurrentUser();
        if (currentUser.isPresent()) {
            staffUserIdField.setText(String.valueOf(currentUser.get().getId()));
            staffUserIdField.setEditable(false);
            staffUserIdField.setToolTipText("Diproses oleh: " + currentUser.get().getFullName());
        }

        JButton borrowButton = new JButton("Proses Peminjaman");
        borrowButton.setBackground(new Color(0x1976D2));
        borrowButton.setForeground(Color.WHITE);
        borrowButton.setFont(borrowButton.getFont().deriveFont(Font.BOLD));
        borrowButton.addActionListener(e -> borrowBook());

        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        form.add(borrowButton, c);
        add(form, BorderLayout.CENTER);
    }

    private void addRow(JPanel panel, GridBagConstraints c, int row, String label, JTextField field) {
        c.gridwidth = 1; c.gridy = row; c.gridx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1; panel.add(field, c);
    }

    private void borrowBook() {
        try {
            long memberId = Long.parseLong(memberIdField.getText().trim());
            long copyId = Long.parseLong(copyIdField.getText().trim());
            long staffId = Long.parseLong(staffUserIdField.getText().trim());

            BorrowReceipt receipt = loanService.borrow(memberId, copyId, staffId);
            JOptionPane.showMessageDialog(this,
                    "Peminjaman Berhasil Dicatat!\n"
                            + "ID Transaksi Pinjam : " + receipt.loanId() + "\n"
                            + "ID Detail Item       : " + receipt.loanItemId() + "\n"
                            + "Batas Jatuh Tempo   : " + receipt.dueDate() + " (7 Hari)",
                    "Transaksi Berhasil", JOptionPane.INFORMATION_MESSAGE);
            memberIdField.setText("");
            copyIdField.setText("");
        } catch (NumberFormatException ex) {
            showError("ID Anggota dan ID Eksemplar harus berupa angka yang valid.");
        } catch (BusinessRuleException ex) {
            showError("Peminjaman Ditolak:\n" + ex.getMessage());
        } catch (Exception ex) {
            showError("Terjadi kesalahan: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Peminjaman", JOptionPane.WARNING_MESSAGE);
    }
}
```

---

### 5.2 Penyempurnaan `ReturnFrame.java` (Dengan Tabel Pinjaman Aktif)
* **Perbaikan:** Menampilkan tabel pinjaman yang sedang aktif sehingga petugas cukup mengklik buku yang sedang dikembalikan tanpa perlu menebak `loan_item_id`.

```java
package com.smartlib.ui;

import com.smartlib.config.DatabaseConnection;
import com.smartlib.exception.BusinessRuleException;
import com.smartlib.model.ReturnReceipt;
import com.smartlib.service.LoanService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.NumberFormat;
import java.util.Locale;

/** Form pengembalian buku dengan tabel daftar pinjaman aktif. */
public class ReturnFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID Item", "ID Pinjam", "Kode Anggota", "Peminjam", "Judul Buku", "Tgl Pinjam", "Jatuh Tempo"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final LoanService loanService = new LoanService();

    public ReturnFrame() {
        super("SmartLib — Pengembalian Buku");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(850, 480);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Pilih transaksi buku yang dikembalikan dari daftar pinjaman aktif di bawah:");
        title.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        top.add(title, BorderLayout.WEST);

        JButton refreshBtn = new JButton("Refresh Daftar");
        refreshBtn.addActionListener(e -> loadActiveLoans());
        JPanel tr = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tr.add(refreshBtn);
        top.add(tr, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton returnButton = new JButton("Proses Pengembalian Buku Terpilih");
        returnButton.setBackground(new Color(0x388E3C));
        returnButton.setForeground(Color.WHITE);
        returnButton.setFont(returnButton.getFont().deriveFont(Font.BOLD, 13f));
        returnButton.addActionListener(e -> processReturn());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        bottom.add(returnButton);
        add(bottom, BorderLayout.SOUTH);

        loadActiveLoans();
    }

    private void loadActiveLoans() {
        tableModel.setRowCount(0);
        String sql = "SELECT li.id AS loan_item_id, l.id AS loan_id, m.member_code, m.full_name, "
                   + "item.title, l.loan_date, li.due_date "
                   + "FROM loan_items li "
                   + "JOIN loans l ON l.id = li.loan_id "
                   + "JOIN members m ON m.id = l.member_id "
                   + "JOIN book_copies bc ON bc.id = li.copy_id "
                   + "JOIN library_items item ON item.id = bc.item_id "
                   + "WHERE li.status = 'BORROWED' ORDER BY li.due_date ASC";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getLong("loan_item_id"),
                        rs.getLong("loan_id"),
                        rs.getString("member_code"),
                        rs.getString("full_name"),
                        rs.getString("title"),
                        rs.getDate("loan_date"),
                        rs.getDate("due_date")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pinjaman aktif: " + ex.getMessage());
        }
    }

    private void processReturn() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris buku yang akan dikembalikan terlebih dahulu.");
            return;
        }

        long loanItemId = (Long) tableModel.getValueAt(row, 0);
        String bookTitle = (String) tableModel.getValueAt(row, 4);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Konfirmasi pengembalian buku:\n\"" + bookTitle + "\"?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            ReturnReceipt receipt = loanService.returnBook(loanItemId);
            NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
            String amount = currency.format(receipt.fineAmount());

            String msg = "Pengembalian Berhasil!\n"
                       + "Keterlambatan : " + receipt.overdueDays() + " Hari\n"
                       + "Denda        : " + amount;
            if (receipt.copyReservedForNextMember()) {
                msg += "\n\n📌 Catatan: Buku langsung dialokasikan RESERVED untuk antrean nomor ID: "
                     + receipt.nextReservationId() + " (Batas 24 Jam).";
            } else {
                msg += "\n\nBuku telah tersedia kembali (AVAILABLE).";
            }
            JOptionPane.showMessageDialog(this, msg, "Selesai", JOptionPane.INFORMATION_MESSAGE);
            loadActiveLoans();
        } catch (BusinessRuleException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Perhatian", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memproses: " + ex.getMessage());
        }
    }
}
```

---

## 6. SOLUSI ANGGOTA 5: INTEGRASI NAVIGASI (`DashboardRouter`, `DashboardFrame` & `MemberHistoryFrame`)

### 6.1 Memperbarui `DashboardRouter.java`
* **Lokasi:** `src/main/java/com/smartlib/ui/DashboardRouter.java`
* **Perbaikan:** Menghubungkan user **Admin & Petugas langsung ke `DashboardFrame`**, dan user **Anggota ke menu khusus Anggota**.

```java
package com.smartlib.ui;

import com.smartlib.model.Permission;
import com.smartlib.model.Role;
import com.smartlib.model.User;
import com.smartlib.service.AuthService;

import javax.swing.*;

public final class DashboardRouter {

    private DashboardRouter() { }

    public static void open(User user) {
        SwingUtilities.invokeLater(() -> {
            // Admin & Petugas membuka Dashboard Utama yang kaya statistik
            if (user.getRole() == Role.ADMIN || user.getRole() == Role.PETUGAS) {
                new DashboardFrame(user).setVisible(true);
                return;
            }

            // Anggota membuka antarmuka khusus Anggota
            openMemberMenu(user);
        });
    }

    private static void openMemberMenu(User user) {
        JFrame frame = new JFrame("SmartLib — Area Anggota (" + user.getFullName() + ")");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(440, 380);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new java.awt.GridLayout(0, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel welcome = new JLabel("<html><b>Halo, " + user.getFullName() + "</b><br>Role: Anggota Perpustakaan</html>");
        panel.add(welcome);

        JButton btnCatalog = new JButton("📖  Katalog & Pencarian Buku");
        btnCatalog.addActionListener(e -> new CatalogFrame().setVisible(true));
        panel.add(btnCatalog);

        JButton btnHistory = new JButton("📋  Riwayat Peminjaman & Denda Saya");
        btnHistory.addActionListener(e -> new MemberHistoryFrame(user).setVisible(true));
        panel.add(btnHistory);

        JButton btnQueue = new JButton("📌  Status Antrean Saya");
        btnQueue.addActionListener(e -> new ReservationFrame().setVisible(true));
        panel.add(btnQueue);

        JButton btnAccount = new JButton("👤  Kelola Akun Saya");
        btnAccount.addActionListener(e -> new ManageAccountFrame(null).setVisible(true));
        panel.add(btnAccount);

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            AuthService.getInstance().logout();
            frame.dispose();
            new LoginFrame().setVisible(true);
        });
        panel.add(btnLogout);

        frame.add(panel);
        frame.setVisible(true);
    }
}
```

### 6.2 Menghubungkan Tombol Menu di `DashboardFrame.java`
* **Lokasi:** `src/main/java/com/smartlib/ui/DashboardFrame.java`
* **Perbaikan baris 141-159:** Hubungkan tombol menu ke kelas JFrame yang sesungguhnya:

```java
        addNavButton(panel, "🔄  Peminjaman",
                user.hasPermission(Permission.PROCESS_LOAN),
                () -> new LoanFrame().setVisible(true));

        addNavButton(panel, "↩  Pengembalian",
                user.hasPermission(Permission.PROCESS_RETURN),
                () -> new ReturnFrame().setVisible(true));

        addNavButton(panel, "📌  Antrean Buku",
                user.hasPermission(Permission.PROCESS_LOAN),
                () -> new ReservationFrame().setVisible(true));

        addNavButton(panel, "💰  Denda Keterlambatan",
                user.hasPermission(Permission.PROCESS_RETURN),
                () -> new FineFrame().setVisible(true));

        addNavButton(panel, "📊  Laporan",
                user.hasPermission(Permission.VIEW_REPORTS),
                () -> new ReportFrame(user).setVisible(true));

        addNavButton(panel, "👥  Kelola Pengguna",
                user.hasPermission(Permission.MANAGE_USERS),
                () -> new UserManagementFrame().setVisible(true));
```

### 6.3 Membuat `MemberHistoryFrame.java` (Khusus Anggota)
* **Lokasi Baru:** `src/main/java/com/smartlib/ui/MemberHistoryFrame.java`
* **Tujuan:** Menampilkan buku yang sedang dipinjam oleh anggota yang sedang login beserta status denda pribadinya.

```java
package com.smartlib.ui;

import com.smartlib.config.DatabaseConnection;
import com.smartlib.model.Member;
import com.smartlib.model.User;
import com.smartlib.service.MemberService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

public class MemberHistoryFrame extends JFrame {
    private final DefaultTableModel loanModel = new DefaultTableModel(
            new String[]{"Judul Buku", "Tanggal Pinjam", "Jatuh Tempo", "Status"}, 0);
    private final DefaultTableModel fineModel = new DefaultTableModel(
            new String[]{"ID Denda", "Buku Terkait", "Hari Terlambat", "Nominal", "Status Pembayaran"}, 0);

    public MemberHistoryFrame(User user) {
        super("SmartLib — Riwayat & Denda Pribadi");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(780, 500);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("📖 Pinjaman Aktif & Riwayat", new JScrollPane(new JTable(loanModel)));
        tabs.addTab("💰 Informasi Denda Keterlambatan", new JScrollPane(new JTable(fineModel)));
        add(tabs, BorderLayout.CENTER);

        loadData(user);
    }

    private void loadData(User user) {
        MemberService ms = new MemberService();
        Optional<Member> m = ms.getMemberByUserId(user.getId());
        if (m.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Akun belum terhubung ke data anggota.");
            return;
        }
        int memberId = m.get().getId();

        // Muat Riwayat Pinjam
        String sqlLoan = "SELECT item.title, l.loan_date, li.due_date, li.status "
                       + "FROM loan_items li JOIN loans l ON l.id = li.loan_id "
                       + "JOIN book_copies bc ON bc.id = li.copy_id "
                       + "JOIN library_items item ON item.id = bc.item_id "
                       + "WHERE l.member_id = ? ORDER BY l.id DESC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlLoan)) {
            ps.setInt(1, memberId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                loanModel.addRow(new Object[]{
                        rs.getString("title"), rs.getDate("loan_date"),
                        rs.getDate("due_date"), rs.getString("status")
                });
            }
        } catch (Exception ignored) { }

        // Muat Denda
        String sqlFine = "SELECT f.id, item.title, f.overdue_days, f.amount, f.status "
                       + "FROM fines f JOIN loan_items li ON li.id = f.loan_item_id "
                       + "JOIN loans l ON l.id = li.loan_id "
                       + "JOIN book_copies bc ON bc.id = li.copy_id "
                       + "JOIN library_items item ON item.id = bc.item_id "
                       + "WHERE l.member_id = ? ORDER BY f.id DESC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlFine)) {
            ps.setInt(1, memberId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                fineModel.addRow(new Object[]{
                        rs.getInt("id"), rs.getString("title"),
                        rs.getInt("overdue_days"), "Rp " + rs.getBigDecimal("amount"),
                        rs.getString("status")
                });
            }
        } catch (Exception ignored) { }
    }
}
```

---

## 7. PELENGKAP LAPORAN: SUB-BAB 2.4.2 DFD LEVEL 1 & SUB-BAB 3.1 KESIMPULAN

Draf teks di bawah ini dapat langsung disalin ke draf dokumen laporan tugas besar Anda untuk mengisi bagian yang masih kosong di halaman 15 dan 16.

### 7.1 Naskah Sub-bab 2.4.2 DFD Level 1
> **2.4.2 DFD Level 1**  
> DFD Level 1 memecah proses utama sistem manajemen perpustakaan SmartLib menjadi 5 sub-proses fungsional yang terhubung dengan penyimpanan data (*data store*):
> 
> 1. **Proses 1.0 (Pengelolaan Autentikasi & Akun):**  
>    Pengguna (Admin, Petugas, Anggota) mengirimkan kredensial login. Sistem memvalidasi kredensial terhadap data store **D1 (Data User)** dan **D2 (Data Role)**. Jika valid, sistem menghasilkan status sesi login dan membuka hak akses sesuai peran pengguna.
> 
> 2. **Proses 2.0 (Pengelolaan Master Data & Katalog):**  
>    Admin dan Petugas melakukan input dan pembaharuan data koleksi buku, penulis, dan eksemplar ke dalam **D3 (Data Koleksi)** dan **D4 (Data Eksemplar)**, serta data anggota ke **D5 (Data Anggota)**. Anggota melakukan pencarian katalog buku, dan sistem menampilkan informasi ketersediaan eksemplar secara *real-time*.
> 
> 3. **Proses 3.0 (Pengelolaan Transaksi Peminjaman & Pengembalian):**  
>    Petugas menginput data peminjaman buku. Sistem memvalidasi aturan batas pinjaman (maks. 3 eksemplar) dan ketiadaan denda melalui **D5 (Data Anggota)** serta mengubah status buku menjadi `BORROWED` pada **D4 (Data Eksemplar)**, lalu mencatat data ke **D6 (Data Peminjaman)**. Saat pengembalian, sistem menghitung durasi keterlambatan terhadap jatuh tempo.
> 
> 4. **Proses 4.0 (Pengelolaan Antrean Buku FIFO & Denda):**  
>    Apabila stok buku kosong, permintaan antrean anggota dicatat pada **D7 (Data Antrean)** berbasis urutan waktu (*First In, First Out*). Ketika buku dikembalikan pada Proses 3.0, sistem otomatis mengalokasikan eksemplar berstatus `RESERVED` selama 24 jam untuk anggota antrean terdepan. Jika pengembalian terlambat, sistem menerbitkan catatan denda pada **D8 (Data Denda)** sebesar Rp2.000 per hari keterlambatan.
> 
> 5. **Proses 5.0 (Pengelolaan Laporan & Dashboard):**  
>    Sistem mengagregasi data dari seluruh data store (peminjaman, pengembalian, eksemplar, dan denda) untuk menyajikan ringkasan statistik dan laporan analitis (daftar keterlambatan, buku terpopuler, dan aktivitas anggota) kepada Admin dan Petugas.

---

### 7.2 Naskah Sub-bab 3.1 Kesimpulan
> **BAB III PENUTUP**  
> **3.1 Kesimpulan**  
> Berdasarkan hasil analisis, perancangan, implementasi, dan pengujian yang telah dilaksanakan pada proyek tugas besar ini, dapat diambil kesimpulan sebagai berikut:
> 
> 1. **Peningkatan Efisiensi dan Akurasi Operasional Perpustakaan:**  
>    Aplikasi desktop SmartLib (*Smart Library Management System*) berhasil mengintegrasikan seluruh proses inti perpustakaan—mulai dari katalogisasi buku, pencatatan eksemplar, transaksi peminjaman, pengembalian, hingga perhitungan denda keterlambatan secara otomatis. Hal ini mengeliminasi pencatatan manual yang sebelumnya menggunakan Google Form, sehingga meminimalkan risiko kesalahan pencatatan dan bentrok ketersediaan fisik buku.
> 
> 2. **Keadilan Layanan Melalui Sistem Antrean FIFO:**  
>    Implementasi mekanisme antrean berbasis metode *First In, First Out* (FIFO) dengan batas penawaran 24 jam berhasil memberikan solusi yang adil dan transparan bagi anggota perpustakaan ketika seluruh eksemplar judul buku yang diminati sedang dipinjam, sehingga mencegah perebutan kesempatan pinjam buku.
> 
> 3. **Penerapan Konsep Pemrograman Berorientasi Objek Lanjutan:**  
>    Sistem SmartLib telah menerapkan prinsip-prinsip utama Pemrograman Berorientasi Objek (PBO) Lanjutan secara nyata, antara lain:
>    - *Inheritance & Polymorphism* pada pemodelan hierarki koleksi perpustakaan (`Book`, `EBook`, `Journal` yang mewarisi `LibraryItem`).
>    - *Abstract Class & Interface* (`Borrowable`, `FinePolicy`, `RecommendationStrategy`) untuk mendefinisikan kontrak perilaku sistem yang fleksibel.
>    - *Design Pattern (Strategy Pattern)* pada penentuan kebijakan denda keterlambatan dan algoritma rekomendasi buku.
>    - *Encapsulation & Exception Handling* untuk menjaga integritas data dan menangani pelanggaran aturan bisnis secara elegan.
>    - *Role-Based Access Control (RBAC)* dengan enkripsi password PBKDF2 untuk menjamin keamanan akses data pengguna.
> 
> 4. **Kesiapan Sistem:**  
>    Aplikasi berbasis Java Swing dengan arsitektur berlapis (*UI, Service, DAO, Model*) yang terhubung ke database relasional MySQL melalui JDBC telah diuji dan mampu berjalan dengan konsisten serta memenuhi seluruh kriteria penerimaan yang ditargetkan pada dokumen kebutuhan sistem.

---

## 8. FITUR PENGATURAN KEBIJAKAN DI DALAM APLIKASI (GUI ADMIN)

Sesuai PRD Bagian 6 (Fitur: *Mengubah aturan peminjaman* khusus Admin) dan Laporan Akhir Butir 48 (*Admin dapat mengatur ketentuan operasional peminjaman*), Admin **dapat mengubah aturan peminjaman langsung dari antarmuka aplikasi** tanpa harus mengedit kode sumber program.

### 8.1 Penyesuaian Dinamis pada `LoanService.java`
Agar nilai aturan dapat diubah sewaktu-waktu saat aplikasi berjalan, konstanta diubah menjadi variabel dinamis ber-setter:

```java
    // Variabel aturan dinamis (dapat diubah oleh Admin lewat aplikasi)
    private static int maxActiveBooks = 3;
    private static int loanPeriodDays = 7;
    private static BigDecimal dailyFineRate = new BigDecimal("2000.00");
    private static FinePolicy finePolicy = new DailyFinePolicy(dailyFineRate);

    public static int getMaxActiveBooks() { return maxActiveBooks; }
    public static void setMaxActiveBooks(int max) { maxActiveBooks = max; }

    public static int getLoanPeriodDays() { return loanPeriodDays; }
    public static void setLoanPeriodDays(int days) { loanPeriodDays = days; }

    public static BigDecimal getDailyFineRate() { return dailyFineRate; }
    public static void setDailyFineRate(BigDecimal rate) {
        dailyFineRate = rate;
        finePolicy = new DailyFinePolicy(rate);
    }

    public static FinePolicy getFinePolicy() { return finePolicy; }
    public static void setFinePolicy(FinePolicy policy) { finePolicy = policy; }
```

### 8.2 Form GUI Pengaturan Kebijakan: `PolicyManagementFrame.java`
* **Lokasi Baru:** `src/main/java/com/smartlib/ui/PolicyManagementFrame.java`
* **Hak Akses:** Hanya dapat dibuka oleh Admin (`Permission.CHANGE_LOAN_RULES`).

```java
package com.smartlib.ui;

import com.smartlib.model.Permission;
import com.smartlib.policy.DailyFinePolicy;
import com.smartlib.policy.GracePeriodFinePolicy;
import com.smartlib.service.AuthService;
import com.smartlib.service.LoanService;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

/** Form pengaturan kebijakan operasional perpustakaan khusus Admin. */
public class PolicyManagementFrame extends JFrame {

    private final JSpinner spMaxBooks = new JSpinner(new SpinnerNumberModel(LoanService.getMaxActiveBooks(), 1, 10, 1));
    private final JSpinner spLoanDays = new JSpinner(new SpinnerNumberModel(LoanService.getLoanPeriodDays(), 1, 30, 1));
    private final JTextField tfFineRate = new JTextField(String.valueOf(LoanService.getDailyFineRate()), 12);
    private final JComboBox<String> cbPolicyStrategy = new JComboBox<>(new String[]{
            "Denda Harian Langsung (Daily Fine Policy)",
            "Masa Tenggang 2 Hari Bebas Denda (Grace Period Policy)"
    });

    public PolicyManagementFrame() {
        super("SmartLib — Pengaturan Kebijakan Perpustakaan");
        AuthService.getInstance().requirePermission(Permission.CHANGE_LOAN_RULES);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(520, 340);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 15, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, c, 0, "Batas Maksimal Buku Dipinjam:", spMaxBooks);
        addRow(form, c, 1, "Masa Peminjaman Buku (Hari):", spLoanDays);
        addRow(form, c, 2, "Tarif Denda Keterlambatan (Rp/Hari):", tfFineRate);
        addRow(form, c, 3, "Strategi Perhitungan Denda:", cbPolicyStrategy);

        JButton btnSave = new JButton("Simpan Kebijakan Baru");
        btnSave.setBackground(new Color(0x1976D2));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(btnSave.getFont().deriveFont(Font.BOLD, 13f));
        btnSave.addActionListener(e -> savePolicy());

        c.gridx = 0; c.gridy = 4; c.gridwidth = 2;
        form.add(btnSave, c);
        add(form, BorderLayout.CENTER);
    }

    private void addRow(JPanel p, GridBagConstraints c, int row, String label, JComponent comp) {
        c.gridwidth = 1; c.gridy = row; c.gridx = 0;
        p.add(new JLabel(label), c);
        c.gridx = 1; p.add(comp, c);
    }

    private void savePolicy() {
        try {
            int maxBooks = (Integer) spMaxBooks.getValue();
            int loanDays = (Integer) spLoanDays.getValue();
            BigDecimal fineRate = new BigDecimal(tfFineRate.getText().trim());

            if (fineRate.signum() < 0) {
                JOptionPane.showMessageDialog(this, "Tarif denda tidak boleh bernilai negatif.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            LoanService.setMaxActiveBooks(maxBooks);
            LoanService.setLoanPeriodDays(loanDays);
            LoanService.setDailyFineRate(fineRate);

            if (cbPolicyStrategy.getSelectedIndex() == 0) {
                LoanService.setFinePolicy(new DailyFinePolicy(fineRate));
            } else {
                LoanService.setFinePolicy(new GracePeriodFinePolicy(fineRate, 2));
            }

            JOptionPane.showMessageDialog(this,
                    "Kebijakan berhasil diperbarui dan langsung aktif di seluruh sistem:\n"
                            + "• Batas Maksimal Pinjam : " + maxBooks + " Eksemplar\n"
                            + "• Masa Peminjaman       : " + loanDays + " Hari\n"
                            + "• Tarif Denda/Hari       : Rp " + fineRate + "\n"
                            + "• Strategi Denda        : " + cbPolicyStrategy.getSelectedItem(),
                    "Pengaturan Disimpan", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Format tarif denda harus berupa angka desimal valid.", "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }
}
```

### 8.3 Menambahkan Tombol di Menu Navigasi `DashboardFrame`
Di dalam method `buildSidebar()` pada `DashboardFrame.java` (tepat di bawah tombol *👥 Kelola Pengguna*, sekitar baris 277):
```java
        addNavButton(
                panel,
                "⚙️  Aturan Peminjaman",
                user.hasPermission(Permission.CHANGE_LOAN_RULES),
                () -> new PolicyManagementFrame().setVisible(true)
        );
```

---
*Dokumen ini disimpan di folder `docs/` proyek Anda untuk dipelajari bersama kelompok sebelum dilakukan penggabungan kode.*
