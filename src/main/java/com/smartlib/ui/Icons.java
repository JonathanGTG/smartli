package com.smartlib.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Kumpulan ikon vektor Java2D bergaya modern (koordinat 24x24, garis halus anti-aliased)
 * untuk sidebar, kartu statistik, dan tombol aksi SmartLib.
 */
public final class Icons {

    private Icons() { }

    public enum Kind {
        DASHBOARD,
        BOOK,
        HISTORY,
        QUEUE,
        COLLECTION,
        CATEGORY,
        USER,
        USERS,
        LOAN,
        RETURN,
        FINE,
        REPORT,
        SETTINGS,
        ACCOUNT,
        LOGOUT,
        REFRESH
    }

    /** Membuat objek Icon vektor dengan ukuran (px) dan warna tertentu. */
    public static Icon of(Kind kind, int size, Color color) {
        return new VectorIcon(kind, size, color);
    }

    private static final class VectorIcon implements Icon {
        private final Kind kind;
        private final int size;
        private final Color color;

        VectorIcon(Kind kind, int size, Color color) {
            this.kind = kind == null ? Kind.BOOK : kind;
            this.size = Math.max(8, size);
            this.color = color == null ? Color.BLACK : color;
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                double scale = size / 24.0;
                g2.scale(scale, scale);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                draw(g2, kind);
            } finally {
                g2.dispose();
            }
        }
    }

    private static void draw(Graphics2D g2, Kind kind) {
        switch (kind) {
            case DASHBOARD -> {
                g2.draw(new RoundRectangle2D.Double(3, 3, 7.5, 7.5, 2, 2));
                g2.draw(new RoundRectangle2D.Double(13.5, 3, 7.5, 7.5, 2, 2));
                g2.draw(new RoundRectangle2D.Double(3, 13.5, 7.5, 7.5, 2, 2));
                g2.draw(new RoundRectangle2D.Double(13.5, 13.5, 7.5, 7.5, 2, 2));
            }
            case BOOK -> {
                Path2D left = new Path2D.Double();
                left.moveTo(12, 6.5);
                left.curveTo(9.5, 4.8, 6, 4.5, 3, 5.5);
                left.lineTo(3, 18.5);
                left.curveTo(6, 17.5, 9.5, 17.8, 12, 19.5);
                g2.draw(left);

                Path2D right = new Path2D.Double();
                right.moveTo(12, 6.5);
                right.curveTo(14.5, 4.8, 18, 4.5, 21, 5.5);
                right.lineTo(21, 18.5);
                right.curveTo(18, 17.5, 14.5, 17.8, 12, 19.5);
                g2.draw(right);

                g2.draw(new Line2D.Double(12, 6.5, 12, 19.5));
            }
            case HISTORY -> {
                g2.draw(new Arc2D.Double(4, 4, 16, 16, -210, 290, Arc2D.OPEN));
                Path2D arrow = new Path2D.Double();
                arrow.moveTo(4, 4.5);
                arrow.lineTo(4, 9);
                arrow.lineTo(8.5, 9);
                g2.draw(arrow);
                g2.draw(new Line2D.Double(12, 8, 12, 12.5));
                g2.draw(new Line2D.Double(12, 12.5, 15.2, 14.2));
            }
            case QUEUE -> {
                g2.draw(new Ellipse2D.Double(3.5, 5.5, 2.2, 2.2));
                g2.draw(new Line2D.Double(9, 6.6, 20, 6.6));
                g2.draw(new Ellipse2D.Double(3.5, 11, 2.2, 2.2));
                g2.draw(new Line2D.Double(9, 12.1, 20, 12.1));
                g2.draw(new Ellipse2D.Double(3.5, 16.5, 2.2, 2.2));
                g2.draw(new Line2D.Double(9, 17.6, 16, 17.6));
            }
            case COLLECTION -> {
                g2.draw(new RoundRectangle2D.Double(4, 4, 4, 16, 1.2, 1.2));
                g2.draw(new RoundRectangle2D.Double(10, 4, 4, 16, 1.2, 1.2));
                Path2D tilted = new Path2D.Double();
                tilted.moveTo(15.5, 5.5);
                tilted.lineTo(18.8, 4.6);
                tilted.lineTo(21.2, 19.2);
                tilted.lineTo(17.9, 20.1);
                tilted.closePath();
                g2.draw(tilted);
            }
            case CATEGORY -> {
                Path2D folder = new Path2D.Double();
                folder.moveTo(3, 7);
                folder.lineTo(3, 18.5);
                folder.quadTo(3, 20, 4.5, 20);
                folder.lineTo(19.5, 20);
                folder.quadTo(21, 20, 21, 18.5);
                folder.lineTo(21, 9.5);
                folder.quadTo(21, 8, 19.5, 8);
                folder.lineTo(11.5, 8);
                folder.lineTo(9.5, 5.5);
                folder.lineTo(4.5, 5.5);
                folder.quadTo(3, 5.5, 3, 7);
                g2.draw(folder);
            }
            case USER -> {
                g2.draw(new Ellipse2D.Double(8.5, 4, 7, 7));
                Path2D body = new Path2D.Double();
                body.moveTo(4.5, 20);
                body.curveTo(4.5, 15.5, 7.8, 13.5, 12, 13.5);
                body.curveTo(16.2, 13.5, 19.5, 15.5, 19.5, 20);
                g2.draw(body);
            }
            case USERS -> {
                g2.draw(new Ellipse2D.Double(6, 5, 5.8, 5.8));
                Path2D b1 = new Path2D.Double();
                b1.moveTo(3, 19.5);
                b1.curveTo(3, 15.8, 5.6, 14, 8.9, 14);
                b1.curveTo(12.2, 14, 14.8, 15.8, 14.8, 19.5);
                g2.draw(b1);

                g2.draw(new Arc2D.Double(13.2, 5.8, 5, 5, -60, 180, Arc2D.OPEN));
                Path2D b2 = new Path2D.Double();
                b2.moveTo(16.2, 14.3);
                b2.curveTo(18.8, 14.6, 21, 16.2, 21, 19.5);
                g2.draw(b2);
            }
            case LOAN -> {
                g2.draw(new Line2D.Double(4, 8, 18.5, 8));
                Path2D a1 = new Path2D.Double();
                a1.moveTo(15, 4.5);
                a1.lineTo(19, 8);
                a1.lineTo(15, 11.5);
                g2.draw(a1);

                g2.draw(new Line2D.Double(20, 16, 5.5, 16));
                Path2D a2 = new Path2D.Double();
                a2.moveTo(9, 12.5);
                a2.lineTo(5, 16);
                a2.lineTo(9, 19.5);
                g2.draw(a2);
            }
            case RETURN -> {
                Path2D head = new Path2D.Double();
                head.moveTo(9, 6);
                head.lineTo(4.5, 10);
                head.lineTo(9, 14);
                g2.draw(head);

                Path2D curve = new Path2D.Double();
                curve.moveTo(5, 10);
                curve.lineTo(15, 10);
                curve.curveTo(18.5, 10, 20, 12, 20, 14.8);
                curve.curveTo(20, 17.5, 18, 19, 15, 19);
                curve.lineTo(10.5, 19);
                g2.draw(curve);
            }
            case FINE -> {
                g2.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                g2.draw(new Line2D.Double(12, 7, 12, 17));
                Path2D s = new Path2D.Double();
                s.moveTo(15, 9.5);
                s.curveTo(15, 8, 9.2, 8, 9.2, 10.2);
                s.curveTo(9.2, 12, 15, 12, 15, 14);
                s.curveTo(15, 16, 9, 16, 9, 14.5);
                g2.draw(s);
            }
            case REPORT -> {
                g2.draw(new Line2D.Double(3.5, 19.5, 20.5, 19.5));
                g2.draw(new RoundRectangle2D.Double(5.5, 12, 3, 7.5, 1, 1));
                g2.draw(new RoundRectangle2D.Double(10.5, 8, 3, 11.5, 1, 1));
                g2.draw(new RoundRectangle2D.Double(15.5, 4.5, 3, 15, 1, 1));
            }
            case SETTINGS -> {
                g2.draw(new Ellipse2D.Double(9, 9, 6, 6));
                g2.draw(new Ellipse2D.Double(5, 5, 14, 14));
                for (int deg = 0; deg < 360; deg += 45) {
                    double rad = Math.toRadians(deg);
                    double x1 = 12 + Math.cos(rad) * 7.2;
                    double y1 = 12 + Math.sin(rad) * 7.2;
                    double x2 = 12 + Math.cos(rad) * 9.5;
                    double y2 = 12 + Math.sin(rad) * 9.5;
                    g2.draw(new Line2D.Double(x1, y1, x2, y2));
                }
            }
            case ACCOUNT -> {
                g2.draw(new Ellipse2D.Double(3, 3, 18, 18));
                g2.draw(new Ellipse2D.Double(9.2, 7, 5.6, 5.6));
                Path2D shoulders = new Path2D.Double();
                shoulders.moveTo(6.8, 18.2);
                shoulders.curveTo(8, 15.2, 10, 14.5, 12, 14.5);
                shoulders.curveTo(14, 14.5, 16, 15.2, 17.2, 18.2);
                g2.draw(shoulders);
            }
            case LOGOUT -> {
                Path2D door = new Path2D.Double();
                door.moveTo(10, 4.5);
                door.lineTo(5.5, 4.5);
                door.quadTo(4, 4.5, 4, 6);
                door.lineTo(4, 18);
                door.quadTo(4, 19.5, 5.5, 19.5);
                door.lineTo(10, 19.5);
                g2.draw(door);

                g2.draw(new Line2D.Double(10, 12, 19.5, 12));
                Path2D arr = new Path2D.Double();
                arr.moveTo(16, 8.5);
                arr.lineTo(19.8, 12);
                arr.lineTo(16, 15.5);
                g2.draw(arr);
            }
            case REFRESH -> {
                g2.draw(new Arc2D.Double(4.5, 4.5, 15, 15, 40, 290, Arc2D.OPEN));
                Path2D arr = new Path2D.Double();
                arr.moveTo(16, 4.5);
                arr.lineTo(19.5, 6.2);
                arr.lineTo(17.6, 9.6);
                g2.draw(arr);
            }
        }
    }
}
