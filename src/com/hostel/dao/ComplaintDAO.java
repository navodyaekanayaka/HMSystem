package com.hostel.dao;

import com.hostel.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ComplaintDAO {

    public boolean addComplaint(String studentId, boolean isAnonymous, String hostelId, String category, String description) throws SQLException {
        String sql = "INSERT INTO complaints (student_id, hostel_id, is_anonymous, category, description, status) "
                   + "VALUES (?, ?, ?, ?, ?, 'PENDING')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (isAnonymous || studentId == null || studentId.trim().isEmpty()) {
                stmt.setNull(1, Types.VARCHAR);
                stmt.setString(2, hostelId);
                stmt.setBoolean(3, true);
            } else {
                stmt.setString(1, studentId.trim());
                stmt.setString(2, hostelId);
                stmt.setBoolean(3, false);
            }
            stmt.setString(4, category);
            stmt.setString(5, description);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean addComplaint(String studentId, String hostelId, String category, String description) throws SQLException {
        return addComplaint(studentId, false, hostelId, category, description);
    }

    public boolean addComplaint(String studentId, boolean isAnonymous, String category, String description) throws SQLException {
        return addComplaint(studentId, isAnonymous, null, category, description);
    }

    public boolean updateComplaintStatus(int complaintId, String status) throws SQLException {
        String findSql = "SELECT student_id, is_anonymous, category FROM complaints WHERE complaint_id = ?";
        String updateSql = "UPDATE complaints SET status = ? WHERE complaint_id = ?";
        String notifSql = "INSERT INTO notifications (student_id, title, message, notification_type) "
                        + "VALUES (?, ?, ?, 'COMPLAINT_RESOLVED')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            String studentId = null;
            boolean isAnonymous = false;
            String category = "";

            try (PreparedStatement findStmt = conn.prepareStatement(findSql)) {
                findStmt.setInt(1, complaintId);
                try (ResultSet rs = findStmt.executeQuery()) {
                    if (rs.next()) {
                        studentId = rs.getString("student_id");
                        isAnonymous = rs.getBoolean("is_anonymous");
                        category = rs.getString("category");
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            try (PreparedStatement updStmt = conn.prepareStatement(updateSql)) {
                updStmt.setString(1, status);
                updStmt.setInt(2, complaintId);
                updStmt.executeUpdate();
            }

            if (("SOLVED".equalsIgnoreCase(status) || "RESOLVED".equalsIgnoreCase(status))
                    && !isAnonymous && studentId != null && !studentId.isEmpty()) {
                try (PreparedStatement notifStmt = conn.prepareStatement(notifSql)) {
                    notifStmt.setString(1, studentId);
                    notifStmt.setString(2, "Complaint Resolved (#" + complaintId + ")");
                    notifStmt.setString(3, "Your complaint regarding '" + category + "' has been marked as " + status + ".");
                    notifStmt.executeUpdate();
                }
            }

            conn.commit();
            return true;
        }
    }

    public List<String[]> getComplaintsByHostelAndStatus(String hostelId, String status) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT complaint_id, student_id, is_anonymous, category, description, status "
                   + "FROM complaints WHERE hostel_id = ? AND status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, hostelId);
            stmt.setString(2, status);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    boolean isAnon = rs.getBoolean("is_anonymous");
                    String displayStudent = (isAnon || rs.getString("student_id") == null)
                            ? "Anonymous"
                            : rs.getString("student_id");

                    rows.add(new String[]{
                        String.valueOf(rs.getInt("complaint_id")),
                        displayStudent,
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getString("status")
                    });
                }
            }
        }
        return rows;
    }

    public List<String[]> getComplaintsByStatus(String status) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT complaint_id, student_id, is_anonymous, category, description, status "
                   + "FROM complaints WHERE status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    boolean isAnon = rs.getBoolean("is_anonymous");
                    String displayStudent = (isAnon || rs.getString("student_id") == null)
                            ? "Anonymous"
                            : rs.getString("student_id");

                    rows.add(new String[]{
                        String.valueOf(rs.getInt("complaint_id")),
                        displayStudent,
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