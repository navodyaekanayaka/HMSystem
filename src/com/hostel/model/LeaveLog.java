package com.hostel.model;

import java.time.LocalDateTime;

public class LeaveLog {
    private int leaveId;
    private String studentId;
    private String destination;
    private LocalDateTime departureTime;
    private LocalDateTime expectedReturn;
    private String approvalStatus; // PENDING, APPROVED, REJECTED, RETURNED

    // Empty constructor
    public LeaveLog() {
        this.approvalStatus = "PENDING";
    }

    // Constructor for inserting a new leave (leave_id is AUTO_INCREMENT)
    public LeaveLog(String studentId, String destination,
                    LocalDateTime departureTime, LocalDateTime expectedReturn) {
        this.studentId = studentId;
        this.destination = destination;
        this.departureTime = departureTime;
        this.expectedReturn = expectedReturn;
        this.approvalStatus = "PENDING";
    }

    // Full constructor (for reading from database)
    public LeaveLog(int leaveId, String studentId, String destination,
                    LocalDateTime departureTime, LocalDateTime expectedReturn,
                    String approvalStatus) {
        this.leaveId = leaveId;
        this.studentId = studentId;
        this.destination = destination;
        this.departureTime = departureTime;
        this.expectedReturn = expectedReturn;
        this.approvalStatus = approvalStatus;
    }

    public int getLeaveId() {
        return leaveId;
    }

    public void setLeaveId(int leaveId) {
        this.leaveId = leaveId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public LocalDateTime getExpectedReturn() {
        return expectedReturn;
    }

    public void setExpectedReturn(LocalDateTime expectedReturn) {
        this.expectedReturn = expectedReturn;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }
}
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
