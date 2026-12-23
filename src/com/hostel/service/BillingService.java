package com.hostel.service;

import com.hostel.dao.PaymentDAO;
import com.hostel.exception.DuplicateRecordException;
import com.hostel.exception.InvalidInputException;
import com.hostel.exception.UnauthorizedAccessException;
import com.hostel.model.Payment;
import com.hostel.model.Student;
import com.hostel.model.User;
import com.hostel.model.Warden;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;


public class BillingService {

    protected static final double DAILY_LATE_RATE = 50.00; // දිනකට ප්‍රමාද ගාස්තුව රු. 50
    private final PaymentDAO paymentDAO;

    public BillingService() {
        this.paymentDAO = new PaymentDAO();
    }

    
    public double calculateLateFee(double amountDue, int overdueDays) {
        if (overdueDays <= 0) {
            return 0.0;
        }
        return overdueDays * DAILY_LATE_RATE;
    }

    
    public double calculateLateFee(double amountDue, LocalDate dueDate, LocalDate paidDate) {
        if (dueDate == null || paidDate == null || !paidDate.isAfter(dueDate)) {
            return 0.0;
        }
        int overdueDays = (int) ChronoUnit.DAYS.between(dueDate, paidDate);
        return calculateLateFee(amountDue, overdueDays);
    }

    
    public double calculateLateFee(double amountDue, int overdueDays, boolean hasScholarshipWaiver) {
        double standardFine = calculateLateFee(amountDue, overdueDays);
        return hasScholarshipWaiver ? (standardFine * 0.5) : standardFine;
    }

    
    public boolean generateMonthlyBill(User currentUser, String studentId, String billingMonth,
                                       double amountDue, LocalDate dueDate)
            throws UnauthorizedAccessException, InvalidInputException, DuplicateRecordException, SQLException {

        
        if (currentUser instanceof Student) {
            throw new UnauthorizedAccessException("Access Denied: Students cannot create billing records.");
        }

        
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new InvalidInputException("Student ID cannot be empty.");
        }
        if (billingMonth == null || billingMonth.trim().isEmpty()) {
            throw new InvalidInputException("Billing Month cannot be empty.");
        }
        if (amountDue <= 0) {
            throw new InvalidInputException("Amount due must be greater than Rs. 0.00.");
        }
        if (dueDate == null) {
            throw new InvalidInputException("Please enter a valid Due Date (YYYY-MM-DD).");
        }

        String cleanStudentId = studentId.trim().toUpperCase();
        String cleanMonth = billingMonth.trim();

        
        if (!paymentDAO.isValidStudent(cleanStudentId)) {
            throw new InvalidInputException("Invalid Student ID: '" + cleanStudentId + "' was not found as an active student.");
        }

       
        if (paymentDAO.isBillExists(cleanStudentId, cleanMonth)) {
            throw new DuplicateRecordException("A bill already exists for " + cleanStudentId + " in " + cleanMonth + ".");
        }

        Payment newPayment = new Payment(cleanStudentId, cleanMonth, amountDue, dueDate);
        return paymentDAO.addPayment(newPayment);
    }

    
    public double settlePayment(User currentUser, Payment payment, LocalDate paidDate, boolean applyGracePeriod)
            throws UnauthorizedAccessException, InvalidInputException, SQLException {

        if (currentUser instanceof Student) {
            throw new UnauthorizedAccessException("Access Denied: Students cannot approve payments directly.");
        }
        if (payment == null) {
            throw new InvalidInputException("Please select a bill from the table first.");
        }
        if ("PAID".equalsIgnoreCase(payment.getStatus())) {
            throw new InvalidInputException("This bill has already been paid.");
        }
        if (paidDate == null) {
            throw new InvalidInputException("Invalid payment date.");
        }

        
        BillingService feeCalculator = applyGracePeriod ? new GracePeriodBillingService() : this;

        int overdueDays = 0;
        if (payment.getDueDate() != null && paidDate.isAfter(payment.getDueDate())) {
            overdueDays = (int) ChronoUnit.DAYS.between(payment.getDueDate(), paidDate);
        }

        double calculatedFine = feeCalculator.calculateLateFee(payment.getAmountDue(), overdueDays);
        boolean updated = paymentDAO.markPaymentAsPaid(payment.getPaymentId(), calculatedFine, paidDate);

        if (updated) {
            payment.setLateFine(calculatedFine);
            payment.setPaidDate(paidDate);
            payment.setStatus("PAID");
            generateReceiptFile(payment); 
        }

        return calculatedFine;
    }

    
    public boolean deletePaymentRecord(User currentUser, int paymentId)
            throws UnauthorizedAccessException, SQLException {

        if (!(currentUser instanceof Warden)) {
            throw new UnauthorizedAccessException("Only the Hostel Warden is authorized to delete payment records.");
        }
        return paymentDAO.deletePayment(paymentId);
    }

    
    public String generateReceiptFile(Payment payment) {
        File folder = new File("receipts");
        if (!folder.exists()) {
            folder.mkdirs();
        }

        String fileName = "receipts/Receipt_PAY_" + payment.getPaymentId() + ".txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("==========================================");
            writer.println("   UNIVERSITY HOSTEL MANAGEMENT SYSTEM    ");
            writer.println("         OFFICIAL PAYMENT RECEIPT         ");
            writer.println("==========================================");
            writer.println("Receipt / Payment ID : " + payment.getPaymentId());
            writer.println("Student ID           : " + payment.getStudentId());
            writer.println("Student Name         : " + payment.getStudentName());
            writer.println("Billing Month        : " + payment.getBillingMonth());
            writer.println("Due Date             : " + payment.getDueDate());
            writer.println("Paid Date            : " + payment.getPaidDate());
            writer.println("------------------------------------------");
            writer.printf("Monthly Hostel Fee   : Rs. %.2f%n", payment.getAmountDue());
            writer.printf("Late Fine            : Rs. %.2f%n", payment.getLateFine());
            writer.printf("TOTAL PAID           : Rs. %.2f%n", payment.getTotalPayable());
            writer.println("Status               : " + payment.getStatus());
            writer.println("==========================================");
        } catch (IOException e) {
            System.err.println("Could not write receipt file: " + e.getMessage());
        }
        return fileName;
    }

    
    public List<Payment> getAllPayments() throws SQLException {
        return paymentDAO.getAllPayments();
    }

    public List<Payment> getPaymentsByStudentId(String studentId) throws SQLException {
        return paymentDAO.getPaymentsByStudentId(studentId);
    }

    public List<Payment> searchAndFilter(String keyword, String status) throws SQLException {
        return paymentDAO.searchAndFilterPayments(keyword, status);
    }

    public Map<String, Double> getFinancialSummary() throws SQLException {
        return paymentDAO.getPaymentSummary();
    }
}