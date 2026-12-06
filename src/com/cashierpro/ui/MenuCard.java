package com.cashierpro.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.function.*;
import javax.swing.*;
import javax.swing.border.*;
import com.cashierpro.data.*;
import com.cashierpro.model.*;

// Kartu satu menu. Digambar sendiri lewat paintComponent (Inheritance: extends JPanel).
// Qty tidak disimpan di sini; selalu dibaca dari CartModel (satu sumber data).
public class MenuCard extends JPanel {
    public static final int CARD_HEIGHT = 136;

    private final Product product;
    private final CartModel cart;
    private final Consumer<String> notifier;
    private final Runnable afterAdd;
    private final QtyStepper stepper;
    private boolean hover = false;
    private int qty = 0;

    public MenuCard(Product product, CartModel cart, Consumer<String> notifier, Runnable afterAdd) {
        this.product = product;
        this.cart = cart;
        this.notifier = notifier;
        this.afterAdd = afterAdd;

        setOpaque(false);
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(168, CARD_HEIGHT));
        setToolTipText(product.getName());

        stepper = new QtyStepper(delta -> changeQty(delta));
        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.setBorder(new EmptyBorder(0, 10, 10, 10));
        south.add(stepper, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }
            @Override
            public void mouseExited(MouseEvent e) {
                // Pointer pindah ke stepper (anak) tetap dianggap di dalam kartu
                hover = contains(e.getPoint());
                repaint();
            }
            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && contains(e.getPoint())) addOne();
            }
        });
        refresh();
    }

    public Product getProduct() {
        return product;
    }

    // Pesan stok yang sama dipakai CartRow
    public static String stockMessage(Product p) {
        if (p.getStock() <= 0) return "Stok " + p.getName() + " habis";
        return "Stok " + p.getName() + " tidak mencukupi";
    }

    // Klik badan kartu = tambah 1
    private void addOne() {
        if (product.getStock() <= 0) return;
        if (!cart.add(product)) notifier.accept(stockMessage(product));
        afterAdd.run();
    }

    private void changeQty(int delta) {
        if (delta > 0) {
            if (!cart.increment(product)) notifier.accept(stockMessage(product));
        } else {
            cart.decrement(product);
        }
    }

    // Dipanggil MenuGridPanel setiap CartModel berubah
    public void refresh() {
        qty = cart.getQty(product);
        boolean soldOut = product.getStock() <= 0;
        stepper.setQty(qty);
        stepper.setMinusEnabled(!soldOut && qty > 0);
        stepper.setPlusEnabled(!soldOut && qty < product.getStock());
        setCursor(new Cursor(soldOut ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        // Antialiasing untuk bentuk DAN teks
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int w = getWidth();
        int h = getHeight();
        boolean soldOut = product.getStock() <= 0;

        // Latar dan border
        RoundRectangle2D shape = new RoundRectangle2D.Float(1, 1, w - 3, h - 3, 10, 10);
        g2.setColor(Theme.SURFACE);
        g2.fill(shape);
        if (qty > 0) {
            g2.setColor(Theme.BRAND_PRIMARY);
            g2.setStroke(new BasicStroke(2f));
        } else if (hover && !soldOut) {
            g2.setColor(Theme.BRAND_ACCENT);
            g2.setStroke(new BasicStroke(1f));
        } else {
            g2.setColor(Theme.BORDER_COLOR);
            g2.setStroke(new BasicStroke(1f));
        }
        g2.draw(shape);

        // Isi kartu redup bila stok habis
        if (soldOut) g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));

        int pad = 12;
        // Kode menu
        g2.setFont(Theme.FONT_SMALL);
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawString(product.getCode(), pad, 21);

        // Nama menu maksimal 2 baris, dipotong "..." memakai FontMetrics
        g2.setFont(Theme.FONT_BOLD);
        g2.setColor(Theme.TEXT_PRIMARY);
        FontMetrics fm = g2.getFontMetrics();
        ArrayList<String> lines = wrapName(product.getName(), fm, w - 2 * pad);
        int y = 39;
        for (String line : lines) {
            g2.drawString(line, pad, y);
            y += fm.getHeight();
        }

        // Harga
        g2.setFont(Theme.FONT_SUBTITLE);
        g2.setColor(Theme.BRAND_PRIMARY);
        g2.drawString(StoreData.formatRupiah(product.getPrice()), pad, 84);

        // Stok (warna mengikuti ambang di Theme.styleTable)
        if (!soldOut) {
            int stock = product.getStock();
            g2.setFont(Theme.FONT_SMALL);
            if (stock <= 5) g2.setColor(Theme.DANGER);
            else if (stock <= 15) g2.setColor(Theme.STOCK_WARN);
            else g2.setColor(Theme.TEXT_MUTED);
            String txt = "Stok " + stock;
            g2.drawString(txt, w - pad - g2.getFontMetrics().stringWidth(txt), 84);
        }
        g2.setComposite(AlphaComposite.SrcOver);

        if (soldOut) {
            g2.setFont(Theme.FONT_SMALL_BOLD);
            g2.setColor(Theme.DANGER);
            String txt = "Habis";
            g2.drawString(txt, w - pad - g2.getFontMetrics().stringWidth(txt), 84);
        }

        // Badge qty bulat di pojok kanan atas
        if (qty > 0) {
            int d = 20;
            int bx = w - d - 8;
            int by = 8;
            g2.setColor(Theme.BRAND_ACCENT);
            g2.fillOval(bx, by, d, d);
            g2.setFont(Theme.FONT_SMALL_BOLD);
            g2.setColor(Theme.SURFACE);
            FontMetrics bm = g2.getFontMetrics();
            String q = String.valueOf(qty);
            g2.drawString(q, bx + (d - bm.stringWidth(q)) / 2, by + (d - bm.getHeight()) / 2 + bm.getAscent());
        }
        g2.dispose();
    }

    // Pecah nama menjadi maksimal 2 baris; baris kedua dipotong dengan "..."
    private ArrayList<String> wrapName(String name, FontMetrics fm, int maxW) {
        ArrayList<String> lines = new ArrayList<>();
        String rest = name.trim();
        String first = takeLine(rest, fm, maxW);
        lines.add(first);
        rest = rest.substring(first.length()).trim();
        if (!rest.isEmpty()) {
            if (fm.stringWidth(rest) > maxW) {
                while (rest.length() > 1 && fm.stringWidth(rest + "...") > maxW) {
                    rest = rest.substring(0, rest.length() - 1);
                }
                rest = rest.trim() + "...";
            }
            lines.add(rest);
        }
        return lines;
    }

    // Ambil awalan teks yang muat dalam maxW, putus di spasi bila bisa
    private String takeLine(String text, FontMetrics fm, int maxW) {
        if (fm.stringWidth(text) <= maxW) return text;
        int end = text.length();
        while (end > 1 && fm.stringWidth(text.substring(0, end)) > maxW) end--;
        int space = text.lastIndexOf(' ', end);
        if (space > 0 && space < text.length() && end < text.length()) end = space;
        return text.substring(0, end);
    }
}
