package com.hostel.ui;

import com.hostel.exception.DuplicateRecordException;
import com.hostel.exception.InvalidInputException;
import com.hostel.exception.UnauthorizedAccessException;
import com.hostel.model.Payment;
import com.hostel.model.Student;
import com.hostel.model.User;
import com.hostel.service.BillingService;
import com.hostel.service.GracePeriodBillingService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class FeeBillingFrame extends JFrame {

    private final User currentUser;
    private final BillingService billingService;
    private List<Payment> displayedPayments;

    private JLabel lblTotalPaid;
    private JLabel lblTotalPending;

    private JTextField txtStudentId;
    private JComboBox<String> cmbBillingMonth;
    private JTextField txtAmountDue;
    private JTextField txtDueDate;

    private JTextField txtSearch;
    private JComboBox<String> cmbStatusFilter;

    private JTable tblPayments;
    private DefaultTableModel tableModel;

    private JLabel lblSelectedBill;
    private JLabel lblCalculatedFine;
    private JCheckBox chkGracePeriod;

    public FeeBillingFrame(User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("Current user cannot be null.");
        }
        this.currentUser = currentUser;
        this.billingService = new BillingService();
        this.displayedPayments = new ArrayList<>();

        initComponents();
        loadData();
    }

    private void initComponents() {
        setTitle("University Hostel System - Monthly Welfare Fees & Billing");
        setSize(1050, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(30, 58, 95));
        topPanel.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel lblTitle = new JLabel("Hostel Welfare Fees & Billing Management");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);

        String userInfo = "Logged in as: " + currentUser.getFullName() + " (" + currentUser.getRole() + ")";
        JLabel lblUser = new JLabel(userInfo);
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUser.setForeground(new Color(210, 225, 245));

        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(lblUser, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

        JPanel upperSection = new JPanel(new BorderLayout(8, 8));

        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 25, 8));
        summaryPanel.setBackground(new Color(238, 244, 250));
        summaryPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 215, 230)));

        lblTotalPaid = new JLabel("Total Collected: Rs. 0.00");
        lblTotalPaid.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTotalPaid.setForeground(new Color(25, 120, 60));

        lblTotalPending = new JLabel("Total Pending / Overdue: Rs. 0.00");
        lblTotalPending.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTotalPending.setForeground(new Color(185, 45, 45));

        summaryPanel.add(lblTotalPaid);
        summaryPanel.add(lblTotalPending);
        upperSection.add(summaryPanel, BorderLayout.NORTH);

        if (!(currentUser instanceof Student)) {
            JPanel createBillPanel = new JPanel(new GridLayout(2, 5, 10, 6));
            createBillPanel.setBorder(BorderFactory.createTitledBorder("Generate New Monthly Bill"));

            createBillPanel.add(new JLabel("Student ID (e.g., STU-001):"));
            createBillPanel.add(new JLabel("Billing Month:"));
            createBillPanel.add(new JLabel("Monthly Fee (Rs.):"));
            createBillPanel.add(new JLabel("Due Date (YYYY-MM-DD):"));
            createBillPanel.add(new JLabel(""));

            txtStudentId = new JTextField();
            String[] months = {
                "2026-12", "2027-01", "2027-02", "2027-03", "2027-04", "2027-05",
                "2026-11", "2026-10"
            };
            cmbBillingMonth = new JComboBox<>(months);
            cmbBillingMonth.setEditable(true);

            txtAmountDue = new JTextField("2500.00");
            txtDueDate = new JTextField(LocalDate.now().plusDays(10).toString());

            JButton btnGenerateBill = new JButton("+ Generate Bill");
            btnGenerateBill.setBackground(new Color(30, 115, 190));
            btnGenerateBill.setForeground(Color.WHITE);
            btnGenerateBill.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btnGenerateBill.addActionListener(e -> handleGenerateBill());

            createBillPanel.add(txtStudentId);
            createBillPanel.add(cmbBillingMonth);
            createBillPanel.add(txtAmountDue);
            createBillPanel.add(txtDueDate);
            createBillPanel.add(btnGenerateBill);

            upperSection.add(createBillPanel, BorderLayout.CENTER);
        }

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Search & Filter Records"));

        filterPanel.add(new JLabel("Search (ID / Name / Month):"));
        txtSearch = new JTextField(18);
        filterPanel.add(txtSearch);

        filterPanel.add(new JLabel("Status:"));
        cmbStatusFilter = new JComboBox<>(new String[]{"ALL", "PENDING", "PAID", "OVERDUE"});
        filterPanel.add(cmbStatusFilter);

        JButton btnSearch = new JButton("Search / Filter");
        btnSearch.addActionListener(e -> handleSearchAndFilter());
        filterPanel.add(btnSearch);

        JButton btnRefresh = new JButton("Reset / Refresh");
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            cmbStatusFilter.setSelectedIndex(0);
            loadData();
        });
        filterPanel.add(btnRefresh);

        upperSection.add(filterPanel, BorderLayout.SOUTH);
        centerPanel.add(upperSection, BorderLayout.NORTH);

        String[] columns = {
            "Bill ID", "Student ID", "Student Name", "Month",
            "Base Fee (Rs.)", "Late Fine (Rs.)", "Total (Rs.)",
            "Due Date", "Paid Date", "Status"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblPayments = new JTable(tableModel);
        tblPayments.setRowHeight(25);
        tblPayments.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPayments.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblPayments.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateSelectedBillPreview();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblPayments);
        scrollPane.setPreferredSize(new Dimension(980, 260));
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        bottomPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(5, 15, 12, 15),
                BorderFactory.createTitledBorder("Selected Bill Actions & Late Fee Calculator")
        ));

        JPanel infoStrip = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        lblSelectedBill = new JLabel("Selected Bill: None (Click a row in the table above)");
        lblSelectedBill.setFont(new Font("Segoe UI", Font.BOLD, 12));

        lblCalculatedFine = new JLabel("Estimated Late Fine Today: Rs. 0.00");
        lblCalculatedFine.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCalculatedFine.setForeground(new Color(180, 80, 0));

        chkGracePeriod = new JCheckBox("Apply 5-Day Grace Period Policy");
        chkGracePeriod.addActionListener(e -> updateSelectedBillPreview());

        infoStrip.add(lblSelectedBill);
        infoStrip.add(lblCalculatedFine);
        if (!(currentUser instanceof Student)) {
            infoStrip.add(chkGracePeriod);
        }

        JPanel buttonStrip = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));

        JButton btnViewReceipt = new JButton("View Receipt");
        btnViewReceipt.addActionListener(e -> handleViewReceipt());
        buttonStrip.add(btnViewReceipt);

        if (!(currentUser instanceof Student)) {
            JButton btnMarkPaid = new JButton("Mark as PAID & Save Receipt");
            btnMarkPaid.setBackground(new Color(35, 140, 75));
            btnMarkPaid.setForeground(Color.WHITE);
            btnMarkPaid.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btnMarkPaid.addActionListener(e -> handleMarkAsPaid());
            buttonStrip.add(btnMarkPaid);

            JButton btnDeleteBill = new JButton("Delete Record (Warden Only)");
            btnDeleteBill.setBackground(new Color(195, 55, 55));
            btnDeleteBill.setForeground(Color.WHITE);
            btnDeleteBill.addActionListener(e -> handleDeleteBill());
            buttonStrip.add(btnDeleteBill);
        }

        bottomPanel.add(infoStrip);
        bottomPanel.add(buttonStrip);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadData() {
        try {
            List<Payment> result;
            if (currentUser instanceof Student) {
                result = billingService.getPaymentsByStudentId(currentUser.getUserId());
            } else {
                result = billingService.getAllPayments();
            }
            displayedPayments = (result != null) ? result : new ArrayList<>();
            populateTable(displayedPayments);
            updateSummaryLabels();
        } catch (SQLException ex) {
            showError("Database Error: " + ex.getMessage());
        }
    }

    private void populateTable(List<Payment> list) {
        tableModel.setRowCount(0);
        if (list != null) {
            for (Payment p : list) {
                if (p == null) {
                    continue;
                }
                Object[] row = {
                    p.getPaymentId(),
                    p.getStudentId(),
                    p.getStudentName(),
                    p.getBillingMonth(),
                    String.format("%.2f", p.getAmountDue()),
                    String.format("%.2f", p.getLateFine()),
                    String.format("%.2f", p.getTotalPayable()),
                    p.getDueDate(),
                    (p.getPaidDate() != null) ? p.getPaidDate() : "-",
                    p.getStatus()
                };
                tableModel.addRow(row);
            }
        }
        lblSelectedBill.setText("Selected Bill: None (Click a row in the table above)");
        lblCalculatedFine.setText("Estimated Late Fine Today: Rs. 0.00");
    }

    private void updateSummaryLabels() {
        try {
            if (currentUser instanceof Student) {
                double paid = 0.0;
                double pending = 0.0;
                for (Payment p : displayedPayments) {
                    if (p == null) {
                        continue;
                    }
                    if ("PAID".equalsIgnoreCase(p.getStatus())) {
                        paid += p.getTotalPayable();
                    } else {
                        pending += p.getTotalPayable();
                    }
                }
                lblTotalPaid.setText(String.format("My Total Paid: Rs. %.2f", paid));
                lblTotalPending.setText(String.format("My Total Due: Rs. %.2f", pending));
            } else {
                Map<String, Double> summary = billingService.getFinancialSummary();
                double totalPaid = (summary != null && summary.get("TOTAL_PAID") != null)
                        ? summary.get("TOTAL_PAID") : 0.0;
                double totalPending = (summary != null && summary.get("TOTAL_PENDING") != null)
                        ? summary.get("TOTAL_PENDING") : 0.0;
                lblTotalPaid.setText(String.format("Total Collected: Rs. %.2f", totalPaid));
                lblTotalPending.setText(String.format("Total Pending / Overdue: Rs. %.2f", totalPending));
            }
        } catch (SQLException ex) {
            showError("Could not calculate financial summary: " + ex.getMessage());
        }
    }

    private Payment getSelectedPayment() {
        int selectedRow = tblPayments.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < displayedPayments.size()) {
            return displayedPayments.get(selectedRow);
        }
        return null;
    }

    private void updateSelectedBillPreview() {
        Payment selected = getSelectedPayment();
        if (selected == null) {
            return;
        }
        lblSelectedBill.setText("Selected: Bill #" + selected.getPaymentId()
                + " (" + selected.getStudentId() + " - " + selected.getBillingMonth() + ")");

        if ("PAID".equalsIgnoreCase(selected.getStatus())) {
            lblCalculatedFine.setText(String.format("Already Paid (Late Fine Charged: Rs. %.2f)", selected.getLateFine()));
            return;
        }

        LocalDate today = LocalDate.now();
        int overdueDays = 0;
        if (selected.getDueDate() != null && today.isAfter(selected.getDueDate())) {
            overdueDays = (int) ChronoUnit.DAYS.between(selected.getDueDate(), today);
        }

        BillingService calculator = chkGracePeriod.isSelected()
                ? new GracePeriodBillingService()
                : billingService;

        double previewFine = calculator.calculateLateFee(selected.getAmountDue(), overdueDays);
        lblCalculatedFine.setText(String.format("Overdue: %d days | Estimated Fine: Rs. %.2f", overdueDays, previewFine));
    }

    private void handleGenerateBill() {
        try {
            String studentId = txtStudentId.getText().trim();
            String month = (cmbBillingMonth.getSelectedItem() != null)
                    ? cmbBillingMonth.getSelectedItem().toString().trim() : "";
            double amount = Double.parseDouble(txtAmountDue.getText().trim());
            LocalDate dueDate = LocalDate.parse(txtDueDate.getText().trim());

            boolean created = billingService.generateMonthlyBill(currentUser, studentId, month, amount, dueDate);
            if (created) {
                JOptionPane.showMessageDialog(this, "Monthly bill generated successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                txtStudentId.setText("");
                loadData();
            }
        } catch (NumberFormatException ex) {
            showError("Invalid Amount: Please enter a valid number (e.g., 2500.00).");
        } catch (DateTimeParseException ex) {
            showError("Invalid Date Format: Please use YYYY-MM-DD (e.g., 2026-12-25).");
        } catch (UnauthorizedAccessException | InvalidInputException | DuplicateRecordException ex) {
            showError(ex.getMessage());
        } catch (SQLException ex) {
            showError("Database Error: " + ex.getMessage());
        }
    }

    private void handleSearchAndFilter() {
        String keyword = (txtSearch.getText() != null) ? txtSearch.getText().trim() : "";
        String status = (cmbStatusFilter.getSelectedItem() != null)
                ? cmbStatusFilter.getSelectedItem().toString() : "ALL";

        try {
            if (currentUser instanceof Student) {
                List<Payment> allMine = billingService.getPaymentsByStudentId(currentUser.getUserId());
                List<Payment> filtered = new ArrayList<>();
                if (allMine != null) {
                    for (Payment p : allMine) {
                        if (p == null) {
                            continue;
                        }
                        String billingMonth = (p.getBillingMonth() != null) ? p.getBillingMonth().toLowerCase() : "";
                        boolean matchKey = keyword.isEmpty() || billingMonth.contains(keyword.toLowerCase());
                        boolean matchStatus = status.equals("ALL")
                                || (p.getStatus() != null && p.getStatus().equalsIgnoreCase(status));
                        if (matchKey && matchStatus) {
                            filtered.add(p);
                        }
                    }
                }
                displayedPayments = filtered;
            } else {
                List<Payment> result = billingService.searchAndFilter(keyword, status);
                displayedPayments = (result != null) ? result : new ArrayList<>();
            }
            populateTable(displayedPayments);
        } catch (SQLException ex) {
            showError("Search Error: " + ex.getMessage());
        }
    }

    private void handleMarkAsPaid() {
        Payment selected = getSelectedPayment();
        if (selected == null) {
            showError("Please select a bill from the table first.");
            return;
        }
        try {
            double fineCharged = billingService.settlePayment(
                    currentUser, selected, LocalDate.now(), chkGracePeriod.isSelected());

            JOptionPane.showMessageDialog(this,
                    String.format("Payment recorded successfully!\nLate Fine Applied: Rs. %.2f\nReceipt saved to 'receipts/' folder.", fineCharged),
                    "Payment Completed", JOptionPane.INFORMATION_MESSAGE);
            loadData();
        } catch (UnauthorizedAccessException | InvalidInputException ex) {
            showError(ex.getMessage());
        } catch (SQLException ex) {
            showError("Database Error: " + ex.getMessage());
        }
    }

    private void handleDeleteBill() {
        Payment selected = getSelectedPayment();
        if (selected == null) {
            showError("Please select a bill from the table first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete Bill #" + selected.getPaymentId() + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean deleted = billingService.deletePaymentRecord(currentUser, selected.getPaymentId());
                if (deleted) {
                    JOptionPane.showMessageDialog(this, "Billing record deleted.",
                            "Deleted", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                }
            } catch (UnauthorizedAccessException ex) {
                showError(ex.getMessage());
            } catch (SQLException ex) {
                showError("Database Error: " + ex.getMessage());
            }
        }
    }

    private void handleViewReceipt() {
        Payment selected = getSelectedPayment();
        if (selected == null) {
            showError("Please select a bill from the table first.");
            return;
        }
        String receiptText = "==========================================\n"
                + "   UNIVERSITY HOSTEL MANAGEMENT SYSTEM\n"
                + "              FEE STATEMENT\n"
                + "==========================================\n"
                + "Bill ID       : " + selected.getPaymentId() + "\n"
                + "Student ID    : " + selected.getStudentId() + "\n"
                + "Student Name  : " + selected.getStudentName() + "\n"
                + "Billing Month : " + selected.getBillingMonth() + "\n"
                + "Due Date      : " + selected.getDueDate() + "\n"
                + "Paid Date     : " + (selected.getPaidDate() != null ? selected.getPaidDate() : "Not Paid Yet") + "\n"
                + "------------------------------------------\n"
                + String.format("Base Fee      : Rs. %.2f\n", selected.getAmountDue())
                + String.format("Late Fine     : Rs. %.2f\n", selected.getLateFine())
                + String.format("Total Payable : Rs. %.2f\n", selected.getTotalPayable())
                + "Status        : " + selected.getStatus() + "\n"
                + "==========================================";

        JOptionPane.showMessageDialog(this, receiptText, "Bill / Receipt Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Notice / Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            User sampleUser = new User("ADM-001", "Administrative Officer", "admin1@hostel.uni.lk", "STAFF", "0771234567", true) {
                @Override
                public String getDashboardTitle() {
                    return "Admin Dashboard";
                }
            };
            new FeeBillingFrame(sampleUser).setVisible(true);
        });
    }
}