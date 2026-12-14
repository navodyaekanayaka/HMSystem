package com.hostel.model;

import java.time.LocalDate;


public class Payment {
    private int paymentId;
    private String studentId;
    private String studentName; 
    private String billingMonth;
    private double amountDue;
    private double lateFine;
    private LocalDate dueDate;
    private LocalDate paidDate;
    private String status; 

    
    public Payment() {
    }

   
    public Payment(String studentId, String billingMonth, double amountDue, LocalDate dueDate) {
        this.studentId = studentId;
        this.billingMonth = billingMonth;
        this.amountDue = amountDue;
        this.lateFine = 0.00;
        this.dueDate = dueDate;
        this.status = "PENDING";
    }

    
    public Payment(int paymentId, String studentId, String studentName, String billingMonth,
                   double amountDue, double lateFine, LocalDate dueDate, LocalDate paidDate, String status) {
        this.paymentId = paymentId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.billingMonth = billingMonth;
        this.amountDue = amountDue;
        this.lateFine = lateFine;
        this.dueDate = dueDate;
        this.paidDate = paidDate;
        this.status = status;
    }

    
    public double getTotalPayable() {
        return this.amountDue + this.lateFine;
    }

    
    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getBillingMonth() {
        return billingMonth;
    }

    public void setBillingMonth(String billingMonth) {
        this.billingMonth = billingMonth;
    }

    public double getAmountDue() {
        return amountDue;
    }

    public void setAmountDue(double amountDue) {
        this.amountDue = amountDue;
    }

    public double getLateFine() {
        return lateFine;
    }

    public void setLateFine(double lateFine) {
        this.lateFine = lateFine;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getPaidDate() {
        return paidDate;
    }

    public void setPaidDate(LocalDate paidDate) {
        this.paidDate = paidDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}