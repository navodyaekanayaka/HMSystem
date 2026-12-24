package com.hostel.dao;

import com.hostel.model.MaintenanceTicket;
import com.hostel.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceDAO {

    public boolean createTicket(MaintenanceTicket ticket) throws SQLException {
        String sql = "INSERT INTO maintenance_tickets "
                   + "(student_id, block_name, room_no, description, priority, status, remarks) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, ticket.getStudentId());
            stmt.setString(2, ticket.getBlockName());
            stmt.setString(3, ticket.getRoomNo());
            stmt.setString(4, ticket.getDescription());
            stmt.setString(5, ticket.getPriority());
            stmt.setString(6, ticket.getStatus());
            stmt.setString(7, ticket.getRemarks());
            return stmt.executeUpdate() > 0;
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }

    public List<MaintenanceTicket> getAllTickets() throws SQLException {
        List<MaintenanceTicket> list = new ArrayList<>();
        String sql = "SELECT ticket_id, student_id, block_name, room_no, "
                   + "description, priority, status, remarks FROM maintenance_tickets";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                MaintenanceTicket ticket = new MaintenanceTicket(
                    rs.getInt("ticket_id"),
                    rs.getString("student_id"),
                    rs.getString("block_name"),
                    rs.getString("room_no"),
                    rs.getString("description"),
                    rs.getString("priority"),
                    rs.getString("status"),
                    rs.getString("remarks")
                );
                list.add(ticket);
            }
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
        return list;
    }

    public boolean updateTicketStatusAndRemarks(int ticketId, String status, String remarks) throws SQLException {
        String sql = "UPDATE maintenance_tickets SET status = ?, remarks = ? WHERE ticket_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, status);
            stmt.setString(2, remarks);
            stmt.setInt(3, ticketId);
            return stmt.executeUpdate() > 0;
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
public void deactivateTicket(int ticketId) throws SQLException {
    String sql = "DELETE FROM maintenance_tickets WHERE ticket_id = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, ticketId);
        stmt.executeUpdate();
    }
}

}
