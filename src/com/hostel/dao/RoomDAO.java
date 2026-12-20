package com.hostel.dao;

import com.hostel.util.DBConnection;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class RoomDAO {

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
}