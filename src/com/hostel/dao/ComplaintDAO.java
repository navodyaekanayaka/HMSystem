package com.hostel.dao;

import com.hostel.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComplaintDAO {

    public boolean addComplaint(String studentId, String category, String description) throws SQLException {
        String sql = "INSERT INTO complaints (student_id, category, description, status) VALUES (?, ?, ?, 'PENDING')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            stmt.setString(2, category);
            stmt.setString(3, description);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateComplaintStatus(int complaintId, String status) throws SQLException {
        String sql = "UPDATE complaints SET status = ? WHERE complaint_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, complaintId);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<String[]> getComplaintsByStatus(String status) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT complaint_id, student_id, category, description, status FROM complaints WHERE status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new String[]{
                        String.valueOf(rs.getInt("complaint_id")),
                        rs.getString("student_id"),
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getString("status")
                    });
                }
            }
        }
        return rows;
    }
}