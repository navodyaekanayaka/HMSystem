package com.hostel.dao;

import com.hostel.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AllocationDAO {

    public boolean hasActiveAllocation(String studentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM allocations WHERE student_id = ? AND status = 'ACTIVE'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean isBedOccupied(String roomNo, String bedNumber) throws SQLException {
        String sql = "SELECT COUNT(*) FROM allocations WHERE room_no = ? AND bed_number = ? AND status = 'ACTIVE'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, roomNo);
            ps.setString(2, bedNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public List<String> getOccupiedBedNumbers(String roomNo) throws SQLException {
        List<String> occupiedBeds = new ArrayList<>();
        String sql = "SELECT bed_number FROM allocations WHERE room_no = ? AND status = 'ACTIVE'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, roomNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    occupiedBeds.add(rs.getString("bed_number"));
                }
            }
        }
        return occupiedBeds;
    }

    public boolean createAllocation(String studentId, String roomNo, String bedNumber,
                                    LocalDate checkInDate, LocalDate expectedCheckout,
                                    String status) throws SQLException {
        String sql = "INSERT INTO allocations (student_id, room_no, bed_number, "
                   + "check_in_date, expected_checkout, status) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ps.setString(2, roomNo);
            ps.setString(3, bedNumber);
            ps.setDate(4, Date.valueOf(checkInDate));
            ps.setDate(5, Date.valueOf(expectedCheckout));
            ps.setString(6, status);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateAllocationStatusByStudent(String studentId, String newStatus) throws SQLException {
        String sql = "UPDATE allocations SET status = ? WHERE student_id = ? AND status = 'ACTIVE'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setString(2, studentId);

            return ps.executeUpdate() > 0;
        }
    }

    public String getActiveRoomNoByStudent(String studentId) throws SQLException {
        String sql = "SELECT room_no FROM allocations WHERE student_id = ? AND status = 'ACTIVE' LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("room_no");
                }
            }
        }
        return null;
    }
    public List<String[]> getAllocationsByStatus(String status) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT allocation_id, student_id, room_no, bed_number, "
                   + "check_in_date, expected_checkout, status "
                   + "FROM allocations WHERE status = ? ORDER BY allocation_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new String[] {
                        String.valueOf(rs.getInt("allocation_id")),
                        rs.getString("student_id"),
                        rs.getString("room_no"),
                        rs.getString("bed_number"),
                        String.valueOf(rs.getDate("check_in_date")),
                        String.valueOf(rs.getDate("expected_checkout")),
                        rs.getString("status")
                    });
                }
            }
        }
        return rows;
    }
}
