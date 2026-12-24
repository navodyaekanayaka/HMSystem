package com.hostel.service;

import com.hostel.dao.MaintenanceDAO;
import com.hostel.exception.InvalidInputException;
import com.hostel.exception.UnauthorizedAccessException;
import com.hostel.model.MaintenanceTicket;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceService {

    private final MaintenanceDAO dao = new MaintenanceDAO();

    public void submitTicket(MaintenanceTicket t, String loggedInStudentId)
            throws InvalidInputException, UnauthorizedAccessException, SQLException {

        if (t.getBlockName() == null || t.getBlockName().trim().isEmpty()
                || t.getRoomNo() == null || t.getRoomNo().trim().isEmpty()) {
            throw new InvalidInputException("Block and room number are required.");
        }
        if (t.getDescription() == null || t.getDescription().trim().length() < 10) {
            throw new InvalidInputException("Description must be at least 10 characters.");
        }
        dao.createTicket(t);
    }

    public List<MaintenanceTicket> getStudentTickets(String studentId) throws SQLException {
        List<MaintenanceTicket> result = new ArrayList<>();
        for (MaintenanceTicket t : dao.getAllTickets()) {
            if (t.getStudentId().equals(studentId)) {
                result.add(t);
            }
        }
        return result;
    }

    public void updateTicket(int ticketId, String newStatus, String remarks, String role)
            throws InvalidInputException, UnauthorizedAccessException, SQLException {

        if (!"STAFF".equals(role)) {
            throw new UnauthorizedAccessException("Only maintenance staff can update tickets.");
        }
        if (newStatus == null || !(newStatus.equals("PENDING")
                || newStatus.equals("IN_PROGRESS") || newStatus.equals("RESOLVED"))) {
            throw new InvalidInputException("Invalid status: " + newStatus);
        }
        dao.updateTicketStatusAndRemarks(ticketId, newStatus, remarks);
    }

    public void deactivateTicket(int ticketId, String role)
            throws UnauthorizedAccessException, SQLException {
        if (!"STAFF".equals(role)) {
            throw new UnauthorizedAccessException("Only maintenance staff can deactivate tickets.");
        }
        dao.deactivateTicket(ticketId);
    }

    public List<MaintenanceTicket> getRepairQueue(String status, String block) throws SQLException {
        List<MaintenanceTicket> result = new ArrayList<>();
        for (MaintenanceTicket t : dao.getAllTickets()) {
            boolean okStatus = status == null || status.equals("ALL") || t.getStatus().equalsIgnoreCase(status);
            boolean okBlock = block == null || block.trim().isEmpty()
                    || t.getBlockName().toUpperCase().contains(block.trim().toUpperCase());
            if (okStatus && okBlock) {
                result.add(t);
            }
        }
        result.sort((a, b) -> rank(b.getPriority()) - rank(a.getPriority()));
        return result;
    }

    private int rank(String p) {
        if ("HIGH".equals(p)) return 3;
        if ("MEDIUM".equals(p)) return 2;
        return 1;
    }
}
