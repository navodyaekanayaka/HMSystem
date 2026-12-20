package com.hostel.dao;

import com.hostel.model.LeaveLog;
import com.hostel.model.VisitorLog;
import com.hostel.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GateLogDAO {

    public boolean submitLeave(LeaveLog log) throws SQLException {
        String sql = "INSERT INTO leave_logs (student_id, destination, departure_time, expected_return, approval_status) VALUES (?, ?, ?, ?, 'PENDING')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, log.getStudentId());
            stmt.setString(2, log.getDestination());
            stmt.setTimestamp(3, Timestamp.valueOf(log.getDepartureTime()));
            stmt.setTimestamp(4, Timestamp.valueOf(log.getExpectedReturn()));
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean logVisitorCheckIn(VisitorLog v) throws SQLException {
        String sql = "INSERT INTO visitor_logs (student_id, visitor_name, nic_number, purpose, check_in) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, v.getStudentId());
            stmt.setString(2, v.getVisitorName());
            stmt.setString(3, v.getNicNumber());
            stmt.setString(4, v.getPurpose());
            stmt.setTimestamp(5, Timestamp.valueOf(v.getCheckIn()));
            return stmt.executeUpdate() > 0;
        }
    }

    public List<String> getMonthlyVisitorAuditRows() throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT visitor_id, student_id, visitor_name, nic_number, check_in, check_out FROM visitor_logs";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(String.format("ID: %d | Student: %s | Visitor: %s (%s) | In: %s | Out: %s",
                        rs.getInt("visitor_id"),
                        rs.getString("student_id"),
                        rs.getString("visitor_name"),
                        rs.getString("nic_number"),
                        rs.getTimestamp("check_in"),
                        rs.getTimestamp("check_out")));
            }
        }
        return rows;
    }
}