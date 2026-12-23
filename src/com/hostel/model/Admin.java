package com.hostel.model;

public class Admin extends User {

    public Admin(String userId, String fullName, String email, String phone, boolean active) {
        super(userId, fullName, email, phone, active);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}