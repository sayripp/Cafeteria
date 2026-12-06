package com.cashierpro.ui;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import com.cashierpro.data.*;
import com.cashierpro.model.*;

public class HistoryPanel extends JPanel {
    private final MainFrame mainFrame;
    private final StoreData store = StoreData.getInstance();
    private final ArrayList<Transaction> visibleTransactions = new ArrayList<>();

    private DefaultTableModel model;
    private JTable table;
    private JTextField txtSearch;
    private JLabel lblCount, lblRevenue;

    public HistoryPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(12, 14, 12, 14));

        JPanel top = new JPanel(new GridLayout(1, 2, 12, 0));
        top.setOpaque(false);

        lblCount = new JLabel("0 Transaksi");
        lblCount.setFont(Theme.FONT_TITLE);
        lblCount.setForeground(Theme.BRAND_NAVY);
        top.add(wrapMetric("Total Transaksi", lblCount, Theme.BRAND_NAVY));

        lblRevenue = new JLabel("Rp 0");
        lblRevenue.setFont(Theme.FONT_TITLE);
        lblRevenue.setForeground(Theme.SUCCESS);
        top.add(wrapMetric("Total Omzet", lblRevenue, Theme.SUCCESS));

        add(top, BorderLayout.NORTH);

        JPanel card = Theme.createCard();
        card.setLayout(new BorderLayout(0, 10));

        JPanel headerBar = new JPanel(new BorderLayout(10, 0));
        headerBar.setBackground(Theme.SURFACE);

        JLabel title = new JLabel("Riwayat Transaksi Penjualan");
        title.setFont(Theme.FONT_HEADER);
        title.setForeground(Theme.TEXT_PRIMARY);

        txtSearch = Theme.createInputField("");
        txtSearch.setPreferredSize(new Dimension(260, 34));
        txtSearch.setToolTipText("Cari No. Invoice, Kasir, atau Metode...");
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshTable(); }
            public void removeUpdate(DocumentEvent e) { refreshTable(); }
            public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });

        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchWrap.setBackground(Theme.SURFACE);
        JLabel lblSearch = new JLabel("Cari Invoice / Kasir:");
        lblSearch.setFont(Theme.FONT_SMALL_BOLD);
        lblSearch.setForeground(Theme.TEXT_MUTED);
        searchWrap.add(lblSearch);
        searchWrap.add(txtSearch);

        headerBar.add(title, BorderLayout.WEST);
        headerBar.add(searchWrap, BorderLayout.EAST);
        card.add(headerBar, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"No. Invoice", "Tanggal & Waktu", "Kasir", "Metode", "Item", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        Theme.styleTable(table, new int[]{4, 5}, -1);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) viewSelectedReceipt();
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(Theme.BORDER_COLOR, 1));
        card.add(scroll, BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnBar.setBackground(Theme.SURFACE);

        JButton btnReceipt = Theme.createButton("Lihat / Cetak Struk", Theme.BRAND_NAVY);
        btnReceipt.addActionListener(e -> viewSelectedReceipt());

        JButton btnExport = Theme.createButton("Export CSV", Theme.SUCCESS);
        btnExport.addActionListener(e -> exportCsv());

        btnBar.add(btnReceipt);
        btnBar.add(btnExport);
        card.add(btnBar, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
        refreshTable();
    }

    private JPanel wrapMetric(String label, JLabel value, Color accent) {
        JPanel card = Theme.createCard();
        card.setLayout(new GridLayout(2, 1, 0, 4));
        card.setBorder(new CompoundBorder(
                new MatteBorder(0, 4, 0, 0, accent),
                new CompoundBorder(
                        new MatteBorder(1, 0, 1, 1, Theme.BORDER_COLOR),
                        new EmptyBorder(10, 14, 10, 14)
                )
        ));
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.TEXT_MUTED);
        card.add(lbl);
        card.add(value);
        return card;
    }

    public void refreshTable() {
        model.setRowCount(0);
        visibleTransactions.clear();
        String kw = txtSearch == null ? "" : txtSearch.getText().trim().toLowerCase();

        for (Transaction t : store.getTransactions()) {
            boolean match = kw.isEmpty()
                    || t.getInvoiceNo().toLowerCase().contains(kw)
                    || t.getCashierName().toLowerCase().contains(kw)
                    || t.getPaymentMethod().toLowerCase().contains(kw);
            if (match) {
                visibleTransactions.add(t);
                model.addRow(new Object[]{
                        t.getInvoiceNo(),
                        t.getDateTime(),
                        t.getCashierName(),
                        t.getPaymentMethod(),
                        t.getTotalQty() + " item",
                        StoreData.formatRupiah(t.getTotal())
                });
            }
        }
        lblCount.setText(store.getTransactions().size() + " Transaksi");
        lblRevenue.setText(StoreData.formatRupiah(store.getTotalRevenue()));
    }

    private void viewSelectedReceipt() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= visibleTransactions.size()) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi terlebih dahulu.");
            return;
        }
        Transaction tx = visibleTransactions.get(row);
        new ReceiptDialog(mainFrame, tx).setVisible(true);
    }

    // Multithreading: SwingWorker untuk ekspor CSV di background thread
    private void exportCsv() {
        if (store.getTransactions().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada data transaksi untuk diekspor.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("riwayat_transaksi.csv"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File target = fc.getSelectedFile();
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    store.exportTransactionsCsv(target);
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(HistoryPanel.this, "Berhasil ekspor ke CSV!");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(HistoryPanel.this, "Gagal ekspor: " + ex.getMessage());
                    }
                }
            }.execute();
        }
    }
}