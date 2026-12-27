package com.hostel.service;

import com.hostel.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportService {

    public Map<String, String> getAdminKPISummaries() {
        Map<String, String> kpis = new HashMap<>();

        String studentSql = "SELECT COUNT(*) FROM users WHERE role = 'STUDENT' AND is_active = 1";
        String wardenSql = "SELECT COUNT(*) FROM users WHERE role = 'WARDEN' AND is_active = 1";
        String totalBedsSql = "SELECT COALESCE(SUM(total_beds), 0) FROM rooms WHERE is_active = 1";
        String occupiedBedsSql = "SELECT COALESCE(SUM(occupied_beds), 0) FROM rooms WHERE is_active = 1";
        String revenueSql = "SELECT COALESCE(SUM(amount_due + late_fine), 0) FROM payments WHERE status = 'PAID'";
        String overdueSql = "SELECT COUNT(*) FROM payments WHERE status = 'OVERDUE'";

        try (Connection conn = DBConnection.getConnection()) {
            int totalStudents = getSingleInt(conn, studentSql);
            int activeWardens = getSingleInt(conn, wardenSql);
            int totalBeds = getSingleInt(conn, totalBedsSql);
            int occupiedBeds = getSingleInt(conn, occupiedBedsSql);
            double revenue = getSingleDouble(conn, revenueSql);
            int overdueCount = getSingleInt(conn, overdueSql);

            double occupancyRate = calculateOccupancyRate(occupiedBeds, totalBeds);

            kpis.put("Total Students", String.valueOf(totalStudents));
            kpis.put("Active Wardens", String.valueOf(activeWardens));
            kpis.put("Occupancy Rate", String.format("%.1f%%", occupancyRate));
            kpis.put("Monthly Revenue", String.format("LKR %,.0f", revenue));
            kpis.put("Overdue Payments", String.valueOf(overdueCount));
        } catch (SQLException e) {
            e.printStackTrace();
            kpis.put("Total Students", "0");
            kpis.put("Active Wardens", "0");
            kpis.put("Occupancy Rate", "DB Error");
            kpis.put("Monthly Revenue", "LKR 0");
            kpis.put("Overdue Payments", "0");
        }
        return kpis;
    }

    public Map<String, String> getWardenKPISummaries() {
        Map<String, String> kpis = new LinkedHashMap<>();

        String totalRoomsSql = "SELECT COUNT(*) FROM rooms WHERE is_active = 1";
        String occupiedRoomsSql = "SELECT COUNT(*) FROM rooms WHERE is_active = 1 AND occupied_beds > 0";
        String vacantRoomsSql = "SELECT COUNT(*) FROM rooms WHERE is_active = 1 AND occupied_beds < total_beds";
        String openComplaintsSql = "SELECT COUNT(*) FROM complaints WHERE status IN ('OPEN', 'PENDING', 'IN_PROGRESS')";
        String pendingLeavesSql = "SELECT COUNT(*) FROM leaves WHERE status = 'PENDING'";

        try (Connection conn = DBConnection.getConnection()) {
            int totalRooms = getSingleInt(conn, totalRoomsSql);
            int occupiedRooms = getSingleInt(conn, occupiedRoomsSql);
            int vacantRooms = getSingleInt(conn, vacantRoomsSql);
            int openComplaints = safeCountQuery(conn, openComplaintsSql);
            int pendingRequests = safeCountQuery(conn, pendingLeavesSql);

            kpis.put("Open Complaints", String.valueOf(openComplaints));
            kpis.put("Total Rooms", String.valueOf(totalRooms));
            kpis.put("Occupied Rooms", String.valueOf(occupiedRooms));
            kpis.put("Vacant Rooms", String.valueOf(vacantRooms));
            kpis.put("Pending Requests", String.valueOf(pendingRequests));
        } catch (SQLException e) {
            e.printStackTrace();
            kpis.put("Open Complaints", "0");
            kpis.put("Total Rooms", "0");
            kpis.put("Occupied Rooms", "0");
            kpis.put("Vacant Rooms", "0");
            kpis.put("Pending Requests", "0");
        }
        return kpis;
    }

    public Map<String, String> getStudentKPISummaries(String studentId) {
        Map<String, String> kpis = new LinkedHashMap<>();
        String cleanId = (studentId != null && !studentId.trim().isEmpty()) ? studentId.trim() : "Unknown";

        kpis.put("Student ID", cleanId);

        String roomSql = "SELECT r.room_no, r.block_name, a.check_in_date "
                       + "FROM allocations a "
                       + "JOIN rooms r ON a.room_id = r.room_id "
                       + "WHERE a.student_id = ? AND a.status = 'ACTIVE' "
                       + "ORDER BY a.check_in_date DESC LIMIT 1";
        String paymentSql = "SELECT status FROM payments WHERE student_id = ? "
                          + "ORDER BY due_date DESC LIMIT 1";
        String complaintsSql = "SELECT COUNT(*) FROM complaints "
                             + "WHERE student_id = ? AND status IN ('OPEN', 'PENDING', 'IN_PROGRESS')";

        try (Connection conn = DBConnection.getConnection()) {
            // Room & Check-in Date
            String roomLabel = "Not Assigned";
            String checkInDate = "-";
            try (PreparedStatement ps = conn.prepareStatement(roomSql)) {
                ps.setString(1, cleanId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String block = rs.getString("block_name");
                        String roomNo = rs.getString("room_no");
                        roomLabel = (block != null && !block.isEmpty()) ? block + "-" + roomNo : roomNo;
                        if (rs.getDate("check_in_date") != null) {
                            checkInDate = rs.getDate("check_in_date").toString();
                        }
                    }
                }
            } catch (SQLException ignored) {
            }

            // Latest Payment Status
            String paymentStatus = "No Bills";
            try (PreparedStatement ps = conn.prepareStatement(paymentSql)) {
                ps.setString(1, cleanId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getString("status") != null) {
                        paymentStatus = rs.getString("status");
                    }
                }
            } catch (SQLException ignored) {
            }

            // Active Complaints Count
            int activeComplaints = 0;
            try (PreparedStatement ps = conn.prepareStatement(complaintsSql)) {
                ps.setString(1, cleanId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        activeComplaints = rs.getInt(1);
                    }
                }
            } catch (SQLException ignored) {
            }

            kpis.put("Room Number", roomLabel);
            kpis.put("Check-In Date", checkInDate);
            kpis.put("Payment Status", paymentStatus);
            kpis.put("Active Complaints", String.valueOf(activeComplaints));
        } catch (SQLException e) {
            e.printStackTrace();
            kpis.put("Room Number", "DB Error");
            kpis.put("Check-In Date", "-");
            kpis.put("Payment Status", "-");
            kpis.put("Active Complaints", "0");
        }
        return kpis;
    }

    public List<Object[]> getBlockOccupancySummary() {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT block_name, SUM(total_beds) AS capacity, SUM(occupied_beds) AS occupied "
                   + "FROM rooms WHERE is_active = 1 "
                   + "GROUP BY block_name "
                   + "ORDER BY block_name";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String block = rs.getString("block_name");
                int capacity = rs.getInt("capacity");
                int occupied = rs.getInt("occupied");
                double rate = calculateOccupancyRate(occupied, capacity);

                rows.add(new Object[]{
                    block,
                    capacity,
                    occupied,
                    String.format("%.1f%%", rate)
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rows;
    }

    public double calculateOccupancyRate(int occupied, int total) {
        if (total <= 0) {
            return 0.0;
        }
        return ((double) occupied / total) * 100.0;
    }

    private int getSingleInt(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private double getSingleDouble(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }

    private int safeCountQuery(Connection conn, String sql) {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            return 0;
        }
    }
}