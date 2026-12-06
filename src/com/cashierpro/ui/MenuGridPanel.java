package com.cashierpro.ui;

import java.awt.*;
import java.util.*;
import java.util.function.*;
import javax.swing.*;
import com.cashierpro.model.*;

// Grid kartu menu yang jumlah kolomnya menyesuaikan lebar (Scrollable: tidak ada scrollbar horizontal)
public class MenuGridPanel extends JPanel implements Scrollable {
    private static final int MIN_CARD_W = 168;
    private static final int GAP = 10;
    private static final int PAD = 4;

    // HashMap: cari kartu berdasarkan kode menu (Collections)
    private final HashMap<String, MenuCard> cards = new HashMap<>();
    // ArrayList: urutan tampil kartu
    private final ArrayList<MenuCard> order = new ArrayList<>();

    private final CartModel cart;
    private final Consumer<String> notifier;
    private final Runnable afterAdd;

    public MenuGridPanel(CartModel cart, Consumer<String> notifier, Runnable afterAdd) {
        this.cart = cart;
        this.notifier = notifier;
        this.afterAdd = afterAdd;
        setLayout(null);
        setBackground(Theme.SURFACE);
    }

    // Bangun ulang kartu (hanya saat data/filter menu berubah)
    public void setProducts(ArrayList<Product> products) {
        removeAll();
        cards.clear();
        order.clear();
        for (Product p : products) {
            MenuCard card = new MenuCard(p, cart, notifier, afterAdd);
            cards.put(p.getCode(), card);
            order.add(card);
            add(card);
        }
        revalidate();
        repaint();
    }

    // Segarkan qty/stepper semua kartu setelah CartModel berubah
    public void refreshQuantities() {
        for (MenuCard card : cards.values()) card.refresh();
    }

    public MenuCard getCard(String code) {
        return cards.get(code);
    }

    private int columnsFor(int width) {
        return Math.max(2, (width - 2 * PAD + GAP) / (MIN_CARD_W + GAP));
    }

    @Override
    public void doLayout() {
        int cols = columnsFor(getWidth());
        int cardW = (getWidth() - 2 * PAD - GAP * (cols - 1)) / cols;
        for (int i = 0; i < order.size(); i++) {
            int row = i / cols;
            int col = i % cols;
            int x = PAD + col * (cardW + GAP);
            int y = PAD + row * (MenuCard.CARD_HEIGHT + GAP);
            order.get(i).setBounds(x, y, cardW, MenuCard.CARD_HEIGHT);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        int width = (getParent() instanceof JViewport) ? getParent().getWidth() : getWidth();
        if (width <= 0) width = 600;
        if (order.isEmpty()) return new Dimension(width, 0);
        int cols = columnsFor(width);
        int rows = (order.size() + cols - 1) / cols;
        int height = 2 * PAD + rows * MenuCard.CARD_HEIGHT + (rows - 1) * GAP;
        return new Dimension(width, height);
    }

    // ----- Scrollable -----
    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 40;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return Math.max(40, visibleRect.height - 40);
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
