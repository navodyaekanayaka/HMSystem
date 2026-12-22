package com.hostel.dao;

import com.hostel.util.DBConnection;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    private String hashPassword(String plainPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new RuntimeException("SHA-256 algorithm not found", ex);
        }
    }

    public String[] loginByRoleId(String roleSpecificId, String password) throws SQLException {
        String sql = "SELECT user_id, full_name, email, role, "
                   + "COALESCE(reg_no, warden_id, staff_id) AS role_id, hostel_id "
                   + "FROM users "
                   + "WHERE is_active = 1 "
                   + "AND password = ? "
                   + "AND (reg_no = ? OR warden_id = ? OR staff_id = ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String cleanId = roleSpecificId.trim();
            String hashedPassword = hashPassword(password);

            stmt.setString(1, hashedPassword);
            stmt.setString(2, cleanId);
            stmt.setString(3, cleanId);
            stmt.setString(4, cleanId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new String[]{
                        rs.getString("user_id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getString("role_id"),
                        rs.getString("hostel_id")
                    };
                }
            }
        }
        return null;
    }

    public boolean isRoleIdExists(String role, String roleSpecificId) throws SQLException {
        String column;
        if ("STUDENT".equalsIgnoreCase(role)) {
            column = "reg_no";
        } else if ("WARDEN".equalsIgnoreCase(role)) {
            column = "warden_id";
        } else if ("STAFF".equalsIgnoreCase(role)) {
            column = "staff_id";
        } else {
            return false;
        }

        String sql = "SELECT COUNT(*) FROM users WHERE " + column + " = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, roleSpecificId.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean registerUser(String userId, String fullName, String email, String password,
                                String role, String phone, String roleSpecificId,
                                String faculty, String intakePeriod, String tradeSkill,
                                String hostelId) throws SQLException {

        String sql = "INSERT INTO users "
                   + "(user_id, full_name, email, password, role, phone, reg_no, warden_id, staff_id, "
                   + "faculty, intake_period, trade_skill, hostel_id, is_active) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, TRUE)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, userId);
            stmt.setString(2, fullName);
            stmt.setString(3, email);
            stmt.setString(4, hashPassword(password));
            stmt.setString(5, role.toUpperCase());
            stmt.setString(6, phone);

            if ("STUDENT".equalsIgnoreCase(role)) {
                stmt.setString(7, roleSpecificId.trim());
                stmt.setNull(8, Types.VARCHAR);
                stmt.setNull(9, Types.VARCHAR);
            } else if ("WARDEN".equalsIgnoreCase(role)) {
                stmt.setNull(7, Types.VARCHAR);
                stmt.setString(8, roleSpecificId.trim());
                stmt.setNull(9, Types.VARCHAR);
            } else if ("STAFF".equalsIgnoreCase(role)) {
                stmt.setNull(7, Types.VARCHAR);
                stmt.setNull(8, Types.VARCHAR);
                stmt.setString(9, roleSpecificId.trim());
            } else {
                stmt.setNull(7, Types.VARCHAR);
                stmt.setNull(8, Types.VARCHAR);
                stmt.setNull(9, Types.VARCHAR);
            }

            if (faculty == null || faculty.trim().isEmpty()) {
                stmt.setNull(10, Types.VARCHAR);
            } else {
                stmt.setString(10, faculty.trim());
            }

            if (intakePeriod == null || intakePeriod.trim().isEmpty()) {
                stmt.setNull(11, Types.VARCHAR);
            } else {
                stmt.setString(11, intakePeriod.trim());
            }

            if (tradeSkill == null || tradeSkill.trim().isEmpty()) {
                stmt.setNull(12, Types.VARCHAR);
            } else {
                stmt.setString(12, tradeSkill.trim());
            }

            if (hostelId == null || hostelId.trim().isEmpty()) {
                stmt.setNull(13, Types.VARCHAR);
            } else {
                stmt.setString(13, hostelId.trim());
            }

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deactivateUser(String userId) throws SQLException {
        String sql = "UPDATE users SET is_active = 0 WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean assignHostelToUser(String userId, String hostelId) throws SQLException {
        String sql = "UPDATE users SET hostel_id = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, hostelId);
            stmt.setString(2, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<String[]> getAllActiveUsers() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT user_id, full_name, email, role, "
                   + "COALESCE(reg_no, warden_id, staff_id, 'N/A') AS role_id, "
                   + "faculty, intake_period, hostel_id "
                   + "FROM users WHERE is_active = 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("user_id"),
                    rs.getString("full_name"),
                    rs.getString("email"),
                    rs.getString("role"),
                    rs.getString("role_id"),
                    rs.getString("faculty"),
                    rs.getString("intake_period"),
                    rs.getString("hostel_id")
                });
            }
        }
        return list;
    }

    public List<String[]> getStudentsByHostel(String hostelId) throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT user_id, full_name, reg_no, email, faculty, intake_period FROM users "
                   + "WHERE is_active = 1 AND role = 'STUDENT' AND hostel_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, hostelId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                        rs.getString("user_id"),
                        rs.getString("full_name"),
                        rs.getString("reg_no"),
                        rs.getString("email"),
                        rs.getString("faculty"),
                        rs.getString("intake_period")
                    });
                }
            }
        }
        return list;
    }
}