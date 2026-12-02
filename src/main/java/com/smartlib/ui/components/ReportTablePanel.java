package com.smartlib.ui.components;

import com.smartlib.ui.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Panel siap pakai yang membungkus JTable di dalam JScrollPane dengan judul.
 * Dipakai di DashboardFrame dan ReportFrame.
 */
public class ReportTablePanel extends Theme.CardPanel {

    private final DefaultTableModel model;
    private final JTable table;

    public ReportTablePanel(String title, String[] columns) {
        super(new BorderLayout(0, 0), 22);
        JLabel heading = new JLabel(title);
        heading.setFont(Theme.font(Font.BOLD, 15f));
        heading.setForeground(Theme.NAVY_800);
        heading.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));

        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        Theme.styleTable(table);

        // Rata kanan untuk kolom angka (kolom terakhir)
        if (columns.length > 1) {
            table.getColumnModel().getColumn(columns.length - 1).setCellRenderer(Theme.numberRenderer());
        }

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);

        JPanel inner = new JPanel(new BorderLayout());
        inner.setOpaque(false);
        inner.setBorder(BorderFactory.createEmptyBorder(0, 4, 6, 4));
        inner.add(heading, BorderLayout.NORTH);
        inner.add(sp, BorderLayout.CENTER);
        add(inner, BorderLayout.CENTER);
    }

    /** Mengganti seluruh isi tabel dengan data baru. */
    public void setData(java.util.List<Object[]> rows) {
        model.setRowCount(0);
        rows.forEach(model::addRow);
        Theme.fitColumns(table);
    }

    /** Menambah satu baris. */
    public void addRow(Object[] row) {
        model.addRow(row);
    }

    /** Menghapus semua baris. */
    public void clearRows() {
        model.setRowCount(0);
    }

    public JTable getTable() { return table; }

    public DefaultTableModel getModel() { return model; }
}
