package com.parking.model;

/**
 * Domain model representing a registered system user.
 * Intentionally kept as a plain data class — no business logic here.
 */
public class User {

    private int userId;
    private String username;
    private String password; // stored as a SHA-256 hash
    private Role role;

    public User() {}

    public User(int userId, String username, String password, Role role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // --- Getters & Setters ---

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "User{userId=" + userId
                + ", username='" + username + "'"
                + ", role=" + role + "}";
    }
}
