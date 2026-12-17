package com.hostel.model;

public class MaintenanceTicket {
    private int ticketId;
    private String studentId;
    private String blockName;
    private String roomNo;
    private String description;
    private String priority; // LOW, MEDIUM, HIGH
    private String status;   // PENDING, IN_PROGRESS, RESOLVED
    private String remarks;

    public MaintenanceTicket() {
        this.status = "PENDING";
    }

    public MaintenanceTicket(int ticketId, String studentId, String blockName,
                             String roomNo, String description, String priority,
                             String status, String remarks) {
        this.ticketId = ticketId;
        this.studentId = studentId;
        this.blockName = blockName;
        this.roomNo = roomNo;
        setDescription(description);
        setPriority(priority);
        setStatus(status);
        this.remarks = remarks;
    }

    public int getTicketId() {
        return ticketId;
    }

    public void setTicketId(int ticketId) {
        this.ticketId = ticketId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getBlockName() {
        return blockName;
    }

    public void setBlockName(String blockName) {
        this.blockName = blockName;
    }

    public String getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(String roomNo) {
        this.roomNo = roomNo;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Issue description cannot be empty.");
        }
        this.description = description.trim();
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        if (priority == null || priority.trim().isEmpty()) {
            throw new IllegalArgumentException("Priority cannot be empty.");
        }
        this.priority = priority.trim().toUpperCase();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty.");
        }
        this.status = status.trim().toUpperCase();
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}

