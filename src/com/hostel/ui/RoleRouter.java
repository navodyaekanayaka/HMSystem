package com.hostel.ui;

import com.hostel.exception.UnauthorizedAccessException;
import com.hostel.model.User;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class RoleRouter {

    public static void routeToDashboard(User user, JFrame currentFrame) {
        if (user == null || !user.isActive()) {
            JOptionPane.showMessageDialog(currentFrame,
                    "Account is inactive or invalid.",
                    "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String rawRole = user.getRole();
        if (rawRole == null || rawRole.trim().isEmpty()) {
            JOptionPane.showMessageDialog(currentFrame,
                    "User role is missing or invalid.",
                    "Unauthorized Access", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String role = rawRole.toUpperCase().trim();
            JFrame nextFrame;

            switch (role) {
                case "WARDEN":
                    nextFrame = new WardenDashboardFrame();
                    break;
                case "ADMINISTRATIVE":
                case "ADMIN":
                case "STAFF":
                    nextFrame = new AdminDashboardFrame();
                    break;
                case "STUDENT":
                    String userId = user.getUserId();
                    if (userId == null || userId.trim().isEmpty()) {
                        throw new UnauthorizedAccessException("Student ID is missing for this account.");
                    }
                    nextFrame = new StudentDashboardFrame(userId.trim());
                    break;
                default:
                    throw new UnauthorizedAccessException("Unknown role: " + role);
            }

            SwingUtilities.invokeLater(() -> {
                nextFrame.setLocationRelativeTo(null);
                nextFrame.setVisible(true);
                if (currentFrame != null) {
                    currentFrame.dispose();
                }
            });

        } catch (UnauthorizedAccessException ex) {
            JOptionPane.showMessageDialog(currentFrame,
                    ex.getMessage(),
                    "Unauthorized Access", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(currentFrame,
                    "Failed to open dashboard: " + ex.getMessage(),
                    "Navigation Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}