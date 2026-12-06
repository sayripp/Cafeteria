package com.cashierpro.model;

public abstract class User {
    protected String username;

    public User(String username) {
        assert username != null && !username.trim().isEmpty() : "Username tidak boleh kosong";
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public abstract String getRole();
    public abstract boolean canManageProducts();

    public String getDisplayLabel() {
        return getRole() + ": " + username;
    }
}
