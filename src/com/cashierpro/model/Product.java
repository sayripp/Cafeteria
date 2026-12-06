package com.cashierpro.model;

import java.util.Locale;

public class Product implements Exportable {
    private String code;
    private String name;
    private String category;
    private double price;
    private int stock;

    public Product(String code, String name, String category, double price, int stock) {
        assert price >= 0 : "Harga produk tidak boleh negatif";
        assert stock >= 0 : "Stok produk tidak boleh negatif";
        this.code = code;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) {
        assert price >= 0 : "Harga tidak boleh negatif";
        this.price = price;
    }

    public int getStock() { return stock; }
    public void setStock(int stock) {
        assert stock >= 0 : "Stok tidak boleh negatif";
        this.stock = stock;
    }

    // Lempar StockInsufficientException bila qty melebihi stok yang tersedia
    public void ensureStock(int qty) throws StockInsufficientException {
        if (qty > stock) throw new StockInsufficientException(this, qty);
    }

    public void reduceStock(int qty) throws StockInsufficientException {
        ensureStock(qty);
        setStock(stock - qty);
    }

    @Override
    public String toCsvRow() {
        String safeCode = code == null ? "" : code.replace(",", " ");
        String safeName = name == null ? "" : name.replace(",", " ");
        String safeCat = category == null ? "" : category.replace(",", " ");
        return String.format(Locale.US,"%s,%s,%s,%.0f,%d", safeCode, safeName, safeCat, price, stock);
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
