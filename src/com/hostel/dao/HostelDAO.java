package com.hostel.dao;

import com.hostel.model.Hostel;
import com.hostel.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class HostelDAO {

    public boolean addHostel(Hostel hostel) throws SQLException {
        String sql = "INSERT INTO hostels (hostel_id, hostel_name, warden_id) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, hostel.getHostelId());
            stmt.setString(2, hostel.getHostelName());
            if (hostel.getWardenId() == null || hostel.getWardenId().trim().isEmpty()) {
                stmt.setNull(3, Types.VARCHAR);
            } else {
                stmt.setString(3, hostel.getWardenId().trim());
            }
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean assignWardenToHostel(String hostelId, String wardenId) throws SQLException {
        String sql = "UPDATE hostels SET warden_id = ? WHERE hostel_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (wardenId == null || wardenId.trim().isEmpty()) {
                stmt.setNull(1, Types.VARCHAR);
            } else {
                stmt.setString(1, wardenId.trim());
            }
            stmt.setString(2, hostelId);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Hostel> getAllHostels() throws SQLException {
        List<Hostel> list = new ArrayList<>();
        String sql = "SELECT hostel_id, hostel_name, warden_id FROM hostels ORDER BY hostel_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Hostel(
                    rs.getString("hostel_id"),
                    rs.getString("hostel_name"),
                    rs.getString("warden_id")
                ));
            }
        }
        return list;
    }

    public String getHostelIdByWarden(String wardenId) throws SQLException {
        String sql = "SELECT hostel_id FROM hostels WHERE warden_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, wardenId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("hostel_id");
                }
            }
        }
        return null;
    }

    public String getHostelNameById(String hostelId) throws SQLException {
        String sql = "SELECT hostel_name FROM hostels WHERE hostel_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, hostelId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("hostel_name");
                }
            }
        }
        return "Unassigned";
    }
}