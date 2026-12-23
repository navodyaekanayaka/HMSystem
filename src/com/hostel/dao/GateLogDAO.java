package com.hostel.dao;

import com.hostel.model.LeaveLog;
import com.hostel.model.VisitorLog;
import com.hostel.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class GateLogDAO {
    

    public List<LeaveLog> getAllLeaveLogs() throws SQLException {
        List<LeaveLog> list = new ArrayList<>();
        String sql = "SELECT leave_id, student_id, destination, departure_time, expected_return, approval_status "
                   + "FROM leave_logs ORDER BY departure_time DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Timestamp depTs = rs.getTimestamp("departure_time");
                Timestamp retTs = rs.getTimestamp("expected_return");
                list.add(new LeaveLog(
                    rs.getInt("leave_id"),
                    rs.getString("student_id"),
                    rs.getString("destination"),
                    depTs != null ? depTs.toLocalDateTime() : null,
                    retTs != null ? retTs.toLocalDateTime() : null,
                    rs.getString("approval_status")
                ));
            }
        }
        return list;
    }

    public List<VisitorLog> getAllVisitorLogs() throws SQLException {
        List<VisitorLog> list = new ArrayList<>();
        String sql = "SELECT visitor_id, student_id, visitor_name, nic_number, purpose, check_in, check_out "
                   + "FROM visitor_logs ORDER BY check_in DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Timestamp inTs = rs.getTimestamp("check_in");
                Timestamp outTs = rs.getTimestamp("check_out");
                list.add(new VisitorLog(
                    rs.getInt("visitor_id"),
                    rs.getString("student_id"),
                    rs.getString("visitor_name"),
                    rs.getString("nic_number"),
                    rs.getString("purpose"),
                    inTs != null ? inTs.toLocalDateTime() : null,
                    outTs != null ? outTs.toLocalDateTime() : null
                ));
            }
        }
        return list;
    }

    
    public boolean addLeaveLog(String studentId, String destination, java.time.LocalDateTime departureTime, java.time.LocalDateTime expectedReturn) throws SQLException {
    String sql = "INSERT INTO leave_logs (student_id, destination, departure_time, expected_return, approval_status) "
               + "VALUES (?, ?, ?, ?, 'APPROVED')";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, studentId);
        stmt.setString(2, destination);
        stmt.setTimestamp(3, Timestamp.valueOf(departureTime));
        stmt.setTimestamp(4, Timestamp.valueOf(expectedReturn));
        return stmt.executeUpdate() > 0;
    }
}

public boolean addVisitorLog(String studentId, String visitorName, String nicNumber, String purpose,
                             java.time.LocalDateTime checkIn, java.time.LocalDateTime checkOut) throws SQLException {
    String sql = "INSERT INTO visitor_logs (student_id, visitor_name, nic_number, purpose, check_in, check_out) "
               + "VALUES (?, ?, ?, ?, ?, ?)";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, studentId);
        stmt.setString(2, visitorName);
        stmt.setString(3, nicNumber);
        stmt.setString(4, purpose);
        stmt.setTimestamp(5, Timestamp.valueOf(checkIn));
        stmt.setTimestamp(6, checkOut != null ? Timestamp.valueOf(checkOut) : null);
        return stmt.executeUpdate() > 0;
    }
}

    public boolean setDefaultGateTimes(String hostelId, String blockName, LocalTime openTime, LocalTime closeTime, String wardenId) throws SQLException {
        String sql = "INSERT INTO hostel_gate_settings (hostel_id, block_name, default_open_time, default_close_time, updated_by) "
                   + "VALUES (?, ?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE default_open_time = VALUES(default_open_time), "
                   + "default_close_time = VALUES(default_close_time), updated_by = VALUES(updated_by)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, hostelId);
            stmt.setString(2, blockName);
            stmt.setTime(3, Time.valueOf(openTime));
            stmt.setTime(4, Time.valueOf(closeTime));
            stmt.setString(5, wardenId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean extendGateClosingTime(String hostelId, String blockName, LocalDate eventDate, LocalTime extendedCloseTime,
                                         String reason, String wardenId) throws SQLException {
        String updateSql = "INSERT INTO hostel_gate_settings "
                         + "(hostel_id, block_name, default_open_time, default_close_time, extended_close_time, extension_date, extension_reason, updated_by) "
                         + "VALUES (?, ?, '05:00:00', '20:30:00', ?, ?, ?, ?) "
                         + "ON DUPLICATE KEY UPDATE extended_close_time = VALUES(extended_close_time), "
                         + "extension_date = VALUES(extension_date), extension_reason = VALUES(extension_reason), "
                         + "updated_by = VALUES(updated_by)";

        String notifSql = "INSERT INTO notifications (student_id, title, message, notification_type) "
                        + "VALUES (NULL, ?, ?, 'GATE_EXTENSION')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement updStmt = conn.prepareStatement(updateSql);
                 PreparedStatement notifStmt = conn.prepareStatement(notifSql)) {

                updStmt.setString(1, hostelId);
                updStmt.setString(2, blockName);
                updStmt.setTime(3, Time.valueOf(extendedCloseTime));
                updStmt.setDate(4, Date.valueOf(eventDate));
                updStmt.setString(5, reason);
                updStmt.setString(6, wardenId);
                updStmt.executeUpdate();

                String title = "Gate Closing Time Extended - " + blockName;
                String msg = String.format("On %s, the gate closing time for %s (%s) is extended to %s. Reason: %s",
                        eventDate, blockName, hostelId, extendedCloseTime, reason);

                notifStmt.setString(1, title);
                notifStmt.setString(2, msg);
                notifStmt.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public String getGateScheduleDisplayByHostel(String hostelId) throws SQLException {
        String sql = "SELECT default_open_time, default_close_time, extended_close_time, extension_date, extension_reason "
                   + "FROM hostel_gate_settings WHERE hostel_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, hostelId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Time open = rs.getTime("default_open_time");
                    Time close = rs.getTime("default_close_time");
                    Time extClose = rs.getTime("extended_close_time");
                    Date extDate = rs.getDate("extension_date");
                    String reason = rs.getString("extension_reason");

                    StringBuilder sb = new StringBuilder();
                    sb.append(String.format("Open: %s | Close: %s", open, close));

                    if (extClose != null && extDate != null && extDate.toLocalDate().equals(LocalDate.now())) {
                        sb.append(String.format(" | Extended Closing Today: %s (%s)", extClose, reason));
                    }
                    return sb.toString();
                }
            }
        }
        return "Open: 05:00:00 | Close: 20:30:00";
    }
}