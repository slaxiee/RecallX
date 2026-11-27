package com.recallx.model;

import java.time.LocalDateTime;

public abstract class User {
    protected int userId;
    protected String fullName;
    protected String email;
    protected String password;
    protected String accountStatus;
    protected LocalDateTime dateRegistered;
    protected LocalDateTime lastLogin;

    public User() {}

    public User(int userId, String fullName, String email, String password, String accountStatus) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.accountStatus = accountStatus;
    }

    public boolean login() { return "Active".equalsIgnoreCase(this.accountStatus); }
    public void logout() {}

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }
    public LocalDateTime getDateRegistered() { return dateRegistered; }
    public void setDateRegistered(LocalDateTime dateRegistered) { this.dateRegistered = dateRegistered; }
    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }
}
