
package com.hostel.dao;

import com.hostel.model.FourBedSharedRoom;
import com.hostel.model.SharedRoom;
import com.hostel.model.SixBedSharedRoom;
import com.hostel.util.DBConnection;

package com.hostel.dao;

import com.hostel.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    public List<SharedRoom> getAllRooms() throws SQLException {

        List<SharedRoom> rooms = new ArrayList<>();

        String sql = "SELECT room_no, block_name, shared_tier, total_beds, "
                + "occupied_beds, base_monthly_fee, status, is_active "
                       + "FROM rooms WHERE shared_tier IN ('FOUR_BED', 'SIX_BED')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rooms.add(mapRowToRoom(rs));
            }
        }

        return rooms;
    }

    public List<SharedRoom> getRoomsByTier(String sharedTier)
            throws SQLException {

        List<SharedRoom> rooms = new ArrayList<>();

        String sql = "SELECT room_no, block_name, shared_tier, total_beds, "
                + "occupied_beds, base_monthly_fee, status, is_active "
                + "FROM rooms WHERE shared_tier = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sharedTier);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rooms.add(mapRowToRoom(rs));
                }
            }
        }

        return rooms;
    }

    public SharedRoom getRoomByNo(String roomNo) throws SQLException {

        String sql = "SELECT room_no, block_name, shared_tier, total_beds, "
                + "occupied_beds, base_monthly_fee, status, is_active "
                + "FROM rooms WHERE room_no = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, roomNo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapRowToRoom(rs);
                }
            }
        }

        return null;
    }

    public boolean addRoom(SharedRoom room) throws SQLException {

        String sql = "INSERT INTO rooms "
                + "(room_no, block_name, shared_tier, total_beds, "
                + "occupied_beds, base_monthly_fee, status, is_active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, room.getRoomNo());
            ps.setString(2, room.getBlockName());
            ps.setString(3, room.getSharedTier());
            ps.setInt(4, room.getTotalBeds());
            ps.setInt(5, room.getOccupiedBeds());
            ps.setDouble(6, room.getBaseMonthlyFee());
            ps.setString(7, room.getStatus());
            ps.setInt(8, room.isActive() ? 1 : 0);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateRoomOccupancyAndStatus(
            String roomNo,
            int occupiedBeds,
            String status) throws SQLException {

        String sql = "UPDATE rooms "
                + "SET occupied_beds = ?, status = ? "
                + "WHERE room_no = ? "
                + "AND ? >= 0 "
                + "AND ? <= total_beds";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, occupiedBeds);
            ps.setString(2, status);
            ps.setString(3, roomNo);
            ps.setInt(4, occupiedBeds);
            ps.setInt(5, occupiedBeds);

            return ps.executeUpdate() > 0;
        }
    }

    private SharedRoom mapRowToRoom(ResultSet rs)
            throws SQLException {

        String roomNo = rs.getString("room_no");
        String blockName = rs.getString("block_name");
        String sharedTier = rs.getString("shared_tier");

        int totalBeds = rs.getInt("total_beds");
        int occupiedBeds = rs.getInt("occupied_beds");

        double baseMonthlyFee =
                rs.getDouble("base_monthly_fee");

        String status = rs.getString("status");

        boolean active = rs.getInt("is_active") == 1;

        if (totalBeds != 4 && totalBeds != 6) {
            throw new SQLException(
                    "Unsupported room capacity: " + totalBeds);
        }

        if ("FOUR_BED".equalsIgnoreCase(sharedTier)
                && totalBeds == 4) {

            return new FourBedSharedRoom(
                    roomNo, blockName, occupiedBeds,
                    baseMonthlyFee, status, active);
        }

        if ("SIX_BED".equalsIgnoreCase(sharedTier)
                && totalBeds == 6) {

            return new SixBedSharedRoom(
                    roomNo, blockName, occupiedBeds,
                    baseMonthlyFee, status, active);
        }

        throw new SQLException(
                "Invalid room tier or capacity for room: " + roomNo);
    }
}
import java.util.HashMap;
import java.util.Map;

public class RoomDAO {

    public Map<String, Integer> getVacantBedsByHostel() throws SQLException {
        Map<String, Integer> hostelVacancyMap = new HashMap<>();
        String sql = "SELECT h.hostel_name, SUM(r.total_beds - r.occupied_beds) AS vacant "
                   + "FROM rooms r "
                   + "JOIN hostels h ON r.hostel_id = h.hostel_id "
                   + "WHERE r.is_active = 1 GROUP BY h.hostel_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                hostelVacancyMap.put(rs.getString("hostel_name"), rs.getInt("vacant"));
            }
        }
        return hostelVacancyMap;
    }

    public Map<String, Integer> getVacantBedsByBlock() throws SQLException {
        Map<String, Integer> blockVacancyMap = new HashMap<>();
        String sql = "SELECT block_name, SUM(total_beds - occupied_beds) AS vacant FROM rooms WHERE is_active = 1 GROUP BY block_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                blockVacancyMap.put(rs.getString("block_name"), rs.getInt("vacant"));
            }
        }
        return blockVacancyMap;
    }

    public Map<String, Integer> getVacantBedsByBlockForHostel(String hostelId) throws SQLException {
        Map<String, Integer> blockVacancyMap = new HashMap<>();
        String sql = "SELECT block_name, SUM(total_beds - occupied_beds) AS vacant "
                   + "FROM rooms WHERE is_active = 1 AND hostel_id = ? GROUP BY block_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, hostelId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    blockVacancyMap.put(rs.getString("block_name"), rs.getInt("vacant"));
                }
            }
        }
        return blockVacancyMap;
    }
}
