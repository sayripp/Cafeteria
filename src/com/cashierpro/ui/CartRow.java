package com.cashierpro.ui;

import java.awt.*;
import java.awt.event.*;
import java.util.function.*;
import javax.swing.*;
import javax.swing.border.*;
import com.cashierpro.data.*;
import com.cashierpro.model.*;

// Satu baris pesanan: nama, harga x qty, stepper, subtotal, tombol hapus.
// Semua perubahan lewat CartModel; PosPanel yang menyegarkan tampilan lewat CartListener.
public class CartRow extends JPanel {
    public static final int ROW_HEIGHT = 64;

    public CartRow(CartItem item, CartModel cart, Consumer<String> notifier) {
        Product p = item.getProduct();
        int qty = item.getQty();

        setLayout(new BorderLayout(8, 0));
        setBackground(Theme.SURFACE);
        setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
                new EmptyBorder(8, 2, 8, 2)));
        setPreferredSize(new Dimension(10, ROW_HEIGHT));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, ROW_HEIGHT));

        // Kiri: nama (JLabel otomatis memotong dengan "...") dan "Rp 18.000 x 2"
        JLabel lblName = new JLabel(p.getName());
        lblName.setFont(Theme.FONT_BOLD);
        lblName.setForeground(Theme.TEXT_PRIMARY);
        lblName.setToolTipText(p.getName());
        JLabel lblDetail = new JLabel(StoreData.formatRupiah(p.getPrice()) + " x " + qty);
        lblDetail.setFont(Theme.FONT_SMALL);
        lblDetail.setForeground(Theme.TEXT_MUTED);
        JPanel info = new JPanel(new GridLayout(2, 1, 0, 2));
        info.setOpaque(false);
        info.add(lblName);
        info.add(lblDetail);
        add(info, BorderLayout.CENTER);

        // Kanan: stepper, subtotal baris, tombol hapus
        QtyStepper stepper = new QtyStepper(delta -> {
            if (delta > 0) {
                if (!cart.increment(p)) notifier.accept(MenuCard.stockMessage(p));
            } else {
                cart.decrement(p);
            }
        });
        stepper.setQty(qty);
        stepper.setPlusEnabled(qty < p.getStock());

        JLabel lblSub = new JLabel(StoreData.formatRupiah(item.getSubtotal()), SwingConstants.RIGHT);
        lblSub.setFont(Theme.FONT_BOLD);
        lblSub.setForeground(Theme.TEXT_PRIMARY);
        lblSub.setPreferredSize(new Dimension(84, 20));

        DeleteButton btnDelete = new DeleteButton(() -> cart.remove(p));

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 6, 0, 0);
        right.add(stepper, gbc);
        right.add(lblSub, gbc);
        right.add(btnDelete, gbc);
        add(right, BorderLayout.EAST);
    }

    // Tombol hapus: ikon silang digambar dengan Graphics2D, hover merah
    private static class DeleteButton extends JComponent {
        private boolean hover = false;

        DeleteButton(Runnable action) {
            setPreferredSize(new Dimension(22, 22));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setToolTipText("Hapus dari pesanan");
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
                @Override
                public void mouseReleased(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e) && contains(e.getPoint())) action.run();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hover ? Theme.DANGER : Theme.TEXT_MUTED);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            int a = 5;
            g2.drawLine(cx - a, cy - a, cx + a, cy + a);
            g2.drawLine(cx - a, cy + a, cx + a, cy - a);
            g2.dispose();
        }
    }
}
