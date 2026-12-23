package com.hostel.dao;

import com.hostel.model.AdministrativeStaff;
import com.hostel.model.Student;
import com.hostel.model.User;
import com.hostel.model.Warden;
import com.hostel.util.DBConnection;

import com.hostel.util.DBConnection;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.hostel.exception.DuplicateRecordException;
import java.sql.SQLIntegrityConstraintViolationException;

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
        /**
     * Returns every user in the system (used by the Warden's user table).
     */
    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY user_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapRow(rs));
            }
        }
        return users;
    }

    /**
     * Deactivates a user (soft delete). The record stays in the database.
     * Returns true if a user was updated.
     */
    public boolean deactivateUser(String userId) throws SQLException {
        String sql = "UPDATE users SET is_active = FALSE WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, userId);
            return ps.executeUpdate() > 0;
        }
    }
        /**
     * Adds a new user. The password is passed separately because the
     * User model does not store it.
     * Throws DuplicateRecordException if the user id, email or reg no already exists.
     */
    public void addUser(User user, String password)
            throws DuplicateRecordException, SQLException {

        String sql = "INSERT INTO users (user_id, full_name, email, password, role, phone, "
                   + "reg_no, faculty, intake_period, is_active) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        // Decide the database role and the student-only fields
        String dbRole;
        String regNo = null;
        String faculty = null;
        String intakePeriod = null;

        if (user instanceof Student) {
            Student student = (Student) user;
            dbRole = "STUDENT";
            regNo = student.getRegNo();
            faculty = student.getFaculty();
            intakePeriod = student.getAcademicYear();
        } else if (user instanceof Warden) {
            dbRole = "WARDEN";
        } else {
            dbRole = "STAFF";
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getUserId());
            ps.setString(2, user.getFullName());
            ps.setString(3, user.getEmail());
            ps.setString(4, password);
            ps.setString(5, dbRole);
            ps.setString(6, user.getPhone());
            ps.setString(7, regNo);
            ps.setString(8, faculty);
            ps.setString(9, intakePeriod);
            ps.setBoolean(10, user.isActive());

            ps.executeUpdate();

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DuplicateRecordException(
                    "User ID, email or registration number already exists.");
        }
    }
        /**
     * Updates an existing user's details. The user id and role are never changed.
     * Throws DuplicateRecordException if the new email or reg no belongs to someone else.
     * Returns true if a user was updated.
     */
    public boolean updateUser(User user) throws DuplicateRecordException, SQLException {
        String sql = "UPDATE users SET full_name = ?, email = ?, phone = ?, "
                   + "reg_no = ?, faculty = ?, intake_period = ? WHERE user_id = ?";

        // Student-only fields (stay NULL for other roles)
        String regNo = null;
        String faculty = null;
        String intakePeriod = null;

        if (user instanceof Student) {
            Student student = (Student) user;
            regNo = student.getRegNo();
            faculty = student.getFaculty();
            intakePeriod = student.getAcademicYear();
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, regNo);
            ps.setString(5, faculty);
            ps.setString(6, intakePeriod);
            ps.setString(7, user.getUserId());

            return ps.executeUpdate() > 0;

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DuplicateRecordException(
                    "Email or registration number already belongs to another user.");
        }
    }
      /**
     * Finds one user by user id (used to fill the Edit form).
     * Returns null when no such user exists.
     */
    public User findById(String userId) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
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