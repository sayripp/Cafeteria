package com.cashierpro.ui;

import java.awt.*;
import java.io.*;
import javax.swing.*;
import javax.swing.border.*;
import com.cashierpro.data.*;
import com.cashierpro.model.*;

public class ReceiptDialog extends JDialog {
    private final JTextArea txtReceipt;
    private final Transaction tx;

    public ReceiptDialog(Frame parent, Transaction tx) {
        super(parent, "Struk Pembayaran — " + tx.getInvoiceNo(), true);
        this.tx = tx;
        setSize(410, 560);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_CANVAS);

        JPanel paperWrap = new JPanel(new BorderLayout());
        paperWrap.setBackground(Theme.BG_CANVAS);
        paperWrap.setBorder(new EmptyBorder(14, 16, 10, 16));

        txtReceipt = new JTextArea(buildReceiptText(tx));
        txtReceipt.setFont(Theme.FONT_MONO);
        txtReceipt.setEditable(false);
        txtReceipt.setBackground(Theme.THERMAL_BG);
        txtReceipt.setForeground(Theme.TEXT_PRIMARY);
        txtReceipt.setMargin(new Insets(16, 16, 16, 16));

        JScrollPane scroll = new JScrollPane(txtReceipt);
        scroll.setBorder(new LineBorder(Theme.BORDER_COLOR, 1));
        paperWrap.add(scroll, BorderLayout.CENTER);
        add(paperWrap, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btnPanel.setBackground(Theme.SURFACE);
        btnPanel.setBorder(new MatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR));

        JButton btnSave = Theme.createOutlineButton("Simpan .TXT", Theme.BRAND_PRIMARY);
        btnSave.addActionListener(e -> saveToFile());

        JButton btnPrint = Theme.createButton("Cetak Struk", Theme.SUCCESS);
        btnPrint.addActionListener(e -> {
            try {
                txtReceipt.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak: " + ex.getMessage());
            }
        });

        JButton btnClose = Theme.createOutlineButton("Tutup", Theme.TEXT_MUTED);
        btnClose.addActionListener(e -> dispose());

        btnPanel.add(btnSave);
        btnPanel.add(btnPrint);
        btnPanel.add(btnClose);
        add(btnPanel, BorderLayout.SOUTH);
    }

    // Pusatkan teks pada lebar struk 38 karakter
    private static final int RECEIPT_WIDTH = 38;

    private String center(String text) {
        if (text.length() >= RECEIPT_WIDTH) return text;
        int left = (RECEIPT_WIDTH - text.length()) / 2;
        return " ".repeat(left) + text;
    }

    private String buildReceiptText(Transaction t) {
        StringBuilder sb = new StringBuilder();
        sb.append("======================================\n");
        sb.append(center(Theme.APP_NAME.toUpperCase())).append("\n");
        sb.append(center("Jl. Contoh No. 1, Kota Anda")).append("\n");
        sb.append(center("Hubungi: 0812-0000-0000")).append("\n");
        sb.append("======================================\n");
        sb.append(String.format("No. Struk : %s\n", t.getInvoiceNo()));
        sb.append(String.format("Tanggal   : %s\n", t.getDateTime()));
        sb.append(String.format("Kasir     : %s\n", t.getCashierName()));
        sb.append(String.format("Metode    : %s\n", t.getPaymentMethod()));
        sb.append("--------------------------------------\n");
        for (CartItem item : t.getItems()) {
            String name = item.getProduct().getName();
            if (name.length() > 36) name = name.substring(0, 36);
            sb.append(name).append("\n");
            sb.append(String.format("  %dx %-14s %17s\n",
                    item.getQty(),
                    StoreData.formatRupiah(item.getProduct().getPrice()),
                    StoreData.formatRupiah(item.getSubtotal())));
        }
        sb.append("--------------------------------------\n");
        sb.append(String.format("%-18s %19s\n", "Subtotal", StoreData.formatRupiah(t.getSubtotal())));
        if (t.getDiscountPercent() > 0) {
            double disc = t.getSubtotal() * (t.getDiscountPercent() / 100.0);
            sb.append(String.format("Diskon (%.1f%%)      %19s\n",
                    t.getDiscountPercent(), "-" + StoreData.formatRupiah(disc)));
        }
        if (t.getTaxPercent() > 0) {
            double afterDisc = t.getSubtotal() * (1.0 - t.getDiscountPercent() / 100.0);
            double tax = afterDisc * (t.getTaxPercent() / 100.0);
            sb.append(String.format("PPN (%.1f%%)         %19s\n",
                    t.getTaxPercent(), StoreData.formatRupiah(tax)));
        }
        sb.append("--------------------------------------\n");
        sb.append(String.format("%-18s %19s\n", "TOTAL", StoreData.formatRupiah(t.getTotal())));
        sb.append(String.format("%-18s %19s\n", "Tunai / Bayar", StoreData.formatRupiah(t.getPaid())));
        sb.append(String.format("%-18s %19s\n", "Kembali", StoreData.formatRupiah(t.getChange())));
        sb.append("======================================\n");
        sb.append(center("Terima kasih, sampai jumpa lagi!")).append("\n");
        sb.append("======================================\n");
        return sb.toString();
    }

    private void saveToFile() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(tx.getInvoiceNo() + ".txt"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(fc.getSelectedFile()))) {
                pw.print(txtReceipt.getText());
                JOptionPane.showMessageDialog(this, "Struk berhasil disimpan!");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage());
            }
        }
    }
}