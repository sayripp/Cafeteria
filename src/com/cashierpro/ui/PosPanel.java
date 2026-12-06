package com.cashierpro.ui;

import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.function.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import com.cashierpro.data.*;
import com.cashierpro.model.*;

public class PosPanel extends JPanel {
    private static final String SEARCH_HINT = "Cari menu atau ketik kode (F2)...";
    private static final int ORDER_PANEL_WIDTH = 390;

    private final MainFrame mainFrame;
    private final String cashierName;
    private final StoreData store = StoreData.getInstance();

    // Satu-satunya sumber data pesanan (qty). Kartu dan baris hanya membaca dari sini.
    private final CartModel cart = new CartModel();

    // Katalog (kiri)
    private PlaceholderTextField txtSearch;
    private String selectedCategory = "Semua";
    private JPanel categoryBar;
    private JLabel lblCount;
    private JLabel lblEmptyCatalog;
    private CardLayout catalogLayout;
    private JPanel catalogCards;
    private MenuGridPanel grid;
    private ArrayList<Product> visibleProducts = new ArrayList<>();

    // Pesanan (kanan)
    private JLabel lblCartCount;
    private JPanel listPanel;
    private CardLayout orderLayout;
    private JPanel orderCards;
    private JPanel noticeWrap;
    private JLabel lblNotice;
    private javax.swing.Timer noticeTimer;
    private JPanel orderPanel;

    private JLabel lblSubtotal;
    private JTextField txtDiscount;
    private JTextField txtTax;
    private JLabel lblDisplayTotal;
    private JLabel lblDisplayItems;
    private JButton btnPay;
    private double currentTotal = 0;

    public PosPanel(MainFrame mainFrame, String cashierName) {
        this.mainFrame = mainFrame;
        this.cashierName = cashierName;
        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(12, 14, 12, 14));

        // Katalog menu di CENTER (fleksibel), pesanan di EAST (lebar tetap)
        add(buildCatalogPanel(), BorderLayout.CENTER);
        add(buildOrderPanel(), BorderLayout.EAST);

        // Observer: PosPanel mendengarkan CartModel dan menyegarkan kartu, baris, dan total
        cart.addListener(new CartListener() {
            @Override
            public void cartChanged() {
                onCartChanged();
            }
        });

        setupKeyboardShortcuts();
        refreshProducts();
        onCartChanged();
    }

    // ---------------------------------------------------------------- Keyboard

    private void setupKeyboardShortcuts() {
        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "focusSearch");
        am.put("focusSearch", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtSearch.requestFocusInWindow();
                txtSearch.selectAll();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F4, 0), "clearOrder");
        am.put("clearOrder", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmClear();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F8, 0), "pay");
        am.put("pay", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openPayment();
            }
        });

        // Esc di kolom pencarian = kosongkan teks
        txtSearch.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clearSearch");
        txtSearch.getActionMap().put("clearSearch", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtSearch.setText("");
            }
        });
    }

    // ---------------------------------------------------------------- Katalog (kiri)

    private JPanel buildCatalogPanel() {
        JPanel panel = Theme.createCard();
        panel.setLayout(new BorderLayout(0, 10));

        txtSearch = new PlaceholderTextField(SEARCH_HINT);
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshProducts(); }
            public void removeUpdate(DocumentEvent e) { refreshProducts(); }
            public void changedUpdate(DocumentEvent e) { refreshProducts(); }
        });
        txtSearch.addActionListener(e -> handleQuickAddEnter());

        categoryBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        categoryBar.setBackground(Theme.SURFACE);

        lblCount = new JLabel(" ");
        lblCount.setFont(Theme.FONT_SMALL);
        lblCount.setForeground(Theme.TEXT_MUTED);

        JPanel sub = new JPanel(new BorderLayout(0, 6));
        sub.setBackground(Theme.SURFACE);
        sub.add(categoryBar, BorderLayout.NORTH);
        sub.add(lblCount, BorderLayout.SOUTH);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setBackground(Theme.SURFACE);
        top.add(txtSearch, BorderLayout.NORTH);
        top.add(sub, BorderLayout.CENTER);
        panel.add(top, BorderLayout.NORTH);

        // Grid kartu di dalam JScrollPane (scroll vertikal saja)
        grid = new MenuGridPanel(cart, msg -> showNotice(msg), () -> txtSearch.requestFocusInWindow());
        JScrollPane scroll = new JScrollPane(grid,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.SURFACE);

        // Empty state pencarian
        lblEmptyCatalog = new JLabel("", SwingConstants.CENTER);
        lblEmptyCatalog.setFont(Theme.FONT_SUBTITLE);
        lblEmptyCatalog.setForeground(Theme.TEXT_MUTED);
        JPanel emptyPanel = new JPanel(new BorderLayout());
        emptyPanel.setBackground(Theme.SURFACE);
        emptyPanel.add(lblEmptyCatalog, BorderLayout.CENTER);

        catalogLayout = new CardLayout();
        catalogCards = new JPanel(catalogLayout);
        catalogCards.setBackground(Theme.SURFACE);
        catalogCards.add(scroll, "grid");
        catalogCards.add(emptyPanel, "empty");
        panel.add(catalogCards, BorderLayout.CENTER);
        return panel;
    }

    private void rebuildCategoryPills() {
        categoryBar.removeAll();
        LinkedHashSet<String> cats = new LinkedHashSet<>();
        cats.add("Semua");
        for (Product p : store.getProducts()) {
            if (p.getCategory() != null && !p.getCategory().trim().isEmpty()) {
                cats.add(p.getCategory().trim());
            }
        }
        // Kategori yang sudah tidak ada (menu dihapus) kembali ke "Semua"
        boolean found = false;
        for (String cat : cats) {
            if (cat.equalsIgnoreCase(selectedCategory)) found = true;
        }
        if (!found) selectedCategory = "Semua";

        for (String cat : cats) {
            boolean active = cat.equalsIgnoreCase(selectedCategory);
            JButton pill = active
                    ? Theme.createButton(cat, Theme.BRAND_PRIMARY)
                    : Theme.createOutlineButton(cat, Theme.TEXT_PRIMARY);
            pill.setFont(Theme.FONT_SMALL_BOLD);
            pill.setBorder(active
                    ? new EmptyBorder(5, 12, 5, 12)
                    : new CompoundBorder(new LineBorder(Theme.INPUT_BORDER, 1, true), new EmptyBorder(4, 11, 4, 11)));
            pill.addActionListener(e -> {
                selectedCategory = cat;
                refreshProducts();
                txtSearch.requestFocusInWindow();
            });
            categoryBar.add(pill);
        }
        categoryBar.revalidate();
        categoryBar.repaint();
    }

    // Enter di pencarian: kode persis cocok, atau hasil filter tinggal satu menu
    private void handleQuickAddEnter() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty()) return;

        Product target = store.findProductByCode(kw);
        if (target == null && visibleProducts.size() == 1) {
            target = visibleProducts.get(0);
        }
        if (target == null) return;

        addToCart(target);
        txtSearch.setText("");
    }

    private void addToCart(Product p) {
        if (!cart.add(p)) showNotice(MenuCard.stockMessage(p));
    }

    // Dipanggil MainFrame.refreshAllTabs() dan setiap filter/pencarian berubah
    public void refreshProducts() {
        if (grid == null) return;
        rebuildCategoryPills();

        String raw = txtSearch.getText().trim();
        String kw = raw.toLowerCase();

        ArrayList<Product> visible = new ArrayList<>();
        for (Product p : store.getProducts()) {
            boolean matchKw = kw.isEmpty()
                    || p.getName().toLowerCase().contains(kw)
                    || p.getCode().toLowerCase().contains(kw);
            boolean matchCat = "Semua".equalsIgnoreCase(selectedCategory)
                    || p.getCategory().equalsIgnoreCase(selectedCategory);
            if (matchKw && matchCat) visible.add(p);
        }
        visibleProducts = visible;
        grid.setProducts(visible);
        grid.refreshQuantities();

        lblCount.setText("Menampilkan " + visible.size() + " dari " + store.getProducts().size() + " menu");
        if (visible.isEmpty()) {
            lblEmptyCatalog.setText(raw.isEmpty()
                    ? "Belum ada menu di kategori ini"
                    : "Menu \"" + raw + "\" tidak ditemukan");
            catalogLayout.show(catalogCards, "empty");
        } else {
            catalogLayout.show(catalogCards, "grid");
        }
    }

    // ---------------------------------------------------------------- Pesanan (kanan)

    private JPanel buildOrderPanel() {
        orderPanel = Theme.createCard();
        orderPanel.setLayout(new BorderLayout(0, 8));
        orderPanel.setPreferredSize(new Dimension(ORDER_PANEL_WIDTH, 0));

        // 1. Header + strip notifikasi
        JLabel lblTitle = new JLabel("Pesanan");
        lblTitle.setFont(Theme.FONT_HEADER);
        lblTitle.setForeground(Theme.TEXT_PRIMARY);

        lblCartCount = new JLabel("0 item");
        lblCartCount.setFont(Theme.FONT_SMALL_BOLD);
        lblCartCount.setForeground(Theme.BRAND_PRIMARY);
        lblCartCount.setOpaque(true);
        lblCartCount.setBackground(Theme.TABLE_SELECT);
        lblCartCount.setBorder(new EmptyBorder(3, 8, 3, 8));

        JPanel titleBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleBox.setOpaque(false);
        titleBox.add(lblTitle);
        titleBox.add(lblCartCount);

        JButton btnClearText = new JButton("Kosongkan");
        btnClearText.setFont(Theme.FONT_SMALL_BOLD);
        btnClearText.setForeground(Theme.DANGER);
        btnClearText.setContentAreaFilled(false);
        btnClearText.setBorderPainted(false);
        btnClearText.setFocusPainted(false);
        btnClearText.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClearText.addActionListener(e -> confirmClear());

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titleBox, BorderLayout.WEST);
        header.add(btnClearText, BorderLayout.EAST);

        // Strip notifikasi inline (non-blocking), hilang otomatis dengan javax.swing.Timer
        lblNotice = new JLabel(" ");
        lblNotice.setFont(Theme.FONT_SMALL_BOLD);
        lblNotice.setForeground(Theme.DANGER);
        lblNotice.setOpaque(true);
        lblNotice.setBackground(Theme.NOTICE_BG);
        lblNotice.setBorder(new EmptyBorder(7, 10, 7, 10));
        noticeWrap = new JPanel(new BorderLayout());
        noticeWrap.setOpaque(false);
        noticeWrap.setBorder(new EmptyBorder(8, 0, 0, 0));
        noticeWrap.add(lblNotice, BorderLayout.CENTER);
        noticeWrap.setVisible(false);
        noticeTimer = new javax.swing.Timer(2500, e -> {
            noticeWrap.setVisible(false);
            orderPanel.revalidate();
            orderPanel.repaint();
        });
        noticeTimer.setRepeats(false);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(header, BorderLayout.NORTH);
        north.add(noticeWrap, BorderLayout.SOUTH);
        orderPanel.add(north, BorderLayout.NORTH);

        // 2. Daftar baris pesanan + 3. empty state
        listPanel = new ScrollList();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Theme.SURFACE);
        JScrollPane listScroll = new JScrollPane(listPanel,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        listScroll.setBorder(new MatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR));
        listScroll.getViewport().setBackground(Theme.SURFACE);

        JLabel lblEmpty1 = new JLabel("Belum ada pesanan", SwingConstants.CENTER);
        lblEmpty1.setFont(Theme.FONT_SUBTITLE);
        lblEmpty1.setForeground(Theme.TEXT_MUTED);
        JLabel lblEmpty2 = new JLabel("Klik menu di kiri untuk menambahkan", SwingConstants.CENTER);
        lblEmpty2.setFont(Theme.FONT_SMALL);
        lblEmpty2.setForeground(Theme.TEXT_MUTED);
        JPanel emptyPanel = new JPanel(new GridBagLayout());
        emptyPanel.setBackground(Theme.SURFACE);
        emptyPanel.setBorder(new MatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR));
        GridBagConstraints eg = new GridBagConstraints();
        eg.gridx = 0;
        eg.gridy = 0;
        eg.insets = new Insets(0, 0, 4, 0);
        emptyPanel.add(lblEmpty1, eg);
        eg.gridy = 1;
        eg.insets = new Insets(0, 0, 0, 0);
        emptyPanel.add(lblEmpty2, eg);

        orderLayout = new CardLayout();
        orderCards = new JPanel(orderLayout);
        orderCards.setBackground(Theme.SURFACE);
        orderCards.add(listScroll, "list");
        orderCards.add(emptyPanel, "empty");
        orderPanel.add(orderCards, BorderLayout.CENTER);

        orderPanel.add(buildSummaryPanel(), BorderLayout.SOUTH);
        return orderPanel;
    }

    // 5 dan 6. Ringkasan (subtotal, diskon, PPN), bar total, dan tombol Batal / Bayar
    private JPanel buildSummaryPanel() {
        JPanel summary = new JPanel(new GridBagLayout());
        summary.setBackground(Theme.SURFACE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 8, 0);

        // Subtotal
        JLabel lblSubCap = new JLabel("Subtotal");
        lblSubCap.setFont(Theme.FONT_REGULAR);
        lblSubCap.setForeground(Theme.TEXT_MUTED);
        lblSubtotal = new JLabel("Rp 0", SwingConstants.RIGHT);
        lblSubtotal.setFont(Theme.FONT_BOLD);
        lblSubtotal.setForeground(Theme.TEXT_PRIMARY);
        JPanel subRow = new JPanel(new BorderLayout());
        subRow.setOpaque(false);
        subRow.add(lblSubCap, BorderLayout.WEST);
        subRow.add(lblSubtotal, BorderLayout.EAST);
        gbc.gridy = 0;
        summary.add(subRow, gbc);

        // Diskon (%) dan PPN (%)
        txtDiscount = Theme.createInputField("0");
        txtDiscount.setHorizontalAlignment(SwingConstants.RIGHT);
        txtTax = Theme.createInputField("11");
        txtTax.setHorizontalAlignment(SwingConstants.RIGHT);
        DocumentListener recalcDoc = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { recalcTotals(); }
            public void removeUpdate(DocumentEvent e) { recalcTotals(); }
            public void changedUpdate(DocumentEvent e) { recalcTotals(); }
        };
        txtDiscount.getDocument().addDocumentListener(recalcDoc);
        txtTax.getDocument().addDocumentListener(recalcDoc);

        JPanel pctRow = new JPanel(new GridLayout(1, 2, 12, 0));
        pctRow.setOpaque(false);
        pctRow.add(percentBox("Diskon", txtDiscount));
        pctRow.add(percentBox("PPN", txtTax));
        gbc.gridy = 1;
        summary.add(pctRow, gbc);

        // Bar total gaya display gelap
        JLabel lblCap = new JLabel("TOTAL");
        lblCap.setFont(Theme.FONT_SMALL_BOLD);
        lblCap.setForeground(Theme.TEXT_ON_DARK);
        lblDisplayItems = new JLabel("0 item");
        lblDisplayItems.setFont(Theme.FONT_SMALL_BOLD);
        lblDisplayItems.setForeground(Theme.POS_DISPLAY_FG);
        JPanel displayTop = new JPanel(new BorderLayout());
        displayTop.setOpaque(false);
        displayTop.add(lblCap, BorderLayout.WEST);
        displayTop.add(lblDisplayItems, BorderLayout.EAST);

        lblDisplayTotal = new JLabel("Rp 0", SwingConstants.RIGHT);
        lblDisplayTotal.setFont(Theme.FONT_DISPLAY);
        lblDisplayTotal.setForeground(Theme.POS_DISPLAY_FG);

        JPanel displayPanel = new JPanel(new BorderLayout(0, 2));
        displayPanel.setBackground(Theme.POS_DISPLAY_BG);
        displayPanel.setBorder(new EmptyBorder(10, 16, 10, 16));
        displayPanel.add(displayTop, BorderLayout.NORTH);
        displayPanel.add(lblDisplayTotal, BorderLayout.CENTER);
        gbc.gridy = 2;
        summary.add(displayPanel, gbc);

        // Tombol: Batal (sekunder) dan BAYAR (utama, paling besar)
        JButton btnCancel = Theme.createOutlineButton("Batal (F4)", Theme.TEXT_PRIMARY);
        btnCancel.setBorder(new CompoundBorder(new LineBorder(Theme.INPUT_BORDER, 1, true), new EmptyBorder(13, 12, 13, 12)));
        btnCancel.addActionListener(e -> confirmClear());

        btnPay = Theme.createButton("BAYAR (F8)", Theme.SUCCESS);
        btnPay.setFont(Theme.FONT_SUBTITLE);
        btnPay.setBorder(new EmptyBorder(14, 16, 14, 16));
        btnPay.addActionListener(e -> openPayment());

        JPanel buttons = new JPanel(new GridBagLayout());
        buttons.setOpaque(false);
        GridBagConstraints bg = new GridBagConstraints();
        bg.fill = GridBagConstraints.BOTH;
        bg.gridy = 0;
        bg.weightx = 0.35;
        bg.insets = new Insets(0, 0, 0, 8);
        buttons.add(btnCancel, bg);
        bg.weightx = 0.65;
        bg.insets = new Insets(0, 0, 0, 0);
        buttons.add(btnPay, bg);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        summary.add(buttons, gbc);
        return summary;
    }

    private JPanel percentBox(String caption, JTextField field) {
        JLabel lbl = new JLabel(caption);
        lbl.setFont(Theme.FONT_REGULAR);
        lbl.setForeground(Theme.TEXT_MUTED);
        JLabel pct = new JLabel("%");
        pct.setFont(Theme.FONT_REGULAR);
        pct.setForeground(Theme.TEXT_MUTED);
        field.setPreferredSize(new Dimension(56, 32));
        JPanel box = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        box.setOpaque(false);
        box.add(lbl);
        box.add(field);
        box.add(pct);
        return box;
    }

    // ---------------------------------------------------------------- Notifikasi

    private void showNotice(String message) {
        lblNotice.setText(message);
        noticeWrap.setVisible(true);
        orderPanel.revalidate();
        orderPanel.repaint();
        noticeTimer.restart();
    }

    // ---------------------------------------------------------------- Pesanan berubah

    // Dipanggil CartModel lewat CartListener
    private void onCartChanged() {
        listPanel.removeAll();
        for (CartItem item : cart.getItems()) {
            listPanel.add(new CartRow(item, cart, msg -> showNotice(msg)));
        }
        listPanel.revalidate();
        listPanel.repaint();
        orderLayout.show(orderCards, cart.isEmpty() ? "empty" : "list");

        String itemText = cart.getTotalQty() + " item";
        lblCartCount.setText(itemText);
        lblDisplayItems.setText(itemText);
        btnPay.setEnabled(!cart.isEmpty());

        grid.refreshQuantities();
        recalcTotals();
    }

    private double parseDoubleSafe(String text) {
        try {
            return Double.parseDouble(text.trim().replace(",", "."));
        } catch (Exception e) {
            return 0;
        }
    }

    private double discountPercent() {
        return Math.max(0, Math.min(100, parseDoubleSafe(txtDiscount.getText())));
    }

    private double taxPercent() {
        return Math.max(0, parseDoubleSafe(txtTax.getText()));
    }

    private double computeTotal(double subtotal) {
        return Math.round(subtotal * (1.0 - discountPercent() / 100.0) * (1.0 + taxPercent() / 100.0));
    }

    private void recalcTotals() {
        if (lblSubtotal == null || lblDisplayTotal == null || txtTax == null) return;
        double subtotal = cart.getSubtotal();
        currentTotal = computeTotal(subtotal);
        lblSubtotal.setText(StoreData.formatRupiah(subtotal));
        lblDisplayTotal.setText(StoreData.formatRupiah(currentTotal));
    }

    // ---------------------------------------------------------------- Aksi

    // F4 / tombol Batal / Kosongkan: aksi destruktif, minta konfirmasi
    private void confirmClear() {
        if (cart.isEmpty()) return;
        int ok = JOptionPane.showConfirmDialog(this,
                "Kosongkan semua pesanan?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            cart.clear();
            txtDiscount.setText("0");
        }
        txtSearch.requestFocusInWindow();
    }

    // F8 / tombol Bayar: buka dialog pembayaran
    private void openPayment() {
        if (cart.isEmpty()) {
            showNotice("Pesanan masih kosong");
            return;
        }
        PaymentDialog dialog = new PaymentDialog(mainFrame, currentTotal);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            processCheckout(dialog.getMethod(), dialog.getPaid());
        } else {
            txtSearch.requestFocusInWindow();
        }
    }

    private void processCheckout(String method, double paid) {
        if (cart.isEmpty()) {
            showNotice("Pesanan masih kosong");
            return;
        }
        ArrayList<CartItem> items = cart.getItems();

        // Validasi stok terbaru (data menu bisa berubah dari tab Menu & Stok)
        try {
            for (CartItem item : items) {
                item.getProduct().ensureStock(item.getQty());
            }
        } catch (StockInsufficientException ex) {
            showNotice(MenuCard.stockMessage(ex.getProduct()));
            return;
        }

        double subtotal = cart.getSubtotal();
        double discPct = discountPercent();
        double taxPct = taxPercent();
        double total = computeTotal(subtotal);

        // Validasi dengan if (bukan assert): Transaction mensyaratkan paid >= total
        if (paid < total) {
            showNotice("Uang pembayaran kurang dari total");
            return;
        }

        try {
            for (CartItem item : items) {
                item.getProduct().reduceStock(item.getQty());
            }
        } catch (StockInsufficientException ex) {
            showNotice(MenuCard.stockMessage(ex.getProduct()));
            return;
        }

        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        Transaction tx = new Transaction(
                store.nextInvoiceNo(), now, cashierName, items,
                subtotal, discPct, taxPct, total, paid, paid - total, method
        );
        store.addTransaction(tx);

        // Cukup clear(): CartItem yang sudah masuk transaksi tidak diubah lagi
        cart.clear();
        txtDiscount.setText("0");
        mainFrame.refreshAllTabs();

        new ReceiptDialog(mainFrame, tx).setVisible(true);
        txtSearch.requestFocusInWindow();
    }

    // Panel daftar pesanan yang lebarnya mengikuti viewport (tanpa scrollbar horizontal)
    private static class ScrollList extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }
        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return CartRow.ROW_HEIGHT / 2;
        }
        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(CartRow.ROW_HEIGHT, visibleRect.height - CartRow.ROW_HEIGHT);
        }
        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }
        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
