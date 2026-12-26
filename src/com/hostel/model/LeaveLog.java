package com.hostel.model;

import java.time.LocalDateTime;

public class LeaveLog {
    private int leaveId;
    private String studentId;
    private String destination;
    private LocalDateTime departureTime;
    private LocalDateTime expectedReturn;
    private String approvalStatus;

    public LeaveLog(int leaveId, String studentId, String destination,
                    LocalDateTime departureTime, LocalDateTime expectedReturn, String approvalStatus) {
        this.leaveId = leaveId;
        this.studentId = studentId;
        this.destination = destination;
        this.departureTime = departureTime;
        this.expectedReturn = expectedReturn;
        this.approvalStatus = approvalStatus;
    }

    public int getLeaveId() { return leaveId; }
    public String getStudentId() { return studentId; }
    public String getDestination() { return destination; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public LocalDateTime getExpectedReturn() { return expectedReturn; }
    public String getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }
}