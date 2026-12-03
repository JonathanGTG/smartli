package com.smartlib.ui;

import com.smartlib.config.DatabaseConnection;
import com.smartlib.policy.FinePolicy;
import com.smartlib.service.FineService;
import com.smartlib.service.LoanService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Form melihat seluruh denda keterlambatan anggota (baik denda tercatat maupun denda berjalan
 * dari buku terlambat yang belum dikembalikan) dan mencatat pelunasan / pembebasan oleh petugas.
 */
public class FineFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private record FineRow(Long fineId, long loanItemId, String memberDisplay, String bookTitle, String status) { }

    private final JTextField tfSearch = new JTextField(18);
    private final JComboBox<String> cbStatusFilter = new JComboBox<>(new String[]{
            "Semua Status",
            "UNPAID & BERJALAN",
            "UNPAID",
            "BERJALAN",
            "PAID",
            "WAIVED"
    });

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID Denda", "ID Detail", "Anggota", "Judul Buku", "Hari", "Tarif/Hari", "Jumlah", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
    private final JLabel lblInfo = new JLabel("Pilih baris denda berstatus UNPAID untuk menandai lunas atau membebaskan.");
    private final List<FineRow> rows = new ArrayList<>();
    private final FineService fineService = new FineService();

    public FineFrame() {
        super("SmartLib — Denda Keterlambatan Anggota");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 500);
        setMinimumSize(new Dimension(840, 420));
        setLocationRelativeTo(null);

        table.setRowSorter(sorter);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.styleTable(table);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        top.add(new JLabel("Cari (Anggota / Buku / ID):"));
        top.add(tfSearch);
        top.add(new JLabel("Status:"));
        top.add(cbStatusFilter);

        JButton btnFilter = new JButton("Filter");
        btnFilter.addActionListener(e -> applyFilter());
        JButton btnReset = new JButton("Reset");
        btnReset.addActionListener(e -> {
            tfSearch.setText("");
            cbStatusFilter.setSelectedIndex(0);
            sorter.setRowFilter(null);
        });
        JButton btnRefresh = new JButton("⟳ Muat Ulang");
        btnRefresh.addActionListener(e -> loadFines());

        tfSearch.addActionListener(e -> applyFilter());
        cbStatusFilter.addActionListener(e -> applyFilter());

        top.add(btnFilter);
        top.add(btnReset);
        top.add(btnRefresh);

        JButton paidButton = UiKit.accentButton("✓ Tandai Denda Lunas (PAID)", Theme.SUCCESS);
        paidButton.addActionListener(e -> markSelectedFinePaid());

        JButton waiveButton = UiKit.accentButton("Bebaskan Denda (WAIVED)", Theme.NAVY_700);
        waiveButton.addActionListener(e -> markSelectedFineWaived());

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.add(waiveButton);
        actionPanel.add(paidButton);

        JPanel bottom = new JPanel(new BorderLayout(10, 6));
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
        lblInfo.setFont(lblInfo.getFont().deriveFont(Font.BOLD, 12f));
        bottom.add(lblInfo, BorderLayout.CENTER);
        bottom.add(actionPanel, BorderLayout.EAST);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateSelectionInfo();
        });

        add(top, BorderLayout.NORTH);
        add(Theme.scroll(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        loadFines();
    }

    private void applyFilter() {
        String text = tfSearch.getText().trim();
        String statusChoice = (String) cbStatusFilter.getSelectedItem();

        List<RowFilter<DefaultTableModel, Object>> filters = new ArrayList<>();
        if (!text.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
        }
        if (statusChoice != null && !"Semua Status".equals(statusChoice)) {
            if ("UNPAID & BERJALAN".equals(statusChoice)) {
                filters.add(RowFilter.regexFilter("(?i)^(UNPAID|BERJALAN)", 7));
            } else {
                filters.add(RowFilter.regexFilter("(?i)^" + Pattern.quote(statusChoice), 7));
            }
        }
        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    private void loadFines() {
        tableModel.setRowCount(0);
        rows.clear();

        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        FinePolicy policy = LoanService.getFinePolicy();
        LocalDate today = LocalDate.now();

        try (Connection conn = DatabaseConnection.getConnection()) {
            // 1. Denda berjalan (pinjaman aktif yang sudah terlambat tetapi belum dikembalikan)
            String sqlRunning = "SELECT li.id AS loan_item_id, m.member_code, m.full_name, i.title, li.due_date "
                    + "FROM loan_items li "
                    + "JOIN loans l ON l.id = li.loan_id "
                    + "JOIN members m ON m.id = l.member_id "
                    + "JOIN item_copies c ON c.id = li.copy_id "
                    + "JOIN library_items i ON i.id = c.item_id "
                    + "WHERE li.status = 'BORROWED' AND li.due_date < CURDATE() "
                    + "  AND NOT EXISTS (SELECT 1 FROM fines f WHERE f.loan_item_id = li.id) "
                    + "ORDER BY li.due_date ASC";

            try (PreparedStatement ps = conn.prepareStatement(sqlRunning);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long loanItemId = rs.getLong("loan_item_id");
                    String memberDisplay = rs.getString("member_code") + " - " + rs.getString("full_name");
                    String title = rs.getString("title");
                    Date sqlDue = rs.getDate("due_date");
                    if (sqlDue == null) continue;

                    LocalDate dueDate = sqlDue.toLocalDate();
                    long rawDays = ChronoUnit.DAYS.between(dueDate, today);
                    int billableDays = policy.overdueDays(dueDate, today);
                    BigDecimal amount = billableDays > 0 ? policy.calculateFine(billableDays) : BigDecimal.ZERO;
                    String statusText = billableDays > 0
                            ? "BERJALAN (Belum Dikembalikan)"
                            : "BERJALAN (Masa Tenggang)";

                    rows.add(new FineRow(null, loanItemId, memberDisplay, title, statusText));
                    tableModel.addRow(new Object[]{
                            "- (Berjalan)",
                            loanItemId,
                            memberDisplay,
                            title,
                            rawDays + " hari",
                            currency.format(policy.ratePerDay()),
                            currency.format(amount),
                            statusText
                    });
                }
            }

            // 2. Denda resmi yang sudah tercatat di tabel fines (UNPAID di atas, lalu PAID/WAIVED)
            String sqlRecorded = "SELECT f.id AS fine_id, f.loan_item_id, m.member_code, m.full_name, "
                    + "       i.title, f.overdue_days, f.rate_per_day, f.amount, f.status "
                    + "FROM fines f "
                    + "JOIN loan_items li ON li.id = f.loan_item_id "
                    + "JOIN loans l ON l.id = li.loan_id "
                    + "JOIN members m ON m.id = l.member_id "
                    + "JOIN item_copies c ON c.id = li.copy_id "
                    + "JOIN library_items i ON i.id = c.item_id "
                    + "ORDER BY CASE WHEN f.status = 'UNPAID' THEN 0 ELSE 1 END, f.assessed_at DESC, f.id DESC";

            try (PreparedStatement ps = conn.prepareStatement(sqlRecorded);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long fineId = rs.getLong("fine_id");
                    long loanItemId = rs.getLong("loan_item_id");
                    String memberDisplay = rs.getString("member_code") + " - " + rs.getString("full_name");
                    String title = rs.getString("title");
                    int days = rs.getInt("overdue_days");
                    BigDecimal rate = rs.getBigDecimal("rate_per_day");
                    BigDecimal amount = rs.getBigDecimal("amount");
                    String status = rs.getString("status");

                    rows.add(new FineRow(fineId, loanItemId, memberDisplay, title, status));
                    tableModel.addRow(new Object[]{
                            fineId,
                            loanItemId,
                            memberDisplay,
                            title,
                            days + " hari",
                            currency.format(rate),
                            currency.format(amount),
                            status
                    });
                }
            }

            applyFilter();
            updateSelectionInfo();
        } catch (SQLException ex) {
            showError("Gagal memuat data denda: " + ex.getMessage());
        }
    }

    private FineRow getSelectedRowData() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= rows.size()) return null;
        return rows.get(modelRow);
    }

    private void updateSelectionInfo() {
        FineRow selected = getSelectedRowData();
        if (selected == null) {
            lblInfo.setText("Total " + rows.size() + " data denda (termasuk denda berjalan). Pilih baris UNPAID untuk memproses.");
        } else if (selected.fineId() == null) {
            lblInfo.setText("<html>Terpilih: <b>" + selected.memberDisplay() + "</b> — \"" + selected.bookTitle()
                    + "\" (<i>Denda masih berjalan, proses pengembalian buku dahulu agar bisa dilunasi</i>).</html>");
        } else {
            lblInfo.setText("<html>Terpilih: <b>Denda #" + selected.fineId() + "</b> — "
                    + selected.memberDisplay() + " | \"" + selected.bookTitle()
                    + "\" | Status: <b>" + selected.status() + "</b></html>");
        }
    }

    private void markSelectedFinePaid() {
        FineRow selected = getSelectedRowData();
        if (selected == null) {
            showError("Pilih baris denda yang akan ditandai lunas.");
            return;
        }
        if (selected.fineId() == null) {
            showError("Denda ini masih berstatus BERJALAN karena buku \"" + selected.bookTitle() + "\" belum dikembalikan.\n"
                    + "Silakan proses pengembalian di menu Pengembalian terlebih dahulu agar denda tercatat resmi (UNPAID), lalu tandai lunas.");
            return;
        }
        if (!"UNPAID".equalsIgnoreCase(selected.status())) {
            showError("Denda #" + selected.fineId() + " sudah berstatus " + selected.status() + ".");
            return;
        }
        try {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Tandai denda #" + selected.fineId() + " (" + selected.memberDisplay() + " - \"" + selected.bookTitle() + "\") sebagai PAID?",
                    "Konfirmasi Pembayaran", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                fineService.markFineAsPaid(selected.fineId());
                loadFines();
                JOptionPane.showMessageDialog(this, "Status denda berhasil diperbarui menjadi PAID.");
            }
        } catch (Exception ex) {
            showError("Gagal memperbarui pembayaran: " + ex.getMessage());
        }
    }

    private void markSelectedFineWaived() {
        FineRow selected = getSelectedRowData();
        if (selected == null) {
            showError("Pilih baris denda yang akan dibebaskan.");
            return;
        }
        if (selected.fineId() == null) {
            showError("Denda ini masih berstatus BERJALAN karena buku \"" + selected.bookTitle() + "\" belum dikembalikan.\n"
                    + "Proses pengembalian buku terlebih dahulu agar denda tercatat resmi (UNPAID) sebelum dibebaskan.");
            return;
        }
        if (!"UNPAID".equalsIgnoreCase(selected.status())) {
            showError("Denda #" + selected.fineId() + " sudah berstatus " + selected.status() + ".");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bebaskan denda #" + selected.fineId() + " (" + selected.memberDisplay() + " - \"" + selected.bookTitle() + "\") menjadi WAIVED?",
                "Konfirmasi Pembebasan", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection c = DatabaseConnection.getConnection();
                 PreparedStatement ps = c.prepareStatement("UPDATE fines SET status = 'WAIVED', paid_at = NOW() WHERE id = ? AND status = 'UNPAID'")) {
                ps.setLong(1, selected.fineId());
                if (ps.executeUpdate() == 1) {
                    JOptionPane.showMessageDialog(this, "Denda berhasil dibebaskan (status WAIVED).");
                    loadFines();
                } else {
                    showError("Denda tidak ditemukan atau sudah diproses.");
                }
            } catch (Exception ex) {
                showError("Gagal membebaskan denda: " + ex.getMessage());
            }
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Denda Keterlambatan", JOptionPane.WARNING_MESSAGE);
    }
}
