package com.cashierpro.ui;

import java.awt.*;
import java.time.*;
import java.time.format.*;
import javax.swing.*;
import javax.swing.border.*;
import com.cashierpro.model.*;

public class MainFrame extends JFrame {
    private static final String CARD_POS = "POS";
    private static final String CARD_PRODUCTS = "PRODUCTS";
    private static final String CARD_HISTORY = "HISTORY";

    private final PosPanel posPanel;
    private final ProductPanel productPanel;
    private final HistoryPanel historyPanel;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final JButton[] navButtons = new JButton[3];
    private volatile boolean clockRunning = true;

    public MainFrame(User currentUser) {
        setTitle(Theme.APP_NAME + " — " + currentUser.getDisplayLabel());
        setSize(1200, 740);
        setMinimumSize(new Dimension(1024, 640));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header Wrapper (Top Bar + Strip Aksen + Segmented Navigation Bar)
        JPanel northWrap = new JPanel(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.BRAND_PRIMARY);
        topBar.setBorder(new EmptyBorder(10, 18, 10, 18));

        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandBox.setOpaque(false);

        JLabel lblBrand = new JLabel(Theme.APP_NAME);
        lblBrand.setFont(Theme.FONT_TITLE);
        lblBrand.setForeground(Theme.SURFACE);

        JLabel lblRoleBadge = new JLabel(" " + currentUser.getRole().toUpperCase() + " ");
        lblRoleBadge.setFont(Theme.FONT_SMALL_BOLD);
        lblRoleBadge.setOpaque(true);
        lblRoleBadge.setBackground(currentUser.canManageProducts() ? Theme.ACCENT_AMBER : Theme.BRAND_ACCENT);
        lblRoleBadge.setForeground(currentUser.canManageProducts() ? Theme.TEXT_PRIMARY : Theme.SURFACE);
        lblRoleBadge.setBorder(new EmptyBorder(3, 8, 3, 8));

        brandBox.add(lblBrand);
        brandBox.add(lblRoleBadge);

        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        rightInfo.setOpaque(false);

        JLabel lblClock = new JLabel();
        lblClock.setFont(Theme.FONT_REGULAR);
        lblClock.setForeground(Theme.TEXT_ON_DARK);
        startClockThread(lblClock);

        JLabel lblUser = new JLabel("Shift: " + currentUser.getUsername());
        lblUser.setFont(Theme.FONT_BOLD);
        lblUser.setForeground(Theme.SURFACE);

        JButton btnLogout = Theme.createButton("Tutup Shift / Logout", Theme.BRAND_ACCENT);
        btnLogout.setBorder(new EmptyBorder(7, 14, 7, 14));
        btnLogout.addActionListener(e -> {
            clockRunning = false;
            dispose();
            new LoginFrame().setVisible(true);
        });

        rightInfo.add(lblClock);
        rightInfo.add(lblUser);
        rightInfo.add(btnLogout);

        topBar.add(brandBox, BorderLayout.WEST);
        topBar.add(rightInfo, BorderLayout.EAST);

        JPanel accentStrip = new JPanel();
        accentStrip.setBackground(Theme.BRAND_ACCENT);
        accentStrip.setPreferredSize(new Dimension(0, 3));

        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        navBar.setBackground(Theme.SURFACE);
        navBar.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
                new EmptyBorder(0, 14, 0, 14)
        ));

        navButtons[0] = createNavButton("Kasir (POS)", CARD_POS, 0);
        navButtons[1] = createNavButton("Menu & Stok", CARD_PRODUCTS, 1);
        navButtons[2] = createNavButton("Riwayat Transaksi", CARD_HISTORY, 2);
        for (JButton b : navButtons) navBar.add(b);

        northWrap.add(topBar, BorderLayout.NORTH);
        northWrap.add(accentStrip, BorderLayout.CENTER);
        northWrap.add(navBar, BorderLayout.SOUTH);
        add(northWrap, BorderLayout.NORTH);

        // Konten Panel
        posPanel = new PosPanel(this, currentUser.getUsername());
        productPanel = new ProductPanel(this, currentUser.canManageProducts());
        historyPanel = new HistoryPanel(this);

        contentPanel.setBackground(Theme.BG_CANVAS);
        contentPanel.add(posPanel, CARD_POS);
        contentPanel.add(productPanel, CARD_PRODUCTS);
        contentPanel.add(historyPanel, CARD_HISTORY);
        add(contentPanel, BorderLayout.CENTER);

        setActiveNav(0, CARD_POS);
    }

    private JButton createNavButton(String title, String cardName, int idx) {
        JButton btn = new JButton(title);
        btn.setFont(Theme.FONT_SUBTITLE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBackground(Theme.SURFACE);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> setActiveNav(idx, cardName));
        return btn;
    }

    private void setActiveNav(int activeIndex, String cardName) {
        for (int i = 0; i < navButtons.length; i++) {
            boolean active = (i == activeIndex);
            navButtons[i].setForeground(active ? Theme.BRAND_PRIMARY : Theme.TEXT_MUTED);
            navButtons[i].setBorder(new CompoundBorder(
                    new MatteBorder(0, 0, 3, 0, active ? Theme.BRAND_ACCENT : Theme.SURFACE),
                    new EmptyBorder(11, 18, 9, 18)
            ));
        }
        cardLayout.show(contentPanel, cardName);
    }

    // Multithreading: Thread terpisah untuk memperbarui jam secara real-time
    private void startClockThread(JLabel lblClock) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm:ss");
        Thread clockThread = new Thread(() -> {
            while (clockRunning) {
                String now = LocalDateTime.now().format(fmt);
                SwingUtilities.invokeLater(() -> lblClock.setText(now));
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "ClockThread");
        clockThread.setDaemon(true);
        clockThread.start();
    }

    public void refreshAllTabs() {
        posPanel.refreshProducts();
        productPanel.refreshTable();
        historyPanel.refreshTable();
    }
}