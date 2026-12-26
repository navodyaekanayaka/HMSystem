/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hostel.model;

import java.time.LocalDateTime;

/**
 *
 * @author USER
 */
public class VisitorLog {
    
    private String student_id;
    private String visitor_name;
    private String nic_number;
    private String purpose;
    private LocalDateTime check_in;
    private LocalDateTime check_out;

    public VisitorLog( String student_id, String visitor_name, String nic_number, String purpose, LocalDateTime check_in, LocalDateTime check_out) {
        
        this.student_id = student_id;
        this.visitor_name = visitor_name;
        this.nic_number = nic_number;
        this.purpose = purpose;
        this.check_in = check_in;
        this.check_out = check_out;
    }

    public VisitorLog() {
}

    
    public String getStudent_id() {
        return student_id;
    }

    public String getVisitor_name() {
        return visitor_name;
    }

    public String getNic_number() {
        return nic_number;
    }

    public String getPurpose() {
        return purpose;
    }

    public LocalDateTime getCheck_in() {
        return check_in;
    }

    public LocalDateTime getCheck_out() {
        return check_out;
    }

   

    public void setStudent_id(String student_id) {
        this.student_id = student_id;
    }

    public void setVisitor_name(String visitor_name) {
        this.visitor_name = visitor_name;
    }

    public void setNic_number(String nic_number) {
        this.nic_number = nic_number;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public void setCheck_in(LocalDateTime check_in) {
        this.check_in = check_in;
    }

    public void setCheck_out(LocalDateTime check_out) {
        this.check_out = check_out;
    }
    
    
}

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
