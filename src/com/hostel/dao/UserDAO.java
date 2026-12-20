package com.hostel.dao;

import com.hostel.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public boolean deactivateUser(String userId) throws SQLException {
        String sql = "UPDATE users SET is_active = 0 WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<String[]> getAllActiveUsers() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT user_id, full_name, email, role, faculty, intake_period FROM users WHERE is_active = 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("user_id"),
                    rs.getString("full_name"),
                    rs.getString("email"),
                    rs.getString("role"),
                    rs.getString("faculty"),
                    rs.getString("intake_period")
                });
            }
        }
        return list;
    }
}