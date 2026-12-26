package com.hostel.dao;

import com.hostel.model.Notification;
import com.hostel.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    /**
     * Send a notification to a specific student (e.g., complaint resolved).
     */
    public boolean sendNotificationToStudent(String studentId, String title, String message, String type) throws SQLException {
        String sql = "INSERT INTO notifications (student_id, title, message, notification_type) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            stmt.setString(2, title);
            stmt.setString(3, message);
            stmt.setString(4, type);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Broadcast a notification to ALL students (e.g., gate closing time extended).
     */
    public boolean broadcastToAllStudents(String title, String message, String type) throws SQLException {
        String sql = "INSERT INTO notifications (student_id, title, message, notification_type) VALUES (NULL, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, title);
            stmt.setString(2, message);
            stmt.setString(3, type);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Fetch notifications for a student (both personal and broadcast notifications).
     */
    public List<Notification> getNotificationsForStudent(String studentId) throws SQLException {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT notification_id, student_id, title, message, notification_type, is_read, created_at "
                   + "FROM notifications WHERE student_id = ? OR student_id IS NULL "
                   + "ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Notification(
                        rs.getInt("notification_id"),
                        rs.getString("student_id"),
                        rs.getString("title"),
                        rs.getString("message"),
                        rs.getString("notification_type"),
                        rs.getBoolean("is_read"),
                        rs.getTimestamp("created_at")
                    ));
                }
            }
        }
        return list;
    }

    public boolean markAsRead(int notificationId) throws SQLException {
        String sql = "UPDATE notifications SET is_read = 1 WHERE notification_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, notificationId);
            return stmt.executeUpdate() > 0;
        }
    }
}