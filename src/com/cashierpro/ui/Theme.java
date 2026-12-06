package com.cashierpro.ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class Theme {
    // Nama aplikasi: SATU-SATUNYA sumber. Ganti nama kafe cukup di baris ini.
    public static final String APP_NAME = "CafeTeria";

    // Palet Warna Kafe (espresso, karamel, krem)
    public static final Color BRAND_PRIMARY = new Color(62, 44, 35);    // #3E2C23 espresso
    public static final Color BRAND_ACCENT = new Color(168, 85, 30);    // #A8551E karamel
    // Alias nama lama supaya file lain (ProductPanel, HistoryPanel, dst.) tetap compile
    public static final Color BRAND_NAVY = BRAND_PRIMARY;
    public static final Color BRAND_RED = BRAND_ACCENT;
    public static final Color ACCENT_AMBER = new Color(245, 158, 11);   // #F59E0B (hanya di atas latar gelap)
    public static final Color BG_CANVAS = new Color(247, 243, 236);     // #F7F3EC krem
    public static final Color SURFACE = Color.WHITE;                    // #FFFFFF
    public static final Color BORDER_COLOR = new Color(168, 85, 30);  // #A8551E karamel
    public static final Color INPUT_BORDER = new Color(168, 85, 30);  // #A8551E karamel
    public static final Color TEXT_PRIMARY = new Color(62, 44, 35);     // #3E2C23 espresso
    public static final Color TEXT_MUTED = new Color(111, 100, 91);     // #6F645B
    public static final Color SUCCESS = new Color(21, 128, 61);         // #15803D
    public static final Color DANGER = new Color(185, 28, 28);          // #B91C1C

    public static final Color PRIMARY = BRAND_PRIMARY;
    public static final Color PRIMARY_LIGHT = new Color(90, 66, 52);    // #5A4234
    public static final Color BG_LIGHT = BG_CANVAS;
    public static final Color CARD_BG = SURFACE;
    public static final Color WARNING = ACCENT_AMBER;

    public static final Color POS_DISPLAY_BG = new Color(43, 33, 28);   // #2B211C
    public static final Color POS_DISPLAY_FG = new Color(242, 200, 121);// #F2C879 madu
    public static final Color TABLE_ZEBRA = new Color(250, 247, 242);   // #FAF7F2
    public static final Color TABLE_SELECT = new Color(241, 227, 211);  // #F1E3D3
    public static final Color THERMAL_BG = new Color(255, 253, 247);    // #FFFDF7

    // Warna tambahan (semua warna komponen dikumpulkan di Theme)
    public static final Color STOCK_WARN = new Color(180, 83, 9);        // stok <= 15
    public static final Color STOCK_LOW_BG = new Color(254, 242, 242);   // latar stok <= 5
    public static final Color NOTICE_BG = new Color(254, 226, 226);      // strip notifikasi
    public static final Color TEXT_ON_DARK = new Color(214, 205, 193);   // teks redup di atas latar gelap

    // Tipografi Sistem dengan Hierarki Jelas
    private static final String UI_FONT = resolveUiFont();
    public static final Font FONT_DISPLAY = new Font(UI_FONT, Font.BOLD, 28);
    public static final Font FONT_TITLE = new Font(UI_FONT, Font.BOLD, 18);
    public static final Font FONT_HEADER = new Font(UI_FONT, Font.BOLD, 16);
    public static final Font FONT_SUBTITLE = new Font(UI_FONT, Font.BOLD, 14);
    public static final Font FONT_REGULAR = new Font(UI_FONT, Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font(UI_FONT, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(UI_FONT, Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD = new Font(UI_FONT, Font.BOLD, 11);
    public static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 12);

    private static String resolveUiFont() {
        String[] preferred = {"Inter", "Segoe UI", "SF Pro Text", "SansSerif"};
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String p : preferred) {
            for (String a : available) {
                if (a.equalsIgnoreCase(p)) return a;
            }
        }
        return "SansSerif";
    }

    public static Color adjustColor(Color c, float factor) {
        int r = Math.min(255, Math.max(0, Math.round(c.getRed() * factor)));
        int g = Math.min(255, Math.max(0, Math.round(c.getGreen() * factor)));
        int b = Math.min(255, Math.max(0, Math.round(c.getBlue() * factor)));
        return new Color(r, g, b);
    }

    public static JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));

        Color hover = adjustColor(bg, 0.88f);
        Color pressed = adjustColor(bg, 0.78f);
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground(hover);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground(bg);
            }
            @Override
            public void mousePressed(MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground(pressed);
            }
            @Override
            public void mouseReleased(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(btn.getBounds().contains(e.getPoint()) ? hover : bg);
                }
            }
        });
        return btn;
    }

    public static JButton createOutlineButton(String text, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(SURFACE);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
                new LineBorder(INPUT_BORDER, 1, true),
                new EmptyBorder(7, 12, 7, 12)
        ));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground(BG_CANVAS);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground(SURFACE);
            }
        });
        return btn;
    }

    public static JTextField createInputField(String initialText) {
        JTextField field = new JTextField(initialText);
        styleTextField(field);
        return field;
    }

    public static JPasswordField createPasswordField(String initialText) {
        JPasswordField field = new JPasswordField(initialText);
        styleTextField(field);
        return field;
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_REGULAR);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(SURFACE);
        Border normal = new CompoundBorder(
                new LineBorder(INPUT_BORDER, 1, true),
                new EmptyBorder(7, 10, 7, 10)
        );
        Border focused = new CompoundBorder(
                new LineBorder(BRAND_NAVY, 1, true),
                new EmptyBorder(7, 10, 7, 10)
        );
        field.setBorder(normal);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.isEditable()) field.setBorder(focused);
            }
            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(normal);
            }
        });
    }

    public static JPanel createCard() {
        JPanel panel = new JPanel();
        panel.setBackground(SURFACE);
        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, false),
                new EmptyBorder(14, 14, 14, 14)
        ));
        return panel;
    }

    public static void styleTable(JTable table) {
        styleTable(table, null, -1);
    }
    public static void styleTable(JTable table, int[] rightAlignCols, int stockColIndex) {
        table.setRowHeight(34);
        table.setFont(FONT_REGULAR);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(SURFACE);
        table.setSelectionBackground(TABLE_SELECT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER_COLOR);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_SMALL_BOLD);
        header.setBackground(BG_CANVAS);
        header.setForeground(TEXT_MUTED);
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);
        header.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_COLOR));

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                lbl.setFont(FONT_REGULAR);

                boolean isRight = false;
                if (rightAlignCols != null) {
                    for (int rc : rightAlignCols) {
                        if (rc == col) {
                            isRight = true;
                            break;
                        }
                    }
                }
                lbl.setHorizontalAlignment(isRight ? SwingConstants.RIGHT : SwingConstants.LEFT);

                if (isSelected) {
                    lbl.setBackground(TABLE_SELECT);
                    lbl.setForeground(TEXT_PRIMARY);
                } else {
                    lbl.setBackground(row % 2 == 0 ? SURFACE : TABLE_ZEBRA);
                    lbl.setForeground(TEXT_PRIMARY);
                }

                if (col == stockColIndex && val != null) {
                    lbl.setHorizontalAlignment(SwingConstants.RIGHT);
                    lbl.setFont(FONT_BOLD);
                    try {
                        int stock = Integer.parseInt(val.toString().trim());
                        if (stock <= 5) {
                            lbl.setForeground(DANGER);
                            if (!isSelected) lbl.setBackground(STOCK_LOW_BG);
                        } else if (stock <= 15) {
                            lbl.setForeground(STOCK_WARN);
                        } else {
                            lbl.setForeground(SUCCESS);
                        }
                    } catch (NumberFormatException ignored) {}
                }
                return lbl;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }
}