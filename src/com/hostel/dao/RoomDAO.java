package com.hostel.dao;

import com.hostel.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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