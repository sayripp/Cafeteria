package com.cashierpro.model;

public class AdminUser extends User {
    public AdminUser(String username) {
        super(username);
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    @Override
    public boolean canManageProducts() {
        return true;
    }
}
