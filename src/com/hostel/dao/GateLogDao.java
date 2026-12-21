/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hostel.dao;

import com.hostel.model.LeaveLog;
import com.hostel.model.VisitorLog;
import com.hostel.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.sql.ResultSet;

/**
 *
 * @author USER
 */
public class GateLogDao {

    public boolean insertLeaveLog(LeaveLog leave) throws SQLException {
        String sql = "INSERT INTO leave_logs "
                + "(student_id, destination, departure_time, expected_return, approval_status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, leave.getStudentId());
            pst.setString(2, leave.getDestination());
            pst.setTimestamp(3, Timestamp.valueOf(leave.getDepartureTime()));
            pst.setTimestamp(4, Timestamp.valueOf(leave.getExpectedReturn()));
            pst.setString(5, leave.getApprovalStatus() != null ? leave.getApprovalStatus() : "PENDING");

            return pst.executeUpdate() > 0;
        }
    }

    // 2. SELECT ALL Leave Logs
    public List<LeaveLog> getAllLeaveLogs() throws SQLException {
        List<LeaveLog> list = new ArrayList<>();
        String sql = "SELECT leave_id, student_id, destination, departure_time, "
                + "expected_return, approval_status "
                + "FROM leave_logs ORDER BY leave_id DESC";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement pst = conn.prepareStatement(sql); ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                list.add(mapLeaveLog(rs));
            }
        }
        return list;
    }

    // 3. UPDATE Leave Log
    public boolean updateLeaveLog(LeaveLog leave) throws SQLException {
        String sql = "UPDATE leave_logs SET student_id = ?, destination = ?, "
                + "departure_time = ?, expected_return = ?, approval_status = ? "
                + "WHERE leave_id = ?";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, leave.getStudentId());
            pst.setString(2, leave.getDestination());
            pst.setTimestamp(3, Timestamp.valueOf(leave.getDepartureTime()));
            pst.setTimestamp(4, Timestamp.valueOf(leave.getExpectedReturn()));
            pst.setString(5, leave.getApprovalStatus());
            pst.setInt(6, leave.getLeaveId());

            return pst.executeUpdate() > 0;
        }
    }

    // 4. DELETE Leave Log
    public boolean deleteLeaveLog(int leaveId) throws SQLException {
        String sql = "DELETE FROM leave_logs WHERE leave_id = ?";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, leaveId);
            return pst.executeUpdate() > 0;
        }
    }

    // Helper: map ResultSet row to LeaveLog
    private LeaveLog mapLeaveLog(ResultSet rs) throws SQLException {
        Timestamp depTs = rs.getTimestamp("departure_time");
        Timestamp retTs = rs.getTimestamp("expected_return");

        LocalDateTime departureTime = (depTs != null) ? depTs.toLocalDateTime() : null;
        LocalDateTime expectedReturn = (retTs != null) ? retTs.toLocalDateTime() : null;

        return new LeaveLog(
                rs.getInt("leave_id"),
                rs.getString("student_id"),
                rs.getString("destination"),
                departureTime,
                expectedReturn,
                rs.getString("approval_status")
        );
    }

    // =========================================================
    // VISITOR LOGS (table: visitor_logs)
    // =========================================================
    // 1. INSERT Visitor Log (check_in defaults to current_timestamp() if null, check_out can be null)
    public boolean insertVisitorLog(VisitorLog visitor) throws SQLException {
        String sql = "INSERT INTO visitor_logs "
                + "(student_id, visitor_name, nic_number, purpose, check_in, check_out) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, visitor.getStudent_id());
            pst.setString(2, visitor.getVisitor_name());
            pst.setString(3, visitor.getNic_number());
            pst.setString(4, visitor.getPurpose());

            LocalDateTime checkIn = (visitor.getCheck_in() != null)
                    ? visitor.getCheck_in() : LocalDateTime.now();
            pst.setTimestamp(5, Timestamp.valueOf(checkIn));

            if (visitor.getCheck_out() != null) {
                pst.setTimestamp(6, Timestamp.valueOf(visitor.getCheck_out()));
            } else {
                pst.setNull(6, Types.TIMESTAMP);
            }

            return pst.executeUpdate() > 0;
        }
    }

    // 2. SELECT ALL Visitor Logs
    public List<VisitorLog> getAllVisitorLogs() throws SQLException {
        List<VisitorLog> list = new ArrayList<>();
        String sql = "SELECT visitor_id, student_id, visitor_name, nic_number, "
                + "purpose, check_in, check_out "
                + "FROM visitor_logs ORDER BY visitor_id DESC";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement pst = conn.prepareStatement(sql); ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                list.add(mapVisitorLog(rs));
            }
        }
        return list;
    }

    // 3. UPDATE Visitor Log
    public boolean updateVisitorLog(VisitorLog visitor) throws SQLException {
        String sql = "UPDATE visitor_logs SET student_id = ?, visitor_name = ?, "
                + "nic_number = ?, purpose = ?, check_in = ?, check_out = ? "
                + "WHERE visitor_id = ?";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, visitor.getStudent_id());
            pst.setString(2, visitor.getVisitor_name());
            pst.setString(3, visitor.getNic_number());
            pst.setString(4, visitor.getPurpose());
            pst.setTimestamp(5, Timestamp.valueOf(visitor.getCheck_in()));

            if (visitor.getCheck_out() != null) {
                pst.setTimestamp(6, Timestamp.valueOf(visitor.getCheck_out()));
            } else {
                pst.setNull(6, Types.TIMESTAMP);
            }

            return pst.executeUpdate() > 0;
        }
    }

    // 4. DELETE Visitor Log
    public boolean deleteVisitorLog(int visitorId) throws SQLException {
        String sql = "DELETE FROM visitor_logs WHERE visitor_id = ?";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, visitorId);
            return pst.executeUpdate() > 0;
        }
    }

    // Helper: map ResultSet row to VisitorLog
    private VisitorLog mapVisitorLog(ResultSet rs) throws SQLException {
        Timestamp inTs = rs.getTimestamp("check_in");
        Timestamp outTs = rs.getTimestamp("check_out");

        LocalDateTime checkIn = (inTs != null) ? inTs.toLocalDateTime() : null;
        LocalDateTime checkOut = (outTs != null) ? outTs.toLocalDateTime() : null;

        return new VisitorLog(
                rs.getString("student_id"),
                rs.getString("visitor_name"),
                rs.getString("nic_number"),
                rs.getString("purpose"),
                checkIn,
                checkOut
        );
    }

    public List<String[]> getCurrentlyOutStudents() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT u.user_id, u.full_name, l.destination, "
                + "l.departure_time, l.expected_return "
                + "FROM leave_logs l "
                + "JOIN users u ON l.student_id = u.user_id "
                + "WHERE u.role = 'STUDENT' AND u.is_active = 1 "
                + "AND l.approval_status = 'APPROVED' "
                + "AND NOW() BETWEEN l.departure_time AND l.expected_return "
                + "ORDER BY l.expected_return ASC";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement pst = conn.prepareStatement(sql); ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("user_id"),
                    rs.getString("full_name"),
                    rs.getString("destination"),
                    String.valueOf(rs.getTimestamp("departure_time")),
                    String.valueOf(rs.getTimestamp("expected_return"))
                });
            }
        }
        return list;
    }

    public List<String[]> getCurrentlyInStudents() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT u.user_id, u.full_name, u.email "
                + "FROM users u "
                + "WHERE u.role = 'STUDENT' AND u.is_active = 1 "
                + "AND u.user_id NOT IN ("
                + "    SELECT l.student_id FROM leave_logs l "
                + "    WHERE l.approval_status = 'APPROVED' "
                + "    AND NOW() BETWEEN l.departure_time AND l.expected_return"
                + ") "
                + "ORDER BY u.user_id ASC";

        try (Connection conn = DBConnection.getConnection(); 
                PreparedStatement pst = conn.prepareStatement(sql); 
                ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("user_id"),
                    rs.getString("full_name"),
                    rs.getString("email")
                });
            }
        }
        return list;
    }
}
