package com.cashierpro.ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

// Komponen [-] qty [+] yang dipakai ulang di MenuCard dan CartRow
public class QtyStepper extends JPanel {

    // Kontrak kecil untuk pemanggil: delta = +1 atau -1 (Interface + Polymorphism)
    public interface QtyListener {
        void onChange(int delta);
    }

    private final StepButton btnMinus;
    private final StepButton btnPlus;
    private final JLabel lblQty = new JLabel("0", SwingConstants.CENTER);

    public QtyStepper(QtyListener listener) {
        setOpaque(false);
        setLayout(new FlowLayout(FlowLayout.CENTER, 4, 0));
        // Listener kosong: klik di area stepper tidak diteruskan ke kartu (tidak menambah dua kali)
        addMouseListener(new MouseAdapter() { });

        btnMinus = new StepButton(false, () -> listener.onChange(-1));
        btnPlus = new StepButton(true, () -> listener.onChange(1));

        lblQty.setFont(Theme.FONT_BOLD);
        lblQty.setForeground(Theme.TEXT_PRIMARY);
        lblQty.setPreferredSize(new Dimension(34, 26));

        add(btnMinus);
        add(lblQty);
        add(btnPlus);
    }

    public void setQty(int qty) {
        lblQty.setText(String.valueOf(qty));
    }

    public void setMinusEnabled(boolean on) {
        btnMinus.setEnabled(on);
    }

    public void setPlusEnabled(boolean on) {
        btnPlus.setEnabled(on);
    }

    // Tombol bulat yang digambar sendiri (tidak bergantung pada warna JButton bawaan L&F)
    private static class StepButton extends JComponent {
        private final boolean plus;
        private boolean hover = false;

        StepButton(boolean plus, Runnable action) {
            this.plus = plus;
            setPreferredSize(new Dimension(26, 26));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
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
                    if (isEnabled() && SwingUtilities.isLeftMouseButton(e) && contains(e.getPoint())) {
                        action.run();
                    }
                }
            });
        }

        @Override
        public void setEnabled(boolean on) {
            super.setEnabled(on);
            setCursor(new Cursor(on ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            boolean on = isEnabled();
            Color fill;
            Color line;
            Color icon;
            if (plus) {
                fill = on ? (hover ? Theme.PRIMARY_LIGHT : Theme.BRAND_PRIMARY) : Theme.BORDER_COLOR;
                line = fill;
                icon = on ? Theme.SURFACE : Theme.INPUT_BORDER;
            } else {
                fill = on && hover ? Theme.BG_CANVAS : Theme.SURFACE;
                line = on ? Theme.BRAND_PRIMARY : Theme.BORDER_COLOR;
                icon = on ? Theme.BRAND_PRIMARY : Theme.INPUT_BORDER;
            }

            int d = Math.min(getWidth(), getHeight()) - 2;
            int x = (getWidth() - d) / 2;
            int y = (getHeight() - d) / 2;
            g2.setColor(fill);
            g2.fillOval(x, y, d, d);
            g2.setColor(line);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawOval(x, y, d, d);

            // Ikon + atau - digambar dengan garis
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            int arm = d / 4;
            g2.setColor(icon);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(cx - arm, cy, cx + arm, cy);
            if (plus) g2.drawLine(cx, cy - arm, cx, cy + arm);
            g2.dispose();
        }
    }
}
