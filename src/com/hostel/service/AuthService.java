package com.hostel.service;

import com.hostel.dao.UserDAO;
import com.hostel.exception.InvalidInputException;
import com.hostel.exception.UnauthorizedAccessException;
import com.hostel.model.Admin;
import com.hostel.model.User;
import com.hostel.ui.AdminDashboardFrame;
import java.sql.SQLException;

public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public User login(String email, String password)
            throws InvalidInputException, UnauthorizedAccessException, SQLException {

        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new InvalidInputException("Email and password are required.");
        }

        User user = userDAO.authenticate(email.trim(), password);
        if (user == null) {
            throw new UnauthorizedAccessException("Invalid email, password, or inactive account.");
        }

        return user;
    }

    public String resolveRoleTarget(User user) throws UnauthorizedAccessException {
        if (user == null || user.getRole() == null) {
            throw new UnauthorizedAccessException("User role not found.");
        }

        if (user instanceof Admin) {
            return "ADMIN_DASHBOARD";
        }
        
        String role = user.getRole().trim().toUpperCase();
        switch (role) {
        case "ADMIN":
            return "ADMIN_DASHBOARD";
        case "WARDEN":
            return "WARDEN_DASHBOARD";
        case "STUDENT":
            return "STUDENT_DASHBOARD";
        default:
            throw new UnauthorizedAccessException("Unsupported role: " + role);
    }
    }
}
