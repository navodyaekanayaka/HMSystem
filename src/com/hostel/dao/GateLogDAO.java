package com.hostel.dao;

import com.hostel.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;

public class GateLogDAO {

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