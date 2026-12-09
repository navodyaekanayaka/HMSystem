package com.hostel.model;

public abstract class User {
    private String userId;
    private String fullName;
    private String email;
    private String role;
    private String phone;
    private boolean active;

    public User(String userId, String fullName, String email, String role, String phone, boolean active) {
        this.userId = userId;
        setFullName(fullName);
        setEmail(email);
        this.role = role;
        setPhone(phone);
        this.active = active;
    }

    public String getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getPhone() { return phone; }
    public boolean isActive() { return active; }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        this.fullName = fullName.trim();
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        this.email = email.trim();
    }

    public void setPhone(String phone) {
        if (phone == null || !phone.matches("^0[0-9]{9}$")) {
            throw new IllegalArgumentException("Invalid phone number (must be 10 digits starting with 0).");
        }
        this.phone = phone.trim();
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public abstract String getDashboardTitle();
}