package com.hostel.model;

public class Warden extends User {
    public Warden(String userId, String fullName, String email, String phone, boolean active) {
        super(userId, fullName, email, "WARDEN", phone, active);
    }

    @Override
    public String getDashboardTitle() {
        return "Warden Administration Dashboard - " + getFullName();
    }
}