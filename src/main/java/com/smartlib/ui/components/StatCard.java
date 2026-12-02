package com.smartlib.ui.components;

import com.smartlib.ui.Icons;
import com.smartlib.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;

/** Kartu ringkasan: lencana ikon bulat dan label di atas, angka besar di bawahnya. */
public class StatCard extends Theme.CardPanel {

    private final JLabel valueLabel = new JLabel("-");

    public StatCard(String title) {
        this(title, Theme.BLUE, Icons.Kind.REPORT);
    }

    public StatCard(String title, Color accent) {
        this(title, accent, Icons.Kind.REPORT);
    }

    public StatCard(String title, Color accent, Icons.Kind icon) {
        super(new BorderLayout(0, 10), 22);

        JPanel inner = new JPanel(new BorderLayout(0, 10));
        inner.setOpaque(false);
        inner.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 14));

        JLabel name = new JLabel(title);
        name.setFont(Theme.font(Font.PLAIN, 12.5f));
        name.setForeground(Theme.MUTED);

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        top.add(new Badge(icon, accent), BorderLayout.WEST);
        top.add(name, BorderLayout.CENTER);

        valueLabel.setFont(Theme.font(Font.BOLD, 30f));
        valueLabel.setForeground(Theme.NAVY_900);

        inner.add(top, BorderLayout.NORTH);
        inner.add(valueLabel, BorderLayout.CENTER);
        add(inner, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    /** Menandai angka dengan warna merah (mis. ada keterlambatan) atau mengembalikannya ke normal. */
    public void setHighlight(boolean on) {
        valueLabel.setForeground(on ? Theme.DANGER : Theme.NAVY_900);
    }

    /** Lencana bulat bergaya cekung dengan ikon berwarna aksen. */
    private static final class Badge extends JComponent {
        private final Icon icon;
        private final Color accent;

        Badge(Icons.Kind kind, Color accent) {
            this.accent = accent;
            this.icon = Icons.of(kind, 20, accent);
            setPreferredSize(new Dimension(42, 42));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int d = Math.min(getWidth(), getHeight()) - 2;
            g2.setPaint(new GradientPaint(0, 0, new Color(0xDDE5F3), d, d, new Color(0xF8FAFE)));
            g2.fill(new Ellipse2D.Double(1, 1, d, d));
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40));
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new Ellipse2D.Double(1.5, 1.5, d - 1, d - 1));
            icon.paintIcon(this, g2, (getWidth() - 20) / 2, (getHeight() - 20) / 2);
            g2.dispose();
        }
    }
}
