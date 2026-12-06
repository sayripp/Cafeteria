package com.cashierpro.model;

// Custom checked exception: dilempar saat jumlah yang diminta melebihi stok produk.
public class StockInsufficientException extends Exception {
    private final Product product;
    private final int requested;

    public StockInsufficientException(Product product, int requested) {
        super("Stok " + product.getName() + " tidak cukup (diminta " + requested
                + ", tersedia " + product.getStock() + ")");
        this.product = product;
        this.requested = requested;
    }

    public Product getProduct() { return product; }
    public int getRequested() { return requested; }
}