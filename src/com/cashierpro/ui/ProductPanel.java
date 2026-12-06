package com.cashierpro.ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import com.cashierpro.data.*;
import com.cashierpro.model.*;

public class ProductPanel extends JPanel {
    private final MainFrame mainFrame;
    private final boolean editable;
    private final StoreData store = StoreData.getInstance();

    private DefaultTableModel model;
    private JTable table;
    private JTextField txtFilter;
    private JTextField txtCode, txtName, txtPrice, txtStock;
    private JComboBox<String> cmbCategory;
    private JLabel lblTotalSku, lblTotalStock, lblLowStock;

    public ProductPanel(MainFrame mainFrame, boolean editable) {
        this.mainFrame = mainFrame;
        this.editable = editable;
        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(12, 14, 12, 14));

        add(buildSummaryStrip(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.EAST);
        refreshTable();
    }

    private JPanel buildSummaryStrip() {
        JPanel strip = new JPanel(new GridLayout(1, 3, 12, 0));
        strip.setOpaque(false);

        lblTotalSku = new JLabel("0 menu");
        lblTotalSku.setFont(Theme.FONT_TITLE);
        lblTotalSku.setForeground(Theme.BRAND_PRIMARY);

        lblTotalStock = new JLabel("0 unit");
        lblTotalStock.setFont(Theme.FONT_TITLE);
        lblTotalStock.setForeground(Theme.SUCCESS);

        lblLowStock = new JLabel("0 menu");
        lblLowStock.setFont(Theme.FONT_TITLE);
        lblLowStock.setForeground(Theme.DANGER);

        strip.add(wrapMetric("Total Menu", lblTotalSku, Theme.BRAND_PRIMARY));
        strip.add(wrapMetric("Total Stok Tersedia", lblTotalStock, Theme.SUCCESS));
        strip.add(wrapMetric("Stok Menipis (<= 5)", lblLowStock, Theme.ACCENT_AMBER));
        return strip;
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

    private JPanel buildTablePanel() {
        JPanel card = Theme.createCard();
        card.setLayout(new BorderLayout(0, 10));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBackground(Theme.SURFACE);

        JLabel title = new JLabel("Daftar Menu & Stok");
        title.setFont(Theme.FONT_HEADER);
        title.setForeground(Theme.TEXT_PRIMARY);

        txtFilter = Theme.createInputField("");
        txtFilter.setPreferredSize(new Dimension(240, 34));
        txtFilter.setToolTipText("Cari kode, nama, atau kategori...");
        txtFilter.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshTable(); }
            public void removeUpdate(DocumentEvent e) { refreshTable(); }
            public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });

        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchWrap.setBackground(Theme.SURFACE);
        JLabel lblCari = new JLabel("Cari:");
        lblCari.setFont(Theme.FONT_SMALL_BOLD);
        lblCari.setForeground(Theme.TEXT_MUTED);
        searchWrap.add(lblCari);
        searchWrap.add(txtFilter);

        top.add(title, BorderLayout.WEST);
        top.add(searchWrap, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Kode", "Nama Menu", "Kategori", "Harga", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        Theme.styleTable(table, new int[]{3, 4}, 4);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    String code = (String) model.getValueAt(row, 0);
                    Product p = store.findProductByCode(code);
                    if (p != null) {
                        txtCode.setText(p.getCode());
                        txtName.setText(p.getName());
                        cmbCategory.setSelectedItem(p.getCategory());
                        txtPrice.setText(String.valueOf((long) p.getPrice()));
                        txtStock.setText(String.valueOf(p.getStock()));
                    }
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(Theme.BORDER_COLOR, 1));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFormPanel() {
        JPanel card = Theme.createCard();
        card.setPreferredSize(new Dimension(330, 0));
        card.setLayout(new BorderLayout(0, 12));

        JLabel title = new JLabel(editable ? "Form Data Menu" : "Detail Menu (Mode Kasir)");
        title.setFont(Theme.FONT_HEADER);
        title.setForeground(Theme.BRAND_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.SURFACE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        txtCode = Theme.createInputField("");
        txtName = Theme.createInputField("");
        cmbCategory = new JComboBox<>(new String[]{"Minuman", "Makanan", "Snack", "Kebutuhan", "Lainnya"});
        cmbCategory.setFont(Theme.FONT_REGULAR);
        txtPrice = Theme.createInputField("");
        txtPrice.setHorizontalAlignment(SwingConstants.RIGHT);
        txtStock = Theme.createInputField("");
        txtStock.setHorizontalAlignment(SwingConstants.RIGHT);

        txtCode.setEditable(editable);
        txtName.setEditable(editable);
        cmbCategory.setEnabled(editable);
        txtPrice.setEditable(editable);
        txtStock.setEditable(editable);

        addFormField(form, gbc, 0, "Kode Menu (contoh: PRD011)", txtCode);
        addFormField(form, gbc, 2, "Nama Menu", txtName);
        addFormField(form, gbc, 4, "Kategori", cmbCategory);
        addFormField(form, gbc, 6, "Harga Jual (Rp)", txtPrice);
        addFormField(form, gbc, 8, "Stok Tersedia", txtStock);

        gbc.gridy = 10;
        gbc.weighty = 1.0;
        form.add(Box.createVerticalGlue(), gbc);
        card.add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new GridLayout(2, 2, 8, 8));
        btns.setBackground(Theme.SURFACE);

        JButton btnSave = Theme.createButton("Simpan / Update", Theme.SUCCESS);
        JButton btnDelete = Theme.createButton("Hapus", Theme.DANGER);
        JButton btnReset = Theme.createOutlineButton("Reset Form", Theme.TEXT_PRIMARY);

        btnSave.setEnabled(editable);
        btnDelete.setEnabled(editable);
        btnReset.setEnabled(editable);

        btnSave.addActionListener(e -> saveProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnReset.addActionListener(e -> clearForm());

        btns.add(btnSave);
        btns.add(btnDelete);
        btns.add(btnReset);
        card.add(btns, BorderLayout.SOUTH);

        return card;
    }

    private void addFormField(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridy = row;
        gbc.insets = new Insets(0, 0, 4, 0);
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.TEXT_MUTED);
        form.add(lbl, gbc);

        gbc.gridy = row + 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        form.add(field, gbc);
    }

    public void refreshTable() {
        model.setRowCount(0);
        String kw = txtFilter == null ? "" : txtFilter.getText().trim().toLowerCase();

        int totalStock = 0;
        int lowStockCount = 0;
        for (Product p : store.getProducts()) {
            totalStock += p.getStock();
            if (p.getStock() <= 5) lowStockCount++;

            boolean match = kw.isEmpty()
                    || p.getCode().toLowerCase().contains(kw)
                    || p.getName().toLowerCase().contains(kw)
                    || p.getCategory().toLowerCase().contains(kw);
            if (match) {
                model.addRow(new Object[]{
                        p.getCode(), p.getName(), p.getCategory(),
                        StoreData.formatRupiah(p.getPrice()), p.getStock()
                });
            }
        }

        lblTotalSku.setText(store.getProducts().size() + " menu");
        lblTotalStock.setText(totalStock + " unit");
        lblLowStock.setText(lowStockCount + " menu");
        lblLowStock.setForeground(lowStockCount > 0 ? Theme.DANGER : Theme.SUCCESS);
    }

    private void saveProduct() {
        String code = txtCode.getText().trim().toUpperCase();
        String name = txtName.getText().trim();
        String cat = (String) cmbCategory.getSelectedItem();

        if (code.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode dan nama menu wajib diisi!");
            return;
        }

        double price;
        int stock;
        try {
            price = Double.parseDouble(txtPrice.getText().trim());
            stock = Integer.parseInt(txtStock.getText().trim());
            if (price < 0 || stock < 0) {
                throw new IllegalArgumentException("Harga dan stok tidak boleh negatif!");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga dan stok harus berupa angka valid!");
            return;
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Product existing = store.findProductByCode(code);
        if (existing != null) {
            existing.setName(name);
            existing.setCategory(cat);
            existing.setPrice(price);
            existing.setStock(stock);
            store.saveProductsToCsv();
        } else {
            store.addProduct(new Product(code, name, cat, price, stock));
        }

        clearForm();
        mainFrame.refreshAllTabs();
        JOptionPane.showMessageDialog(this, "Data menu berhasil disimpan!");
    }

    private void deleteProduct() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih menu yang akan dihapus.");
            return;
        }
        String code = (String) model.getValueAt(row, 0);
        Product p = store.findProductByCode(code);
        if (p != null) {
            int ok = JOptionPane.showConfirmDialog(this,
                    "Hapus menu " + p.getName() + "?",
                    "Konfirmasi",
                    JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                store.removeProduct(p);
                clearForm();
                mainFrame.refreshAllTabs();
            }
        }
    }

    private void clearForm() {
        txtCode.setText("");
        txtName.setText("");
        txtPrice.setText("");
        txtStock.setText("");
        table.clearSelection();
    }
}