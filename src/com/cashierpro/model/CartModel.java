package com.cashierpro.model;

import java.util.*;

// Logika pesanan murni (tanpa javax.swing). Satu-satunya sumber data qty.
// Observer: CartModel memberi tahu semua CartListener setiap ada perubahan.
public class CartModel {
    private final ArrayList<CartItem> items = new ArrayList<>();
    private final ArrayList<CartListener> listeners = new ArrayList<>();

    public void addListener(CartListener l) {
        listeners.add(l);
    }

    public void removeListener(CartListener l) {
        listeners.remove(l);
    }

    private void fireChanged() {
        for (CartListener l : new ArrayList<>(listeners)) {
            l.cartChanged();
        }
    }

    private CartItem find(Product p) {
        for (CartItem ci : items) {
            if (ci.getProduct().getCode().equals(p.getCode())) return ci;
        }
        return null;
    }

    // Tambah 1; false bila stok tidak cukup
    public boolean add(Product p) {
        return increment(p);
    }

    public boolean increment(Product p) {
        return setQty(p, getQty(p) + 1);
    }

    public boolean decrement(Product p) {
        return setQty(p, getQty(p) - 1);
    }

    // q <= 0 menghapus item; false bila q melebihi stok.
    // Stok hanya DIVALIDASI di sini, pengurangan stok terjadi saat checkout.
    public boolean setQty(Product p, int q) {
        CartItem ci = find(p);
        if (q <= 0) {
            if (ci != null) {
                items.remove(ci);
                fireChanged();
            }
            return true;
        }
        if (q > p.getStock()) return false;
        if (ci == null) {
            items.add(new CartItem(p, q));
            fireChanged();
        } else if (ci.getQty() != q) {
            ci.setQty(q);
            fireChanged();
        }
        return true;
    }

    public void remove(Product p) {
        setQty(p, 0);
    }

    public void clear() {
        if (items.isEmpty()) return;
        items.clear();
        fireChanged();
    }

    public int getQty(Product p) {
        CartItem ci = find(p);
        return ci == null ? 0 : ci.getQty();
    }

    public int getTotalQty() {
        int sum = 0;
        for (CartItem ci : items) sum += ci.getQty();
        return sum;
    }

    public double getSubtotal() {
        double sum = 0;
        for (CartItem ci : items) sum += ci.getSubtotal();
        return sum;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    // Salinan list (objek CartItem dipakai bersama dengan Transaction, jadi jangan diubah setelah checkout)
    public ArrayList<CartItem> getItems() {
        return new ArrayList<>(items);
    }
}
