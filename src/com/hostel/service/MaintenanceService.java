package com.hostel.service;

import com.hostel.model.MaintenanceTicket;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceService {
    private final List<MaintenanceTicket> ticketQueue = new ArrayList<>();

    public void addTicket(MaintenanceTicket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null.");
        }
        ticketQueue.add(ticket);
    }

    public List<MaintenanceTicket> getAllTickets() {
        return new ArrayList<>(ticketQueue);
    }

    public List<MaintenanceTicket> filterByStatus(String status) {
        List<MaintenanceTicket> result = new ArrayList<>();
        if (status == null || status.trim().isEmpty() || status.equalsIgnoreCase("ALL")) {
            result.addAll(ticketQueue);
            return result;
        }
        String target = status.trim().toUpperCase();
        for (MaintenanceTicket t : ticketQueue) {
            if (t.getStatus() != null && t.getStatus().equalsIgnoreCase(target)) {
                result.add(t);
            }
        }
        return result;
    }

    public List<MaintenanceTicket> filterByBlock(String blockName) {
        List<MaintenanceTicket> result = new ArrayList<>();
        if (blockName == null || blockName.trim().isEmpty() || blockName.equalsIgnoreCase("ALL")) {
            result.addAll(ticketQueue);
            return result;
        }
        String target = blockName.trim().toUpperCase();
        for (MaintenanceTicket t : ticketQueue) {
            if (t.getBlockName() != null && t.getBlockName().equalsIgnoreCase(target)) {
                result.add(t);
            }
        }
        return result;
    }

    public boolean updateTicketStatusAndRemarks(int ticketId, String newStatus, String remarks) {
        for (MaintenanceTicket t : ticketQueue) {
            if (t.getTicketId() == ticketId) {
                t.setStatus(newStatus);
                t.setRemarks(remarks);
                return true;
            }
        }
        return false;
    }
}
