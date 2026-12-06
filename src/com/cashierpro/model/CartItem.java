package com.cashierpro.model;

public class CartItem {
    private Product product;
    private int qty;

    public CartItem(Product product, int qty) {
        assert product != null : "Produk tidak boleh null";
        assert qty > 0 : "Qty harus lebih dari 0";
        this.product = product;
        this.qty = qty;
    }

    public Product getProduct() { return product; }
    public int getQty() { return qty; }

    public void setQty(int qty) {
        assert qty > 0 : "Qty harus lebih dari 0";
        this.qty = qty;
    }

    public double getSubtotal() {
        return product.getPrice() * qty;
    }
}
