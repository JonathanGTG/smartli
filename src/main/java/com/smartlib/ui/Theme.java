package com.smartlib.ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Pusat tema tampilan SmartLib: soft-UI (neumorphism) bernuansa navy.
 * Semua warna, font, dan komponen visual bersama ada di sini. Hanya urusan tampilan.
 */
public final class Theme {

    private Theme() { }

    // ---------- Palet ----------
    public static final Color NAVY_950 = new Color(0x081428);
    public static final Color NAVY_900 = new Color(0x0D1F3F);
    public static final Color NAVY_800 = new Color(0x14305E);
    public static final Color NAVY_700 = new Color(0x1D4380);
    public static final Color BLUE     = new Color(0x2F6FDE);
    public static final Color SKY      = new Color(0xDCE7FA);
    public static final Color BG       = new Color(0xE6ECF6);   // kanvas lembut
    public static final Color CARD     = new Color(0xF4F7FC);   // permukaan kartu
    public static final Color TEXT     = new Color(0x14213D);
    public static final Color MUTED    = new Color(0x66768F);
    public static final Color LINE     = new Color(0xD8E0EE);
    public static final Color ROW_ALT  = new Color(0xEEF3FB);
    public static final Color GOLD     = new Color(0xF2B134);
    public static final Color DANGER   = new Color(0xC62828);
    public static final Color SUCCESS  = new Color(0x2E7D32);

    private static final Color SHADOW_DARK = new Color(88, 110, 160);

    private static String fontFamily = Font.SANS_SERIF;

    /** Dipanggil sekali dari Main sebelum jendela apa pun dibuat. */
    public static void install() {
        fontFamily = pickFont("Segoe UI", "Inter", "Roboto", "Helvetica Neue", "SF Pro Text");
        Font base = new Font(fontFamily, Font.PLAIN, 13);

        UIManager.put("nimbusBase", NAVY_800);
        UIManager.put("nimbusBlueGrey", new Color(0x8DA2C6));
        UIManager.put("control", BG);
        UIManager.put("nimbusLightBackground", Color.WHITE);
        UIManager.put("text", TEXT);
        UIManager.put("nimbusSelectionBackground", BLUE);
        UIManager.put("nimbusSelectedText", Color.WHITE);
        UIManager.put("nimbusFocus", BLUE);
        UIManager.put("nimbusInfoBlue", NAVY_700);
        UIManager.put("defaultFont", base);

        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    applyOverrides();
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // pakai tampilan bawaan Swing
        }
    }

    /** Nimbus menimpa sebagian key saat dipasang, jadi override diterapkan sesudahnya. */
    private static void applyOverrides() {
        UIManager.put("Table.alternateRowColor", ROW_ALT);
        UIManager.put("Table.showGrid", Boolean.FALSE);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));
        UIManager.put("OptionPane.background", BG);
        UIManager.put("Panel.background", BG);
        UIManager.put("ToolTip.background", NAVY_900);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("Button.contentMargins", new Insets(7, 16, 7, 16));
        UIManager.put("ScrollBarUI", "com.smartlib.ui.Theme$SoftScrollBarUI");
        UIManager.put("ScrollBar.width", 10);
    }

    private static String pickFont(String... names) {
        java.util.Set<String> have = new java.util.HashSet<>(java.util.Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String n : names) if (have.contains(n)) return n;
        return Font.SANS_SERIF;
    }

    public static Font font(int style, float size) {
        return new Font(fontFamily, style, 13).deriveFont(style, size);
    }

    // ---------- Gambar timbul (neumorphism) ----------

    /** Ruang di sekeliling kartu untuk bayangan: kiri/atas lebih tipis, kanan/bawah lebih tebal. */
    public static Insets shadowInsets() { return new Insets(7, 7, 11, 11); }

    /**
     * Menggambar bentuk timbul: bayangan gelap di kanan-bawah, sorotan terang di kiri-atas.
     * (x, y, w, h) adalah badan kartu itu sendiri.
     */
    static void paintShadows(Graphics2D g2, double x, double y, double w, double h, double arc) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int i = 6; i >= 1; i--) {
            g2.setColor(new Color(SHADOW_DARK.getRed(), SHADOW_DARK.getGreen(), SHADOW_DARK.getBlue(), 8));
            g2.fill(new RoundRectangle2D.Double(x - i + 3, y - i + 3, w + 2 * i, h + 2 * i, arc + 2 * i, arc + 2 * i));
        }
        for (int i = 4; i >= 1; i--) {
            g2.setColor(new Color(255, 255, 255, 44));
            g2.fill(new RoundRectangle2D.Double(x - i - 2, y - i - 2, w + 2 * i, h + 2 * i, arc + 2 * i, arc + 2 * i));
        }
    }

    /** Kartu terang bersudut membulat dengan bayangan lembut. */
    public static class CardPanel extends JPanel {
        private final int arc;

        public CardPanel(LayoutManager lm) { this(lm, 22); }

        public CardPanel(LayoutManager lm, int arc) {
            super(lm);
            this.arc = arc;
            setOpaque(false);
            Insets in = shadowInsets();
            setBorder(BorderFactory.createEmptyBorder(in.top, in.left, in.bottom, in.right));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Insets in = shadowInsets();
            double x = in.left, y = in.top;
            double w = getWidth() - in.left - in.right, h = getHeight() - in.top - in.bottom;
            paintShadows(g2, x, y, w, h, arc);
            g2.setColor(CARD);
            g2.fill(new RoundRectangle2D.Double(x, y, w, h, arc, arc));
            g2.setColor(new Color(255, 255, 255, 170));
            g2.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, w - 1, h - 1, arc, arc));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Panel gradasi (navy) bersudut membulat dengan bayangan; dipakai sidebar. */
    public static class RaisedPanel extends JPanel {
        private final Color top, bottom;
        private final int arc;

        public RaisedPanel(LayoutManager lm, Color top, Color bottom, int arc) {
            super(lm);
            this.top = top;
            this.bottom = bottom;
            this.arc = arc;
            setOpaque(false);
            Insets in = shadowInsets();
            setBorder(BorderFactory.createEmptyBorder(in.top, in.left, in.bottom, in.right));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Insets in = shadowInsets();
            double x = in.left, y = in.top;
            double w = getWidth() - in.left - in.right, h = getHeight() - in.top - in.bottom;
            paintShadows(g2, x, y, w, h, arc);
            g2.setPaint(new GradientPaint(0, (float) y, top, 0, (float) (y + h), bottom));
            g2.fill(new RoundRectangle2D.Double(x, y, w, h, arc, arc));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Kartu sambutan: gradasi navy, lingkaran dekoratif, dan ilustrasi tumpukan buku di kanan. */
    public static class HeroCard extends JPanel {
        private final int arc;

        public HeroCard(LayoutManager lm, int arc) {
            super(lm);
            this.arc = arc;
            setOpaque(false);
            Insets in = shadowInsets();
            setBorder(BorderFactory.createEmptyBorder(in.top, in.left, in.bottom, in.right));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Insets in = shadowInsets();
            double x = in.left, y = in.top;
            double w = getWidth() - in.left - in.right, h = getHeight() - in.top - in.bottom;
            paintShadows(g2, x, y, w, h, arc);

            Shape card = new RoundRectangle2D.Double(x, y, w, h, arc, arc);
            g2.setPaint(new GradientPaint((float) x, (float) y, NAVY_700, (float) (x + w), (float) (y + h), NAVY_950));
            g2.fill(card);

            Shape oldClip = g2.getClip();
            g2.clip(card);
            g2.setColor(new Color(255, 255, 255, 14));
            g2.fill(new Ellipse2D.Double(x + w * 0.52, y - h * 0.9, h * 1.9, h * 1.9));
            g2.setColor(new Color(255, 255, 255, 10));
            g2.fill(new Ellipse2D.Double(x + w * 0.74, y + h * 0.30, h * 1.1, h * 1.1));
            g2.setColor(new Color(GOLD.getRed(), GOLD.getGreen(), GOLD.getBlue(), 34));
            g2.fill(new Ellipse2D.Double(x - h * 0.3, y + h * 0.7, h * 0.8, h * 0.8));
            paintBooks(g2, x + w - 250, y + h - 20, Math.min(h - 28, 130));
            g2.setClip(oldClip);

            g2.dispose();
            super.paintComponent(g);
        }

        /** Tumpukan tiga buku bergaya datar; (x, baseY) = sudut kiri-bawah. */
        private void paintBooks(Graphics2D g2, double x, double baseY, double maxH) {
            double unit = Math.max(26, maxH / 3.4);
            Color[] cols = {new Color(255, 255, 255, 60), new Color(GOLD.getRed(), GOLD.getGreen(), GOLD.getBlue(), 210),
                    new Color(BLUE.getRed(), BLUE.getGreen(), BLUE.getBlue(), 220)};
            double[] widths = {unit * 4.2, unit * 3.4, unit * 3.8};
            double[] offs = {0, unit * 0.5, unit * 0.2};
            double yy = baseY;
            for (int i = 0; i < 3; i++) {
                yy -= unit * 0.9;
                g2.setColor(cols[i]);
                g2.fill(new RoundRectangle2D.Double(x + offs[i], yy, widths[i], unit * 0.82, 10, 10));
                g2.setColor(new Color(255, 255, 255, 80));
                g2.fill(new RoundRectangle2D.Double(x + offs[i] + 14, yy + unit * 0.34, widths[i] * 0.45, 4, 4, 4));
            }
            g2.setColor(new Color(255, 255, 255, 70));
            g2.fill(new RoundRectangle2D.Double(x - 18, baseY, unit * 4.8, 3, 3, 3));
        }
    }

    /** Panel berlatar gradasi navy dengan lingkaran dekoratif tipis (Login/Registrasi). */
    public static class HeroPanel extends JPanel {
        private final Color from, to;
        private final boolean decor;

        public HeroPanel(Color from, Color to, boolean decor) {
            this.from = from;
            this.to = to;
            this.decor = decor;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, from, w, h, to));
            g2.fillRect(0, 0, w, h);
            if (decor) {
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fill(new Ellipse2D.Double(w * 0.55, -h * 0.55, h * 1.3, h * 1.3));
                g2.setColor(new Color(255, 255, 255, 10));
                g2.fill(new Ellipse2D.Double(w * 0.78, h * 0.25, h * 1.0, h * 1.0));
                g2.setColor(new Color(GOLD.getRed(), GOLD.getGreen(), GOLD.getBlue(), 40));
                g2.fill(new Ellipse2D.Double(-h * 0.35, h * 0.7, h * 0.7, h * 0.7));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---------- Kolom isian ----------

    /** Border kolom isian bergaya cekung (inset); berubah navy-biru saat fokus. */
    public static class FieldBorder extends AbstractBorder {
        private final JComponent owner;

        public FieldBorder(JComponent owner) { this.owner = owner; }

        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean focus = owner.hasFocus();
            if (focus) {
                g2.setColor(BLUE);
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Double(x + 1, y + 1, w - 2.5, h - 2.5, 12, 12));
            } else {
                g2.setColor(new Color(0xC5CFE2));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, w - 1.5, h - 1.5, 12, 12));
                g2.setColor(new Color(0xAEBBD3));
                g2.draw(new RoundRectangle2D.Double(x + 1.5, y + 1.5, w - 3.5, h - 3.5, 10, 10));
            }
            g2.dispose();
        }

        @Override public Insets getBorderInsets(Component c) { return new Insets(8, 13, 8, 13); }
    }

    /** Menata JTextField / JPasswordField supaya konsisten dengan tema. */
    public static void styleField(JTextField f) {
        f.setFont(font(Font.PLAIN, 14));
        f.setBorder(new FieldBorder(f));
        f.setOpaque(true);
        f.setBackground(new Color(0xF8FAFE));
        f.setForeground(TEXT);
        f.setCaretColor(NAVY_700);
        if (f.getClientProperty("smartlib.styled") == null) {
            f.putClientProperty("smartlib.styled", Boolean.TRUE);
            f.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override public void focusGained(java.awt.event.FocusEvent e) { f.repaint(); }
                @Override public void focusLost(java.awt.event.FocusEvent e) { f.repaint(); }
            });
        }
    }

    // ---------- Tabel ----------

    /** Tabel gaya soft-UI: header biru muda, baris lapang, status berbentuk pil. */
    public static void styleTable(JTable t) {
        t.setRowHeight(36);
        t.setShowGrid(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(0xE3E9F4));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(SKY);
        t.setSelectionForeground(NAVY_900);
        t.setFillsViewportHeight(true);
        t.setBackground(Color.WHITE);
        t.setFont(font(Font.PLAIN, 13));
        t.setDefaultRenderer(Object.class, new CellRenderer());

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 38));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
                l.setOpaque(true);
                l.setBackground(new Color(0xE3EAF7));
                l.setForeground(NAVY_800);
                l.setFont(font(Font.BOLD, 12));
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xC9D5EA)),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                javax.swing.table.TableCellRenderer cr = table.getColumnModel().getColumn(column).getCellRenderer();
                boolean right = cr instanceof DefaultTableCellRenderer
                        && ((DefaultTableCellRenderer) cr).getHorizontalAlignment() == SwingConstants.RIGHT;
                l.setHorizontalAlignment(right ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return l;
            }
        });
    }

    /** Renderer kolom angka: rata kanan, tetap berzebra dan konsisten dengan sel lain. */
    public static DefaultTableCellRenderer numberRenderer() {
        return new CellRenderer(SwingConstants.RIGHT);
    }

    /** Lebar kolom disesuaikan dengan isi supaya judul dan data tidak terpotong "...". */
    public static void fitColumns(JTable t) {
        if (t.getColumnCount() == 0) return;
        FontMetrics hm = t.getTableHeader().getFontMetrics(font(Font.BOLD, 12));
        FontMetrics cm = t.getFontMetrics(t.getFont());
        int rows = Math.min(t.getRowCount(), 60);
        for (int c = 0; c < t.getColumnCount(); c++) {
            int width = hm.stringWidth(String.valueOf(t.getColumnName(c))) + 34;
            for (int r = 0; r < rows; r++) {
                Object v = t.getValueAt(r, c);
                if (v != null) width = Math.max(width, cm.stringWidth(v.toString()) + 34);
            }
            TableColumn col = t.getColumnModel().getColumn(c);
            col.setMinWidth(Math.min(width, 90));
            col.setPreferredWidth(Math.min(width, 380));
        }
    }

    /** Sel tabel: padding rapi, dan kolom bernama "Status" digambar sebagai pil berwarna. */
    private static final class CellRenderer extends DefaultTableCellRenderer {
        private Color pill;
        private final int fixedAlign;

        CellRenderer() { this(-1); }

        CellRenderer(int fixedAlign) {
            this.fixedAlign = fixedAlign;
            if (fixedAlign >= 0) setHorizontalAlignment(fixedAlign);
        }

        @Override public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            if (!isSelected) setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
            pill = null;
            String col = table.getColumnName(column).toLowerCase();
            if (value != null && col.contains("status")) {
                pill = toneFor(value.toString());
                setOpaque(false);
                setHorizontalAlignment(SwingConstants.CENTER);
                setForeground(pill == null ? TEXT : pill.darker().darker());
                setFont(font(Font.BOLD, 11.5f));
            } else {
                setOpaque(true);
                if (fixedAlign < 0 && getHorizontalAlignment() == SwingConstants.CENTER) {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                setFont(table.getFont());
                if (!isSelected) setForeground(TEXT);
            }
            return this;
        }

        @Override protected void paintComponent(Graphics g) {
            if (pill != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                FontMetrics fm = g2.getFontMetrics(getFont());
                int tw = Math.min(fm.stringWidth(getText()) + 24, getWidth() - 8);
                int th = 22;
                int px = (getWidth() - tw) / 2, py = (getHeight() - th) / 2;
                g2.setColor(new Color(pill.getRed(), pill.getGreen(), pill.getBlue(), 38));
                g2.fillRoundRect(px, py, tw, th, th, th);
                g2.dispose();
            }
            super.paintComponent(g);   // bila pil: non-opaque, hanya menggambar teks
        }

        private static Color toneFor(String raw) {
            String s = raw.toLowerCase();
            if (containsAny(s, "nonaktif", "tidak", "terlambat", "overdue", "unpaid", "belum", "hilang", "lost",
                    "expired", "kedaluwarsa", "cancel", "batal", "inactive")) return DANGER;
            if (containsAny(s, "waiting", "menunggu", "offered", "ditawarkan", "reserved", "dicadangkan", "dipinjam",
                    "borrowed", "rusak", "damaged", "draft", "pending")) return new Color(0xD08A00);
            if (containsAny(s, "tersedia", "available", "aktif", "active", "paid", "lunas", "returned",
                    "dikembalikan", "selesai", "completed", "waived", "dibebaskan", "siap", "tepat")) return SUCCESS;
            return new Color(0x50617F);
        }

        private static boolean containsAny(String s, String... keys) {
            for (String k : keys) if (s.contains(k)) return true;
            return false;
        }
    }

    // ---------- Scroll ----------

    /** Scroll pane tanpa bingkai bawaan, dengan garis tipis. */
    public static JScrollPane scroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createLineBorder(LINE));
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    /** Scrollbar tipis berujung bulat tanpa tombol panah; dipasang global lewat UIManager. */
    public static class SoftScrollBarUI extends BasicScrollBarUI {

        public static javax.swing.plaf.ComponentUI createUI(JComponent c) { return new SoftScrollBarUI(); }

        @Override protected JButton createDecreaseButton(int orientation) { return zero(); }
        @Override protected JButton createIncreaseButton(int orientation) { return zero(); }

        private static JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override public Dimension getPreferredSize(JComponent c) { return new Dimension(10, 10); }

        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { /* transparan */ }

        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int alpha = isThumbRollover() || isDragging ? 190 : 120;
            g2.setColor(new Color(0x5C73A0 & 0xFFFFFF | (alpha << 24), true));
            g2.fillRoundRect(r.x + 2, r.y + 2, Math.max(4, r.width - 4), Math.max(4, r.height - 4), 8, 8);
            g2.dispose();
        }
    }
}
