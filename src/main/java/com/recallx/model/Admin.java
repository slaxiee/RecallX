package com.recallx.model;

public class Admin extends User {
    private String adminRole;
    public Admin() {}
    public Admin(int userId, String fullName, String email, String password, String accountStatus, String adminRole) {
        super(userId, fullName, email, password, accountStatus);
        this.adminRole = adminRole;
    }
    public String getAdminRole() { return adminRole; }
    public void setAdminRole(String adminRole) { this.adminRole = adminRole; }
}
