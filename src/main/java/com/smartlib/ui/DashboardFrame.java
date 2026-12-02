package com.smartlib.ui;

import com.smartlib.exception.DataAccessException;
import com.smartlib.model.Member;
import com.smartlib.model.Permission;
import com.smartlib.model.User;
import com.smartlib.service.AuthService;
import com.smartlib.service.MemberService;
import com.smartlib.service.ReportService;
import com.smartlib.service.ReportService.DashboardStats;
import com.smartlib.service.ReportService.MemberStats;
import com.smartlib.ui.components.ReportTablePanel;
import com.smartlib.ui.components.StatCard;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class DashboardFrame extends JFrame {

    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private final AuthService authService =
            AuthService.getInstance();

    private final ReportService reportService =
            ReportService.getInstance();

    private final User user;
    private final boolean showSummary;

    // Dashboard khusus Anggota (role tanpa VIEW_REPORTS tetapi punya VIEW_OWN_HISTORY)
    private final boolean showMemberSummary;
    private final Integer memberId;

    private final StatCard cardMyLoans =
            new StatCard("Pinjaman aktif", Theme.BLUE, Icons.Kind.LOAN);

    private final StatCard cardMyQueue =
            new StatCard("Antrean aktif", Theme.GOLD, Icons.Kind.QUEUE);

    private final StatCard cardMyReady =
            new StatCard("Buku siap diambil", Theme.SUCCESS, Icons.Kind.BOOK);

    private final StatCard cardMyFines =
            new StatCard("Denda belum dibayar", Theme.DANGER, Icons.Kind.FINE);

    private final ReportTablePanel myLoansTable =
            new ReportTablePanel(
                    "Pinjaman saya yang sedang berjalan",
                    new String[]{"Judul", "Jatuh tempo", "Status"}
            );

    // Statistik dashboard
    private final StatCard cardBooks =
            new StatCard("Judul koleksi", Theme.NAVY_700, Icons.Kind.COLLECTION);

    private final StatCard cardMembers =
            new StatCard("Anggota", Theme.BLUE, Icons.Kind.USERS);

    private final StatCard cardLoans =
            new StatCard("Pinjaman aktif", Theme.BLUE, Icons.Kind.LOAN);

    private final StatCard cardOverdue =
            new StatCard("Terlambat", Theme.DANGER, Icons.Kind.QUEUE);

    // Tabel peminjaman terlambat
    private final ReportTablePanel overdueTable =
            new ReportTablePanel(
                    "Peminjaman terlambat",
                    new String[]{
                            "Anggota",
                            "Judul",
                            "Jatuh tempo",
                            "Hari terlambat"
                    }
            );

    // Tabel buku paling sering dipinjam
    private final ReportTablePanel mostBorrowedTable =
            new ReportTablePanel(
                    "Paling sering dipinjam (5 teratas)",
                    new String[]{
                            "Judul",
                            "Jumlah pinjam"
                    }
            );

    private final JLabel lastLoaded = new JLabel(" ");

    private boolean errorShown;


    // =========================
    // CONSTRUCTOR
    // =========================

    public DashboardFrame(User user) {

        super("SmartLib - Dashboard " + user.getRole().getLabel());

        this.user = user;

        this.showSummary =
                user.hasPermission(Permission.VIEW_REPORTS);

        this.showMemberSummary =
                !showSummary && user.hasPermission(Permission.VIEW_OWN_HISTORY);

        this.memberId = showMemberSummary
                ? new MemberService().getMemberByUserId(user.getId())
                        .map(Member::getId).orElse(null)
                : null;

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setContentPane(buildContent());

        setSize(1200, 760);

        setMinimumSize(new Dimension(980, 640));

        setLocationRelativeTo(null);

        refresh();
    }


    // =========================
    // MAIN CONTENT
    // =========================

    private JPanel buildContent() {

        JPanel root = new JPanel(new BorderLayout());

        root.setBackground(Theme.BG);

        root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        root.add(buildSidebar(), BorderLayout.WEST);

        root.add(buildMainContent(), BorderLayout.CENTER);

        return root;
    }


    // =========================
    // SIDEBAR (panel navy melayang)
    // =========================

    private JPanel buildSidebar() {

        JPanel sidebar = new Theme.RaisedPanel(
                new BorderLayout(), Theme.NAVY_800, Theme.NAVY_950, 28
        );

        sidebar.setPreferredSize(new Dimension(262, 0));

        JPanel body = new JPanel(new BorderLayout(0, 8));

        body.setOpaque(false);

        body.setBorder(BorderFactory.createEmptyBorder(20, 14, 14, 14));

        body.add(buildBrand(), BorderLayout.NORTH);

        body.add(buildNavScroll(), BorderLayout.CENTER);

        body.add(buildSidebarFooter(), BorderLayout.SOUTH);

        sidebar.add(body, BorderLayout.CENTER);

        return sidebar;
    }


    private JPanel buildBrand() {

        JPanel row = new JPanel(new BorderLayout(12, 0));

        row.setOpaque(false);

        row.setBorder(BorderFactory.createEmptyBorder(0, 6, 14, 6));

        JPanel text = new JPanel();

        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        text.setOpaque(false);

        JLabel title = new JLabel("SmartLib");

        title.setFont(Theme.font(Font.BOLD, 21f));

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Library Management System");

        subtitle.setFont(Theme.font(Font.PLAIN, 11f));

        subtitle.setForeground(new Color(0x9FB2D3));

        text.add(Box.createVerticalGlue());

        text.add(title);

        text.add(subtitle);

        text.add(Box.createVerticalGlue());

        row.add(new LogoMark(), BorderLayout.WEST);

        row.add(text, BorderLayout.CENTER);

        return row;
    }


    private JScrollPane buildNavScroll() {

        JPanel list = new JPanel();

        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        list.setOpaque(false);

        addNav(list, Icons.Kind.DASHBOARD, "Dashboard",
                true, true, () -> refresh());

        addNav(list, Icons.Kind.BOOK, "Katalog Buku",
                user.hasPermission(Permission.VIEW_CATALOG),
                false, () -> new CatalogFrame().setVisible(true));

        addNav(list, Icons.Kind.HISTORY, "Riwayat & Denda Saya",
                user.hasPermission(Permission.VIEW_OWN_HISTORY),
                false, () -> new MemberHistoryFrame(user).setVisible(true));

        addNav(list, Icons.Kind.QUEUE, "Status Antrean Saya",
                user.hasPermission(Permission.REQUEST_QUEUE),
                false, () -> new MemberQueueFrame(user).setVisible(true));

        addNav(list, Icons.Kind.COLLECTION, "Kelola Koleksi",
                user.hasPermission(Permission.MANAGE_COLLECTION),
                false, () -> new BookManagementFrame().setVisible(true));

        addNav(list, Icons.Kind.CATEGORY, "Kategori & Penulis",
                user.hasPermission(Permission.MANAGE_COLLECTION),
                false, () -> new CategoryManagementFrame().setVisible(true));

        addNav(list, Icons.Kind.USER, "Kelola Anggota",
                user.hasPermission(Permission.MANAGE_MEMBERS),
                false, () -> new MemberManagementFrame().setVisible(true));

        addNav(list, Icons.Kind.LOAN, "Peminjaman",
                user.hasPermission(Permission.PROCESS_LOAN),
                false, () -> new LoanFrame().setVisible(true));

        addNav(list, Icons.Kind.RETURN, "Pengembalian",
                user.hasPermission(Permission.PROCESS_RETURN),
                false, () -> new ReturnFrame().setVisible(true));

        addNav(list, Icons.Kind.QUEUE, "Antrean Buku",
                user.hasPermission(Permission.PROCESS_LOAN),
                false, () -> new ReservationFrame().setVisible(true));

        addNav(list, Icons.Kind.FINE, "Denda Keterlambatan",
                user.hasPermission(Permission.PROCESS_RETURN),
                false, () -> new FineFrame().setVisible(true));

        addNav(list, Icons.Kind.REPORT, "Laporan",
                user.hasPermission(Permission.VIEW_REPORTS),
                false, () -> new ReportFrame(user).setVisible(true));

        addNav(list, Icons.Kind.USERS, "Kelola Pengguna",
                user.hasPermission(Permission.MANAGE_USERS),
                false, () -> new UserManagementFrame().setVisible(true));

        addNav(list, Icons.Kind.SETTINGS, "Aturan Perpustakaan",
                user.hasPermission(Permission.CHANGE_LOAN_RULES),
                false, () -> new PolicyManagementFrame().setVisible(true));

        addNav(list, Icons.Kind.ACCOUNT, "Akun Saya",
                user.hasPermission(Permission.VIEW_OWN_HISTORY),
                false, () -> new ManageAccountFrame().setVisible(true));

        JScrollPane scroll = new JScrollPane(
                list,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.setOpaque(false);

        scroll.getViewport().setOpaque(false);

        scroll.setBorder(null);

        scroll.setViewportBorder(null);

        scroll.getVerticalScrollBar().setUnitIncrement(16);

        return scroll;
    }


    private void addNav(
            JPanel list,
            Icons.Kind icon,
            String text,
            boolean allowed,
            boolean active,
            Runnable action
    ) {

        // Jika permission tidak tersedia, menu tidak ditampilkan
        if (!allowed) {
            return;
        }

        NavButton button = new NavButton(icon, text, active);

        button.addActionListener(e -> action.run());

        list.add(button);

        list.add(Box.createVerticalStrut(2));
    }


    private JPanel buildSidebarFooter() {

        JPanel footer = new JPanel();

        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));

        footer.setOpaque(false);

        footer.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        UserChip chip = new UserChip(
                user.getFullName(), user.getRole().getLabel()
        );

        chip.setAlignmentX(Component.LEFT_ALIGNMENT);

        NavButton logout = new NavButton(Icons.Kind.LOGOUT, "Keluar", false);

        logout.addActionListener(e -> doLogout());

        footer.add(chip);

        footer.add(Box.createVerticalStrut(6));

        footer.add(logout);

        return footer;
    }


    // Tombol menu sidebar: pil dengan ikon vektor, menggambar sendiri
    private static final class NavButton extends JButton {

        private final Icons.Kind kind;

        private final boolean active;

        NavButton(Icons.Kind kind, String text, boolean active) {

            super(text);

            this.kind = kind;

            this.active = active;

            setUI(new BasicButtonUI());

            setContentAreaFilled(false);

            setOpaque(false);

            setBorderPainted(false);

            setFocusPainted(false);

            setRolloverEnabled(true);

            setFont(Theme.font(Font.PLAIN, 13f));

            setHorizontalAlignment(SwingConstants.LEFT);

            setCursor(new Cursor(Cursor.HAND_CURSOR));

            setAlignmentX(Component.LEFT_ALIGNMENT);

            setPreferredSize(new Dimension(200, 38));

            setMinimumSize(new Dimension(100, 38));

            setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            int w = getWidth();

            int h = getHeight();

            boolean hover = getModel().isRollover();

            boolean pressed = getModel().isPressed();

            if (active) {

                g2.setPaint(new GradientPaint(
                        0, 0, new Color(0x2A5AA8), 0, h, Theme.NAVY_700
                ));

                g2.fillRoundRect(0, 0, w, h, 20, 20);

                g2.setColor(new Color(255, 255, 255, 50));

                g2.drawRoundRect(0, 0, w - 1, h - 1, 20, 20);

            } else if (pressed || hover) {

                g2.setColor(new Color(255, 255, 255, pressed ? 30 : 16));

                g2.fillRoundRect(0, 0, w, h, 20, 20);
            }

            Color fg = active || hover
                    ? Color.WHITE
                    : new Color(0xC9D7F0);

            Icons.of(kind, 18, fg).paintIcon(this, g2, 16, (h - 18) / 2);

            g2.setFont(active
                    ? Theme.font(Font.BOLD, 13f)
                    : Theme.font(Font.PLAIN, 13f));

            g2.setColor(fg);

            FontMetrics fm = g2.getFontMetrics();

            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();

            g2.drawString(getText(), 46, ty);

            g2.dispose();
        }
    }


    // Logo kecil di sidebar: kotak emas dengan ikon buku
    private static final class LogoMark extends JComponent {

        LogoMark() {
            setPreferredSize(new Dimension(42, 42));
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setPaint(new GradientPaint(
                    0, 0, new Color(0xFFD27A), 0, 42, Theme.GOLD
            ));

            g2.fillRoundRect(0, 0, 42, 42, 14, 14);

            Icons.of(Icons.Kind.BOOK, 24, Theme.NAVY_900)
                    .paintIcon(this, g2, 9, 9);

            g2.dispose();
        }
    }


    // Kartu pengguna di bawah sidebar: avatar inisial, nama, dan peran
    private static final class UserChip extends JComponent {

        private final String name;

        private final String role;

        UserChip(String name, String role) {

            this.name = name == null ? "" : name;

            this.role = role == null ? "" : role;

            setPreferredSize(new Dimension(200, 54));

            setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            int w = getWidth();

            int h = getHeight();

            g2.setColor(new Color(255, 255, 255, 20));

            g2.fillRoundRect(0, 0, w, h, 20, 20);

            // Avatar
            g2.setPaint(new GradientPaint(
                    0, 0, new Color(0xFFD27A), 0, h, Theme.GOLD
            ));

            g2.fillOval(10, (h - 34) / 2, 34, 34);

            String initial = name.isBlank()
                    ? "?"
                    : name.trim().substring(0, 1).toUpperCase();

            g2.setFont(Theme.font(Font.BOLD, 15f));

            g2.setColor(Theme.NAVY_900);

            FontMetrics fm = g2.getFontMetrics();

            g2.drawString(
                    initial,
                    10 + (34 - fm.stringWidth(initial)) / 2,
                    (h - 34) / 2 + (34 - fm.getHeight()) / 2 + fm.getAscent()
            );

            // Nama dan peran
            int tx = 54;

            int maxW = w - tx - 10;

            g2.setFont(Theme.font(Font.BOLD, 13f));

            g2.setColor(Color.WHITE);

            g2.drawString(ellipsis(name, g2.getFontMetrics(), maxW), tx, h / 2 - 3);

            g2.setFont(Theme.font(Font.PLAIN, 11f));

            g2.setColor(new Color(0xA9BBDD));

            g2.drawString(ellipsis(role, g2.getFontMetrics(), maxW), tx, h / 2 + 13);

            g2.dispose();
        }

        private static String ellipsis(String text, FontMetrics fm, int maxWidth) {

            if (fm.stringWidth(text) <= maxWidth) {
                return text;
            }

            String t = text;

            while (t.length() > 1 && fm.stringWidth(t + "...") > maxWidth) {
                t = t.substring(0, t.length() - 1);
            }

            return t + "...";
        }
    }


    // =========================
    // MAIN DASHBOARD
    // =========================

    private JPanel buildMainContent() {

        JPanel root = new JPanel(new BorderLayout(0, 4));

        root.setOpaque(false);

        root.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));

        root.add(buildHero(), BorderLayout.NORTH);


        // Jika user memiliki permission laporan
        if (showSummary) {

            JPanel data = new JPanel(new BorderLayout(0, 4));

            data.setOpaque(false);

            data.add(
                    statsRow(cardBooks, cardMembers, cardLoans, cardOverdue),
                    BorderLayout.NORTH
            );

            data.add(
                    twoColumns(overdueTable, mostBorrowedTable, 0.62),
                    BorderLayout.CENTER
            );

            root.add(data, BorderLayout.CENTER);

        } else if (showMemberSummary) {

            // Dashboard Anggota: ringkasan pribadi
            JPanel data = new JPanel(new BorderLayout(0, 4));

            data.setOpaque(false);

            data.add(
                    statsRow(cardMyLoans, cardMyQueue, cardMyReady, cardMyFines),
                    BorderLayout.NORTH
            );

            data.add(myLoansTable, BorderLayout.CENTER);

            root.add(data, BorderLayout.CENTER);

        } else {

            // Dashboard untuk user tanpa permission laporan
            Theme.CardPanel card = new Theme.CardPanel(new BorderLayout());

            JLabel hello = new JLabel(
                    "<html><div style='padding:14px;color:#14305E;'>"
                            + "<h2>Selamat datang di SmartLib!</h2>"
                            + "<p>Silakan pilih menu pada sidebar "
                            + "untuk mulai menggunakan sistem.</p>"
                            + "</div></html>"
            );

            hello.setVerticalAlignment(SwingConstants.TOP);

            card.add(hello, BorderLayout.CENTER);

            JPanel wrap = new JPanel(new BorderLayout());

            wrap.setOpaque(false);

            wrap.add(card, BorderLayout.NORTH);

            root.add(wrap, BorderLayout.CENTER);
        }

        return root;
    }


    // Kartu sambutan bergradasi navy dengan ilustrasi buku
    private JPanel buildHero() {

        Theme.HeroCard hero = new Theme.HeroCard(new BorderLayout(), 28);

        hero.setPreferredSize(new Dimension(0, 172));

        JPanel text = new JPanel();

        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        text.setOpaque(false);

        text.setBorder(BorderFactory.createEmptyBorder(22, 30, 18, 260));

        JLabel welcome = new JLabel(
                "Selamat datang, " + user.getFullName()
        );

        welcome.setFont(Theme.font(Font.BOLD, 26f));

        welcome.setForeground(Color.WHITE);

        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel(
                user.getRole().getLabel()
                        + "  |  Sistem Manajemen Perpustakaan SmartLib"
        );

        description.setFont(Theme.font(Font.PLAIN, 13f));

        description.setForeground(new Color(0xBFCDE8));

        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        text.add(Box.createVerticalGlue());

        text.add(welcome);

        text.add(Box.createVerticalStrut(6));

        text.add(description);

        text.add(Box.createVerticalStrut(16));

        if (showSummary || showMemberSummary) {

            JButton reload = UiKit.accentButton(
                    "Muat Ulang",
                    new Color(255, 255, 255, 46),
                    Icons.of(Icons.Kind.REFRESH, 16, Color.WHITE)
            );

            reload.addActionListener(e -> refresh());

            lastLoaded.setFont(Theme.font(Font.PLAIN, 12f));

            lastLoaded.setForeground(new Color(0xA9BBDD));

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));

            actions.setOpaque(false);

            actions.setAlignmentX(Component.LEFT_ALIGNMENT);

            actions.add(reload);

            actions.add(lastLoaded);

            text.add(actions);
        }

        text.add(Box.createVerticalGlue());

        hero.add(text, BorderLayout.CENTER);

        return hero;
    }


    private JPanel statsRow(StatCard... cards) {

        JPanel row = new JPanel(new GridLayout(1, cards.length, 0, 0));

        row.setOpaque(false);

        for (StatCard card : cards) {
            row.add(card);
        }

        return row;
    }


    private JPanel twoColumns(JComponent left, JComponent right, double leftWeight) {

        JPanel row = new JPanel(new GridBagLayout());

        row.setOpaque(false);

        GridBagConstraints gc = new GridBagConstraints();

        gc.fill = GridBagConstraints.BOTH;

        gc.weighty = 1;

        gc.gridy = 0;

        gc.gridx = 0;

        gc.weightx = leftWeight;

        row.add(left, gc);

        gc.gridx = 1;

        gc.weightx = 1 - leftWeight;

        row.add(right, gc);

        return row;
    }


    // =========================
    // REFRESH DATA DASHBOARD
    // =========================

    private void refresh() {

        if (showMemberSummary) {

            refreshMember();

            return;
        }

        if (!showSummary) {
            return;
        }

        errorShown = false;


        // Statistik
        new SwingWorker<DashboardStats, Void>() {

            @Override
            protected DashboardStats doInBackground() {

                return reportService.getDashboardStats();
            }


            @Override
            protected void done() {

                try {

                    DashboardStats s = get();

                    cardBooks.setValue(
                            String.valueOf(s.totalItems)
                    );

                    cardMembers.setValue(
                            String.valueOf(s.totalMembers)
                    );

                    cardLoans.setValue(
                            String.valueOf(s.activeLoans)
                    );

                    cardOverdue.setValue(
                            String.valueOf(s.overdueLoans)
                    );

                    cardOverdue.setHighlight(
                            s.overdueLoans > 0
                    );

                    lastLoaded.setText(
                            "Dimuat pukul "
                                    + LocalTime.now().format(TIME)
                    );

                } catch (Exception ex) {

                    handleError(ex);
                }
            }

        }.execute();


        // Data peminjaman terlambat
        new SwingWorker<List<Object[]>, Void>() {

            @Override
            protected List<Object[]> doInBackground() {

                return reportService.overdueLoans();
            }


            @Override
            protected void done() {

                try {

                    overdueTable.setData(get());

                } catch (Exception ex) {

                    handleError(ex);
                }
            }

        }.execute();


        // Buku paling sering dipinjam
        new SwingWorker<List<Object[]>, Void>() {

            @Override
            protected List<Object[]> doInBackground() {

                return reportService.mostBorrowedBooks(5);
            }


            @Override
            protected void done() {

                try {

                    mostBorrowedTable.setData(get());

                } catch (Exception ex) {

                    handleError(ex);
                }
            }

        }.execute();
    }


    // =========================
    // REFRESH DASHBOARD ANGGOTA
    // =========================

    private void refreshMember() {

        if (memberId == null) {

            lastLoaded.setText(
                    "Akun belum tertaut ke data anggota"
            );

            return;
        }

        errorShown = false;

        final int id = memberId;


        new SwingWorker<MemberStats, Void>() {

            @Override
            protected MemberStats doInBackground() {

                return reportService.getMemberStats(id);
            }


            @Override
            protected void done() {

                try {

                    MemberStats s = get();

                    cardMyLoans.setValue(
                            String.valueOf(s.activeLoans)
                    );

                    cardMyQueue.setValue(
                            String.valueOf(s.queued)
                    );

                    cardMyReady.setValue(
                            String.valueOf(s.readyToPickup)
                    );

                    cardMyFines.setValue(
                            NumberFormat.getCurrencyInstance(
                                    Locale.forLanguageTag("id-ID")
                            ).format(s.unpaidFines)
                    );

                    cardMyFines.setHighlight(
                            s.unpaidFines.signum() > 0
                    );

                    lastLoaded.setText(
                            "Dimuat pukul "
                                    + LocalTime.now().format(TIME)
                    );

                } catch (Exception ex) {

                    handleError(ex);
                }
            }

        }.execute();


        new SwingWorker<List<Object[]>, Void>() {

            @Override
            protected List<Object[]> doInBackground() {

                return reportService.memberActiveLoans(id);
            }


            @Override
            protected void done() {

                try {

                    myLoansTable.setData(get());

                } catch (Exception ex) {

                    handleError(ex);
                }
            }

        }.execute();
    }


    // =========================
    // LOGOUT
    // =========================

    private void doLogout() {

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Keluar dari SmartLib?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );


        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }


        authService.logout();

        dispose();

        new LoginFrame().setVisible(true);
    }


    // =========================
    // ERROR DATABASE
    // =========================

    private void handleError(Exception ex) {

        Throwable cause =
                (ex instanceof java.util.concurrent.ExecutionException)
                        ? ex.getCause()
                        : ex;


        if (cause instanceof DataAccessException
                && !errorShown) {

            errorShown = true;

            JOptionPane.showMessageDialog(
                    this,
                    "Tidak dapat terhubung ke database.\n"
                            + cause.getMessage(),
                    "Kesalahan database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

}