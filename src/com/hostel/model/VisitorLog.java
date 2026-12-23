package com.hostel.model;

import java.time.LocalDateTime;

public class VisitorLog {
    private int visitorId;
    private String studentId;
    private String visitorName;
    private String nicNumber;
    private String purpose;
    private LocalDateTime checkIn;
    private LocalDateTime checkOut;

    public VisitorLog(int visitorId, String studentId, String visitorName, String nicNumber,
                      String purpose, LocalDateTime checkIn, LocalDateTime checkOut) {
        this.visitorId = visitorId;
        this.studentId = studentId;
        this.visitorName = visitorName;
        this.nicNumber = nicNumber;
        this.purpose = purpose;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public int getVisitorId() { return visitorId; }
    public String getStudentId() { return studentId; }
    public String getVisitorName() { return visitorName; }
    public String getNicNumber() { return nicNumber; }
    public String getPurpose() { return purpose; }
    public LocalDateTime getCheckIn() { return checkIn; }
    public LocalDateTime getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDateTime checkOut) { this.checkOut = checkOut; }
}