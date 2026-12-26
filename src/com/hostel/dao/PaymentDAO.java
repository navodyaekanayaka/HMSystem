package com.hostel.dao;

import com.hostel.model.Payment;
import com.hostel.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PaymentDAO {

    public boolean isValidStudent(String studentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE user_id = ? AND role = 'STUDENT' AND is_active = TRUE";
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            pst = conn.prepareStatement(sql);
            pst.setString(1, studentId);
            rs = pst.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } finally {
            closeResources(rs, pst, conn);
        }
    }

    public boolean isBillExists(String studentId, String billingMonth) throws SQLException {
        String sql = "SELECT COUNT(*) FROM payments WHERE student_id = ? AND billing_month = ?";
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            pst = conn.prepareStatement(sql);
            pst.setString(1, studentId);
            pst.setString(2, billingMonth);
            rs = pst.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } finally {
            closeResources(rs, pst, conn);
        }
    }

    public boolean addPayment(Payment payment) throws SQLException {
        String sql = "INSERT INTO payments (student_id, billing_month, amount_due, late_fine, due_date, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pst = null;

        try {
            conn = DBConnection.getConnection();
            pst = conn.prepareStatement(sql);
            pst.setString(1, payment.getStudentId());
            pst.setString(2, payment.getBillingMonth());
            pst.setDouble(3, payment.getAmountDue());
            pst.setDouble(4, payment.getLateFine());
            pst.setDate(5, Date.valueOf(payment.getDueDate()));
            pst.setString(6, payment.getStatus() != null ? payment.getStatus() : "PENDING");

            return pst.executeUpdate() > 0;
        } finally {
            closeResources(null, pst, conn);
        }
    }

    public List<Payment> getAllPayments() throws SQLException {
        List<Payment> paymentList = new ArrayList<>();
        String sql = "SELECT p.*, u.full_name FROM payments p "
                   + "JOIN users u ON p.student_id = u.user_id "
                   + "ORDER BY p.payment_id DESC";
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            pst = conn.prepareStatement(sql);
            rs = pst.executeQuery();

            while (rs.next()) {
                paymentList.add(mapResultSetToPayment(rs));
            }
        } finally {
            closeResources(rs, pst, conn);
        }
        return paymentList;
    }

    public List<Payment> getPaymentsByHostel(String hostelId) throws SQLException {
        List<Payment> paymentList = new ArrayList<>();
        String sql = "SELECT p.*, u.full_name FROM payments p "
                   + "JOIN users u ON p.student_id = u.user_id "
                   + "WHERE u.hostel_id = ? "
                   + "ORDER BY p.payment_id DESC";
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            pst = conn.prepareStatement(sql);
            pst.setString(1, hostelId);
            rs = pst.executeQuery();

            while (rs.next()) {
                paymentList.add(mapResultSetToPayment(rs));
            }
        } finally {
            closeResources(rs, pst, conn);
        }
        return paymentList;
    }

    public List<Payment> getPaymentsByStudentId(String studentId) throws SQLException {
        List<Payment> paymentList = new ArrayList<>();
        String sql = "SELECT p.*, u.full_name FROM payments p "
                   + "JOIN users u ON p.student_id = u.user_id "
                   + "WHERE p.student_id = ? "
                   + "ORDER BY p.payment_id DESC";
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            pst = conn.prepareStatement(sql);
            pst.setString(1, studentId);
            rs = pst.executeQuery();

            while (rs.next()) {
                paymentList.add(mapResultSetToPayment(rs));
            }
        } finally {
            closeResources(rs, pst, conn);
        }
        return paymentList;
    }

    public List<Payment> searchAndFilterPayments(String keyword, String statusFilter) throws SQLException {
        List<Payment> paymentList = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT p.*, u.full_name FROM payments p "
              + "JOIN users u ON p.student_id = u.user_id WHERE 1=1 ");

        boolean hasKeyword = (keyword != null && !keyword.trim().isEmpty());
        boolean hasStatus = (statusFilter != null && !statusFilter.equalsIgnoreCase("ALL"));

        if (hasKeyword) {
            sql.append("AND (p.student_id LIKE ? OR u.full_name LIKE ? OR p.billing_month LIKE ?) ");
        }
        if (hasStatus) {
            sql.append("AND p.status = ? ");
        }
        sql.append("ORDER BY p.payment_id DESC");

        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            pst = conn.prepareStatement(sql.toString());

            int paramIndex = 1;
            if (hasKeyword) {
                String pattern = "%" + keyword.trim() + "%";
                pst.setString(paramIndex++, pattern);
                pst.setString(paramIndex++, pattern);
                pst.setString(paramIndex++, pattern);
            }
            if (hasStatus) {
                pst.setString(paramIndex, statusFilter.toUpperCase());
            }

            rs = pst.executeQuery();
            while (rs.next()) {
                paymentList.add(mapResultSetToPayment(rs));
            }
        } finally {
            closeResources(rs, pst, conn);
        }
        return paymentList;
    }

    public boolean markPaymentAsPaid(int paymentId, double lateFine, LocalDate paidDate) throws SQLException {
        String sql = "UPDATE payments SET late_fine = ?, paid_date = ?, status = 'PAID' WHERE payment_id = ?";
        Connection conn = null;
        PreparedStatement pst = null;

        try {
            conn = DBConnection.getConnection();
            pst = conn.prepareStatement(sql);
            pst.setDouble(1, lateFine);
            pst.setDate(2, Date.valueOf(paidDate));
            pst.setInt(3, paymentId);

            return pst.executeUpdate() > 0;
        } finally {
            closeResources(null, pst, conn);
        }
    }

    public boolean updatePaymentDetails(int paymentId, double amountDue, LocalDate dueDate, String status) throws SQLException {
        String sql = "UPDATE payments SET amount_due = ?, due_date = ?, status = ? WHERE payment_id = ?";
        Connection conn = null;
        PreparedStatement pst = null;

        try {
            conn = DBConnection.getConnection();
            pst = conn.prepareStatement(sql);
            pst.setDouble(1, amountDue);
            pst.setDate(2, Date.valueOf(dueDate));
            pst.setString(3, status);
            pst.setInt(4, paymentId);

            return pst.executeUpdate() > 0;
        } finally {
            closeResources(null, pst, conn);
        }
    }

    public boolean deletePayment(int paymentId) throws SQLException {
        String sql = "DELETE FROM payments WHERE payment_id = ?";
        Connection conn = null;
        PreparedStatement pst = null;

        try {
            conn = DBConnection.getConnection();
            pst = conn.prepareStatement(sql);
            pst.setInt(1, paymentId);

            return pst.executeUpdate() > 0;
        } finally {
            closeResources(null, pst, conn);
        }
    }

    public Map<String, Double> getPaymentSummary() throws SQLException {
        Map<String, Double> summary = new HashMap<>();
        summary.put("TOTAL_PAID", 0.0);
        summary.put("TOTAL_PENDING", 0.0);

        String sql = "SELECT status, SUM(amount_due + late_fine) AS total FROM payments GROUP BY status";
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            pst = conn.prepareStatement(sql);
            rs = pst.executeQuery();

            while (rs.next()) {
                String status = rs.getString("status");
                double total = rs.getDouble("total");
                if ("PAID".equalsIgnoreCase(status)) {
                    summary.put("TOTAL_PAID", total);
                } else {
                    summary.put("TOTAL_PENDING", summary.get("TOTAL_PENDING") + total);
                }
            }
        } finally {
            closeResources(rs, pst, conn);
        }
        return summary;
    }

    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        int paymentId = rs.getInt("payment_id");
        String studentId = rs.getString("student_id");
        String studentName = rs.getString("full_name");
        String billingMonth = rs.getString("billing_month");
        double amountDue = rs.getDouble("amount_due");
        double lateFine = rs.getDouble("late_fine");

        Date sqlDueDate = rs.getDate("due_date");
        LocalDate dueDate = (sqlDueDate != null) ? sqlDueDate.toLocalDate() : null;

        Date sqlPaidDate = rs.getDate("paid_date");
        LocalDate paidDate = (sqlPaidDate != null) ? sqlPaidDate.toLocalDate() : null;

        String status = rs.getString("status");

        return new Payment(paymentId, studentId, studentName, billingMonth,
                amountDue, lateFine, dueDate, paidDate, status);
    }

    private void closeResources(ResultSet rs, PreparedStatement pst, Connection conn) {
        try {
            if (rs != null) rs.close();
            if (pst != null) pst.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.err.println("Error closing DB resources: " + e.getMessage());
        }
    }
}