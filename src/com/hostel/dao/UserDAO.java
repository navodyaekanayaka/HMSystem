package com.hostel.dao;

import com.hostel.model.AdministrativeStaff;
import com.hostel.model.Student;
import com.hostel.model.User;
import com.hostel.model.Warden;
import com.hostel.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object for the users table.
 * All JDBC code for users is kept here.
 */
public class UserDAO {

        /**
     * Logs a user in using (user id OR email) and password.
     * Only ACTIVE accounts are allowed. Returns null when no match is found.
     */
    public User authenticate(String loginId, String password) throws SQLException {
        String sql = "SELECT * FROM users "
                   + "WHERE (user_id = ? OR email = ?) AND password = ? AND is_active = TRUE";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, loginId);
            ps.setString(2, loginId);
            ps.setString(3, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }
    /**
     * Converts one database row into the correct User subclass (polymorphism).
     */
    private User mapRow(ResultSet rs) throws SQLException {
        String userId = rs.getString("user_id");
        String fullName = rs.getString("full_name");
        String email = rs.getString("email");
        String phone = rs.getString("phone");
        boolean active = rs.getBoolean("is_active");
        String role = rs.getString("role");

        switch (role) {
            case "WARDEN":
                return new Warden(userId, fullName, email, phone, active);
            case "STUDENT":
                return new Student(userId, fullName, email, phone, active,
                        rs.getString("reg_no"),
                        rs.getString("faculty"),
                        rs.getString("intake_period"));
            default: // "STAFF"
                return new AdministrativeStaff(userId, fullName, email, phone, active);
        }
    }
}