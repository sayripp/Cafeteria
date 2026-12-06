package com.cashierpro.model;

public class CashierUser extends User {
    public CashierUser(String username) {
        super(username);
    }

    @Override
    public String getRole() {
        return "Kasir";
    }

    @Override
    public boolean canManageProducts() {
        return false;
    }
}
