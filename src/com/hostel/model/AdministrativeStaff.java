package com.hostel.model;

public class AdministrativeStaff extends User {
    public AdministrativeStaff(String userId, String fullName, String email, String phone, boolean active) {
        super(userId, fullName, email, "ADMINISTRATIVE", phone, active);
    }

    @Override
    public String getDashboardTitle() {
        return "Hostel Administrative Dashboard - " + getFullName();
    }
}