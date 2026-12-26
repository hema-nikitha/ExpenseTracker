package com.hema.expensetracker.model;

// A user who can log in. Stored in users.txt as: username,passwordHash,role
public class User {

    private final String username;
    private final String passwordHash;   // BCrypt hash, never the real password
    private final String role;           // "ADMIN" or "USER"

    public User(String username, String passwordHash, String role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }
}
