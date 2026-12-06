package com.cashierpro.model;

// Observer: pihak yang ingin tahu saat isi pesanan berubah (Interface + Abstraction)
public interface CartListener {
    void cartChanged();
}
