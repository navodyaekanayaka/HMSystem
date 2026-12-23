package com.hostel.model;

public class Admin extends User {
    public Admin(String userId, String fullName, String email, String phone, boolean active) {
        super(userId, fullName, email, "ADMIN", phone, active);
    }

    @Override
    public String getDashboardTitle() {
        return "System Administration Dashboard - " + getFullName();
    }
}