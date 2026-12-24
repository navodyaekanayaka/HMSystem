package com.hostel.dao;

import com.hostel.model.TwoBedSharedRoom;
import com.hostel.model.FourBedSharedRoom;
import com.hostel.model.SharedRoom;
import com.hostel.model.SixBedSharedRoom;
import com.hostel.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RoomDAO {

    public List<SharedRoom> getAllRooms() throws SQLException {
    List<SharedRoom> rooms = new ArrayList<>();
    String sql = "SELECT room_no, block_name, shared_tier, total_beds, "
               + "occupied_beds, base_monthly_fee, status, is_active "
               + "FROM rooms";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            rooms.add(mapRowToRoom(rs));
        }
    }
    return rooms;
}

    public List<SharedRoom> getRoomsByTier(String sharedTier) throws SQLException {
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

    public int addRoomsInRange(String hostelId, String blockName,
       int startRoom, int endRoom, int bedsPerRoom, double monthlyFee) throws SQLException {

    String countBedsSql = "SELECT COALESCE(SUM(total_beds), 0) FROM rooms WHERE hostel_id = ? AND block_name = ?";
    String insertRoomSql = "INSERT INTO rooms "
            + "(room_no, hostel_id, block_name, shared_tier, total_beds, occupied_beds, base_monthly_fee, status, is_active) "
            + "VALUES (?, ?, ?, ?, ?, 0, ?, 'AVAILABLE', 1)";
    String insertBedSql = "INSERT INTO beds (room_no, bed_number, status) VALUES (?, ?, 'AVAILABLE')";

    String tierLabel;
    switch (bedsPerRoom) {
        case 2:
            tierLabel = "TWO_BED";
            break;
        case 4:
            tierLabel = "FOUR_BED";
            break;
        case 6:
            tierLabel = "SIX_BED";
            break;
        default:
            tierLabel = bedsPerRoom + "_BED";
            break;
    }

    int createdRooms = 0;

    try (Connection conn = DBConnection.getConnection()) {
        conn.setAutoCommit(false);
        try {
            // Find the next starting bed number based on existing beds in this hostel/block
            int nextBedNumber = 1;
            try (PreparedStatement psCount = conn.prepareStatement(countBedsSql)) {
                psCount.setString(1, hostelId);
                psCount.setString(2, blockName);
                try (ResultSet rs = psCount.executeQuery()) {
                    if (rs.next()) {
                        nextBedNumber = rs.getInt(1) + 1;
                    }
                }
            }

            // Insert each room and its sequentially numbered integer beds
            try (PreparedStatement psRoom = conn.prepareStatement(insertRoomSql);
                 PreparedStatement psBed = conn.prepareStatement(insertBedSql)) {

                for (int r = startRoom; r <= endRoom; r++) {
                    String roomNo = blockName + "-" + r;

                    psRoom.setString(1, roomNo);
                    psRoom.setString(2, hostelId);
                    psRoom.setString(3, blockName);
                    psRoom.setString(4, tierLabel);
                    psRoom.setInt(5, bedsPerRoom);
                    psRoom.setDouble(6, monthlyFee);
                    psRoom.executeUpdate();

                    for (int b = 0; b < bedsPerRoom; b++) {
                        psBed.setString(1, roomNo);
                        psBed.setInt(2, nextBedNumber);
                        psBed.addBatch();
                        nextBedNumber++;
                    }
                    psBed.executeBatch();
                    createdRooms++;
                }
            }

            conn.commit();
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(true);
        }
    }
    return createdRooms;
}

    public boolean assignStudentToBed(String roomNo, int bedNumber, String studentId) throws SQLException {
        String bedSql = "UPDATE beds SET student_id = ?, status = 'OCCUPIED' "
                      + "WHERE room_no = ? AND bed_number = ? AND status = 'AVAILABLE'";
        String syncRoomSql = "UPDATE rooms r SET "
                           + "occupied_beds = (SELECT COUNT(*) FROM beds b WHERE b.room_no = r.room_no AND b.status = 'OCCUPIED'), "
                           + "status = IF((SELECT COUNT(*) FROM beds b WHERE b.room_no = r.room_no AND b.status = 'OCCUPIED') >= r.total_beds, 'FULL', 'AVAILABLE') "
                           + "WHERE r.room_no = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psBed = conn.prepareStatement(bedSql);
                 PreparedStatement psRoom = conn.prepareStatement(syncRoomSql)) {
                psBed.setString(1, studentId);
                psBed.setString(2, roomNo);
                psBed.setInt(3, bedNumber);
                if (psBed.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
                psRoom.setString(1, roomNo);
                psRoom.executeUpdate();
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public boolean releaseStudentFromBed(String roomNo, int bedNumber) throws SQLException {
        String bedSql = "UPDATE beds SET student_id = NULL, status = 'AVAILABLE' "
                      + "WHERE room_no = ? AND bed_number = ? AND status = 'OCCUPIED'";
        String syncRoomSql = "UPDATE rooms r SET "
                           + "occupied_beds = (SELECT COUNT(*) FROM beds b WHERE b.room_no = r.room_no AND b.status = 'OCCUPIED'), "
                           + "status = IF((SELECT COUNT(*) FROM beds b WHERE b.room_no = r.room_no AND b.status = 'OCCUPIED') >= r.total_beds, 'FULL', 'AVAILABLE') "
                           + "WHERE r.room_no = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psBed = conn.prepareStatement(bedSql);
                 PreparedStatement psRoom = conn.prepareStatement(syncRoomSql)) {
                psBed.setString(1, roomNo);
                psBed.setInt(2, bedNumber);
                if (psBed.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
                psRoom.setString(1, roomNo);
                psRoom.executeUpdate();
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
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
        String sql = "SELECT block_name, SUM(total_beds - occupied_beds) AS vacant "
                   + "FROM rooms WHERE is_active = 1 GROUP BY block_name";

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

    private SharedRoom mapRowToRoom(ResultSet rs) throws SQLException {
    String roomNo = rs.getString("room_no");
    String blockName = rs.getString("block_name");
    String sharedTier = rs.getString("shared_tier");
    int totalBeds = rs.getInt("total_beds");
    int occupiedBeds = rs.getInt("occupied_beds");
    double baseMonthlyFee = rs.getDouble("base_monthly_fee");
    String status = rs.getString("status");
    boolean active = rs.getInt("is_active") == 1;

    if ("TWO_BED".equalsIgnoreCase(sharedTier) && totalBeds == 2) {
        return new TwoBedSharedRoom(
                roomNo, blockName, occupiedBeds,
                baseMonthlyFee, status, active);
    }

    if ("FOUR_BED".equalsIgnoreCase(sharedTier) && totalBeds == 4) {
        return new FourBedSharedRoom(
                roomNo, blockName, occupiedBeds,
                baseMonthlyFee, status, active);
    }

    if ("SIX_BED".equalsIgnoreCase(sharedTier) && totalBeds == 6) {
        return new SixBedSharedRoom(
                roomNo, blockName, occupiedBeds,
                baseMonthlyFee, status, active);
    }

    // Fallback for any custom bed count (1, 3, 5, 8, 10, etc.)
   return new SharedRoom(
            roomNo, blockName, sharedTier, totalBeds,
            occupiedBeds, baseMonthlyFee, status, active) {
        @Override
        public double calculateMonthlyFee() {
            return getBaseMonthlyFee();
        }
    };
}
}