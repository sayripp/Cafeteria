package com.cashierpro.ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import com.cashierpro.data.*;

// Dialog modal pembayaran. Hasil dibaca lewat isConfirmed(), getPaid(), getMethod().
public class PaymentDialog extends JDialog {
    private final double total;
    private final JComboBox<String> cmbMethod = new JComboBox<>(new String[]{"Tunai", "QRIS", "Debit / Kartu", "Transfer"});
    private final JTextField txtPaid = Theme.createInputField("");
    private final JLabel lblChange = new JLabel("Kurang", SwingConstants.RIGHT);
    private final JButton btnConfirm = Theme.createButton("Konfirmasi Bayar", Theme.SUCCESS);
    private final JButton[] quickButtons = new JButton[5];

    private boolean confirmed = false;
    private double paid = 0;
    private String method = "Tunai";

    public PaymentDialog(Frame parent, double total) {
        super(parent, "Pembayaran", true);
        this.total = total;
        setResizable(false);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.SURFACE);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 0, 10, 0);

        // Total (read-only) pada bar gelap
        JPanel totalBar = new JPanel(new BorderLayout());
        totalBar.setBackground(Theme.POS_DISPLAY_BG);
        totalBar.setBorder(new EmptyBorder(10, 16, 12, 16));
        JLabel lblCap = new JLabel("TOTAL");
        lblCap.setFont(Theme.FONT_SMALL_BOLD);
        lblCap.setForeground(Theme.TEXT_ON_DARK);
        JLabel lblTotal = new JLabel(StoreData.formatRupiah(total), SwingConstants.RIGHT);
        lblTotal.setFont(Theme.FONT_DISPLAY);
        lblTotal.setForeground(Theme.POS_DISPLAY_FG);
        totalBar.add(lblCap, BorderLayout.NORTH);
        totalBar.add(lblTotal, BorderLayout.CENTER);
        gbc.gridy = 0;
        root.add(totalBar, gbc);

        gbc.gridy = 1;
        root.add(fieldLabel("Metode bayar"), gbc);
        gbc.gridy = 2;
        cmbMethod.setFont(Theme.FONT_REGULAR);
        root.add(cmbMethod, gbc);

        gbc.gridy = 3;
        root.add(fieldLabel("Uang diterima (Rp)"), gbc);
        gbc.gridy = 4;
        txtPaid.setHorizontalAlignment(SwingConstants.RIGHT);
        txtPaid.setFont(Theme.FONT_SUBTITLE);
        root.add(txtPaid, gbc);

        // Tombol uang cepat
        JPanel quick = new JPanel(new GridLayout(1, 5, 5, 0));
        quick.setOpaque(false);
        String[] labels = {"Uang Pas", "10.000", "20.000", "50.000", "100.000"};
        long[] values = {-1, 10000, 20000, 50000, 100000};
        for (int i = 0; i < labels.length; i++) {
            final long val = values[i];
            JButton b = Theme.createOutlineButton(labels[i], Theme.BRAND_PRIMARY);
            b.setFont(Theme.FONT_SMALL_BOLD);
            b.setBorder(new CompoundBorder(new LineBorder(Theme.INPUT_BORDER, 1, true), new EmptyBorder(5, 4, 5, 4)));
            b.addActionListener(e -> {
                long target = (val < 0) ? Math.round(total) : val;
                txtPaid.setText(String.valueOf(target));
            });
            quickButtons[i] = b;
            quick.add(b);
        }
        gbc.gridy = 5;
        root.add(quick, gbc);

        // Kembalian live
        JPanel changeRow = new JPanel(new BorderLayout());
        changeRow.setOpaque(false);
        JLabel lblChangeCap = new JLabel("Kembalian");
        lblChangeCap.setFont(Theme.FONT_BOLD);
        lblChangeCap.setForeground(Theme.TEXT_MUTED);
        lblChange.setFont(Theme.FONT_HEADER);
        changeRow.add(lblChangeCap, BorderLayout.WEST);
        changeRow.add(lblChange, BorderLayout.EAST);
        gbc.gridy = 6;
        root.add(changeRow, gbc);

        // Tombol Batal dan Konfirmasi
        JButton btnCancel = Theme.createOutlineButton("Batal", Theme.TEXT_PRIMARY);
        btnCancel.setBorder(new CompoundBorder(new LineBorder(Theme.INPUT_BORDER, 1, true), new EmptyBorder(11, 12, 11, 12)));
        btnCancel.addActionListener(e -> dispose());
        btnConfirm.setFont(Theme.FONT_SUBTITLE);
        btnConfirm.setBorder(new EmptyBorder(12, 16, 12, 16));
        btnConfirm.addActionListener(e -> confirm());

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
        buttons.add(btnConfirm, bg);
        gbc.gridy = 7;
        gbc.insets = new Insets(6, 0, 0, 0);
        root.add(buttons, gbc);

        setContentPane(root);

        // Perubahan teks / metode menghitung ulang kembalian
        txtPaid.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshChange(); }
            public void removeUpdate(DocumentEvent e) { refreshChange(); }
            public void changedUpdate(DocumentEvent e) { refreshChange(); }
        });
        cmbMethod.addActionListener(e -> methodChanged());

        // Enter = konfirmasi (hanya bila tombol aktif), Esc = batal
        getRootPane().setDefaultButton(btnConfirm);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancelPay");
        getRootPane().getActionMap().put("cancelPay", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                if (txtPaid.isEnabled()) txtPaid.requestFocusInWindow();
            }
        });

        methodChanged();
        pack();
        setSize(Math.max(getWidth(), 420), getHeight());
        setLocationRelativeTo(parent);
    }

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.TEXT_MUTED);
        return lbl;
    }

    // Non-Tunai: uang diterima otomatis = total dan field dinonaktifkan
    private void methodChanged() {
        boolean cash = "Tunai".equals(cmbMethod.getSelectedItem());
        txtPaid.setEnabled(cash);
        for (JButton b : quickButtons) b.setEnabled(cash);
        if (cash) {
            txtPaid.setText("");
            txtPaid.requestFocusInWindow();
        } else {
            txtPaid.setText(String.valueOf(Math.round(total)));
        }
        refreshChange();
    }

    // Ambil angka saja (rupiah tanpa desimal), dibatasi 12 digit agar tidak overflow
    private double parsePaid() {
        String digits = txtPaid.getText().replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return 0;
        if (digits.length() > 12) digits = digits.substring(0, 12);
        return Double.parseDouble(digits);
    }

    private void refreshChange() {
        double diff = parsePaid() - total;
        if (diff >= 0) {
            lblChange.setText(StoreData.formatRupiah(diff));
            lblChange.setForeground(Theme.SUCCESS);
        } else {
            lblChange.setText("Kurang " + StoreData.formatRupiah(-diff));
            lblChange.setForeground(Theme.DANGER);
        }
        // Konfirmasi nonaktif selama paid < total
        btnConfirm.setEnabled(diff >= 0);
    }

    private void confirm() {
        if (parsePaid() < total) return;
        paid = parsePaid();
        method = (String) cmbMethod.getSelectedItem();
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() { return confirmed; }
    public double getPaid() { return paid; }
    public String getMethod() { return method; }
}
