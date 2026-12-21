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
}