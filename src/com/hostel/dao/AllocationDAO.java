package com.hostel.dao;

import com.hostel.exception.DuplicateRecordException;
import com.hostel.exception.RoomFullException;
import com.hostel.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AllocationDAO {

    public boolean allocateBed(String studentId, String roomNo, String bedNo, Date checkIn, Date expectedCheckout)
            throws SQLException, DuplicateRecordException, RoomFullException {

        String checkDupSql = "SELECT COUNT(*) FROM allocations WHERE student_id = ? AND status = 'ACTIVE'";
        String checkHostelMatchSql = "SELECT u.hostel_id AS student_hostel, r.hostel_id AS room_hostel, r.total_beds, r.occupied_beds "
                                   + "FROM users u, rooms r WHERE u.user_id = ? AND r.room_no = ?";
        String insertSql = "INSERT INTO allocations (student_id, room_no, bed_number, check_in_date, expected_checkout, status) "
                         + "VALUES (?, ?, ?, ?, ?, 'ACTIVE')";
        String updateRoomSql = "UPDATE rooms SET occupied_beds = occupied_beds + 1 WHERE room_no = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement dupStmt = conn.prepareStatement(checkDupSql)) {
                dupStmt.setString(1, studentId);
                try (ResultSet rs = dupStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new DuplicateRecordException("Student already has an active bed allocation.");
                    }
                }
            }

            try (PreparedStatement checkStmt = conn.prepareStatement(checkHostelMatchSql)) {
                checkStmt.setString(1, studentId);
                checkStmt.setString(2, roomNo);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        String studentHostel = rs.getString("student_hostel");
                        String roomHostel = rs.getString("room_hostel");
                        if (studentHostel == null || !studentHostel.equals(roomHostel)) {
                            throw new SQLException("Student belongs to hostel " + studentHostel
                                    + " and cannot be assigned to room " + roomNo + " in hostel " + roomHostel + ".");
                        }
                        if (rs.getInt("occupied_beds") >= rs.getInt("total_beds")) {
                            throw new RoomFullException("Room " + roomNo + " has no vacant beds.");
                        }
                    } else {
                        throw new SQLException("Invalid student ID or room number.");
                    }
                }
            }

            try (PreparedStatement insStmt = conn.prepareStatement(insertSql);
                 PreparedStatement updStmt = conn.prepareStatement(updateRoomSql)) {
                insStmt.setString(1, studentId);
                insStmt.setString(2, roomNo);
                insStmt.setString(3, bedNo);
                insStmt.setDate(4, checkIn);
                insStmt.setDate(5, expectedCheckout);
                insStmt.executeUpdate();

                updStmt.setString(1, roomNo);
                updStmt.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }
}