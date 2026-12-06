package com.cashierpro.ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

// JTextField yang MENGGAMBAR hint saat kosong dan tidak fokus, jadi getText() selalu teks asli
public class PlaceholderTextField extends JTextField {
    private final String hint;

    public PlaceholderTextField(String hint) {
        this.hint = hint;
        Theme.styleTextField(this);
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) { repaint(); }
            @Override
            public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty() && !isFocusOwner()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Theme.TEXT_MUTED);
            g2.setFont(getFont());
            Insets in = getInsets();
            FontMetrics fm = g2.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(hint, in.left, y);
            g2.dispose();
        }
    }
}
