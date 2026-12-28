/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.hostel.ui;

import com.hostel.dao.HostelDAO;
import com.hostel.dao.UserDAO;
import com.hostel.model.Hostel;
import com.hostel.service.ReportService;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author LapMart_lk
 */
public class AdminDashboardFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AdminDashboardFrame.class.getName());

    /**
     * Creates new form AdminDashboardFrame
     */
    // Remove the old outer constructor lines and keep only this:
    private final ReportService reportService = new ReportService();
    
    private final HostelDAO hostelDAO = new HostelDAO();
    private final UserDAO userDAO = new UserDAO();

    public AdminDashboardFrame() {
        initComponents();
        loadKpis();
        loadBlockSummaryTable();
        loadStudentHostelFilter();
        loadHostelsTable("", "ALL");
        loadWardensTable("", "ALL");
        loadStudentsTable("ALL", "ALL", "");
    }

    private void loadKpis() {
        try {
            Map<String, String> kpis = reportService.getAdminKPISummaries();
            if (kpis != null && !kpis.isEmpty()) {
                lblOccupancyVal.setText(kpis.getOrDefault("Occupancy Rate", "-"));
                lblWardensVal.setText(kpis.getOrDefault("Active Wardens", "-"));
                lblStudentsVal.setText(kpis.getOrDefault("Total Students", "-"));
                lblRevenueVal.setText(kpis.getOrDefault("Monthly Revenue", "-"));
                lblOverdueVal.setText(kpis.getOrDefault("Overdue Payments", "-"));
            }
        } catch (Exception ex) {
            lblOccupancyVal.setText("DB Offline");
            lblWardensVal.setText("-");
            lblStudentsVal.setText("-");
            lblRevenueVal.setText("-");
            lblOverdueVal.setText("-");
        }
    }

    private void loadBlockSummaryTable() {
        DefaultTableModel model = (DefaultTableModel) tblOccupancy.getModel();
        model.setRowCount(0);

        List<Object[]> rows = reportService.getBlockOccupancySummary();
        for (Object[] row : rows) {
            model.addRow(row);
        }
    }
    
    private void loadStudentHostelFilter() {
    try {
        cmbStudentHostelFilter.removeAllItems();
        cmbStudentHostelFilter.addItem("ALL");
        for (Hostel h : hostelDAO.getAllHostels()) {
            cmbStudentHostelFilter.addItem(h.getHostelId() + " - " + h.getHostelName());
        }
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Error loading hostel filter: " + ex.getMessage());
    }
}

private void loadHostelsTable(String keyword, String wardenFilter) {
    try {
        DefaultTableModel model = (DefaultTableModel) tblHostel.getModel();
        model.setRowCount(0);
        String key = (keyword == null) ? "" : keyword.trim().toLowerCase();

        for (Hostel h : hostelDAO.getAllHostels()) {
            String warden = (h.getWardenId() != null && !h.getWardenId().trim().isEmpty())
                    ? h.getWardenId() : "Unassigned";

            boolean matchesKey = key.isEmpty()
                    || h.getHostelId().toLowerCase().contains(key)
                    || h.getHostelName().toLowerCase().contains(key)
                    || warden.toLowerCase().contains(key);

            boolean matchesStatus = "ALL".equalsIgnoreCase(wardenFilter)
                    || ("ASSIGNED".equalsIgnoreCase(wardenFilter) && !"Unassigned".equals(warden))
                    || ("UNASSIGNED".equalsIgnoreCase(wardenFilter) && "Unassigned".equals(warden));

            if (matchesKey && matchesStatus) {
                model.addRow(new Object[]{h.getHostelId(), h.getHostelName(), warden});
            }
        }
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Error loading hostels: " + ex.getMessage());
    }
}

private void loadWardensTable(String keyword, String statusFilter) {
    try {
        DefaultTableModel model = (DefaultTableModel) tblWardens.getModel();
        model.setRowCount(0);
        String key = (keyword == null) ? "" : keyword.trim().toLowerCase();

        for (String[] row : userDAO.getAllActiveUsers()) {
            if (!"WARDEN".equalsIgnoreCase(row[3])) {
                continue;
            }
            String userId = row[0];
            String fullName = row[1];
            String email = row[2];
            String wardenId = row[4];
            String hostelId = (row[7] != null && !row[7].trim().isEmpty()) ? row[7] : "Unassigned";

            boolean matchesKey = key.isEmpty()
                    || fullName.toLowerCase().contains(key)
                    || wardenId.toLowerCase().contains(key)
                    || email.toLowerCase().contains(key)
                    || hostelId.toLowerCase().contains(key);

            boolean matchesStatus = "ALL".equalsIgnoreCase(statusFilter)
                    || ("ASSIGNED".equalsIgnoreCase(statusFilter) && !"Unassigned".equals(hostelId))
                    || ("UNASSIGNED".equalsIgnoreCase(statusFilter) && "Unassigned".equals(hostelId));

            if (matchesKey && matchesStatus) {
                model.addRow(new Object[]{userId, fullName, wardenId, email, hostelId});
            }
        }
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Error loading wardens: " + ex.getMessage());
    }
}

private void loadStudentsTable(String selectedHostel, String facultyFilter, String keyword) {
    try {
        DefaultTableModel model = (DefaultTableModel) tblStudents.getModel();
        model.setRowCount(0);
        String key = (keyword == null) ? "" : keyword.trim().toLowerCase();
        String hostelIdFilter = (selectedHostel != null && selectedHostel.contains(" - "))
                ? selectedHostel.split(" - ")[0].trim()
                : "ALL";

        for (String[] row : userDAO.getAllActiveUsers()) {
            if (!"STUDENT".equalsIgnoreCase(row[3])) {
                continue;
            }
            String userId = row[0];
            String fullName = row[1];
            String email = row[2];
            String regNo = row[4];
            String faculty = (row[5] != null) ? row[5] : "-";
            String intake = (row[6] != null) ? row[6] : "-";
            String hostelId = (row[7] != null) ? row[7] : "Unassigned";

            boolean matchesHostel = "ALL".equalsIgnoreCase(hostelIdFilter)
                    || hostelIdFilter.equalsIgnoreCase(hostelId);

            boolean matchesFaculty = "ALL".equalsIgnoreCase(facultyFilter)
                    || facultyFilter.equalsIgnoreCase(faculty);

            boolean matchesKey = key.isEmpty()
                    || fullName.toLowerCase().contains(key)
                    || regNo.toLowerCase().contains(key)
                    || email.toLowerCase().contains(key);

            if (matchesHostel && matchesFaculty && matchesKey) {
                model.addRow(new Object[]{userId, fullName, regNo, email, faculty, intake, hostelId});
            }
        }
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Error loading students: " + ex.getMessage());
    }
}
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        plnHeader = new javax.swing.JPanel();
        plnHeaderAD = new javax.swing.JLabel();
        plnHeaderRA = new javax.swing.JLabel();
        plnSidebar = new javax.swing.JPanel();
        btnOverView = new javax.swing.JButton();
        btnUsers = new javax.swing.JButton();
        btnHostels = new javax.swing.JButton();
        btnWardens = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        btnComplaints = new javax.swing.JButton();
        btnRoomAllocation = new javax.swing.JButton();
        btnBedAllocation = new javax.swing.JButton();
        btnGatePass = new javax.swing.JButton();
        btnNotifications = new javax.swing.JButton();
        btnFeeBilling = new javax.swing.JButton();
        pnlContent = new javax.swing.JPanel();
        pnlKpiGrid = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        lblOccupancyTitle = new javax.swing.JLabel();
        pnlOccupancyVal = new javax.swing.JPanel();
        lblOccupancyVal = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        lblWardensTitle = new javax.swing.JLabel();
        pnlWardensVal = new javax.swing.JPanel();
        lblWardensVal = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        lblStudentsTitle = new javax.swing.JLabel();
        pnlStudentsVal = new javax.swing.JPanel();
        lblStudentsVal = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        lblRevenueTitle = new javax.swing.JLabel();
        pnlRevenueVal = new javax.swing.JPanel();
        lblRevenueVal = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        lblOverdueTitle = new javax.swing.JLabel();
        pnlOverdueVal = new javax.swing.JPanel();
        lblOverdueVal = new javax.swing.JLabel();
        tabMain = new javax.swing.JTabbedPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblOccupancy = new javax.swing.JTable();
        pnlHostels = new javax.swing.JPanel();
        jPanel16 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtFilterHostel = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        cmbHostelWardenFilter = new javax.swing.JComboBox<>();
        btnFilterHostel = new javax.swing.JButton();
        btnClearHostelFilter = new javax.swing.JButton();
        tblHostels = new javax.swing.JScrollPane();
        tblHostel = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        pnlWardens = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        txtFilterWarden = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        cmbWardenStatus = new javax.swing.JComboBox<>();
        btnFilterWarden = new javax.swing.JButton();
        btnClearWardenFilter = new javax.swing.JButton();
        tblWarden = new javax.swing.JScrollPane();
        tblWardens = new javax.swing.JTable();
        jButton2 = new javax.swing.JButton();
        pnlStudents = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        cmbStudentHostelFilter = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        cmbStudentFacultyFilter = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        txtFilterStudent = new javax.swing.JTextField();
        btnFilterStudent = new javax.swing.JButton();
        btnClearStudentFilter = new javax.swing.JButton();
        tblStudent = new javax.swing.JScrollPane();
        tblStudents = new javax.swing.JTable();
        btnLogOut = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Hostel Management System - Admin Dashboard");
        setResizable(false);

        plnHeader.setBackground(new java.awt.Color(15, 32, 65));
        plnHeader.setPreferredSize(new java.awt.Dimension(1050, 60));
        plnHeader.setLayout(new java.awt.BorderLayout());

        plnHeaderAD.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        plnHeaderAD.setForeground(new java.awt.Color(255, 255, 255));
        plnHeaderAD.setText("Admin Dashboard");
        plnHeaderAD.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 0));
        plnHeader.add(plnHeaderAD, java.awt.BorderLayout.LINE_START);

        plnHeaderRA.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        plnHeaderRA.setForeground(new java.awt.Color(220, 225, 235));
        plnHeaderRA.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        plnHeaderRA.setText("Role: Administrator");
        plnHeaderRA.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 20));
        plnHeader.add(plnHeaderRA, java.awt.BorderLayout.CENTER);

        plnSidebar.setBackground(new java.awt.Color(26, 40, 66));
        plnSidebar.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 10, 15, 10));
        plnSidebar.setPreferredSize(new java.awt.Dimension(210, 580));
        plnSidebar.setLayout(new java.awt.GridLayout(11, 0, 1, 12));

        btnOverView.setBackground(new java.awt.Color(45, 65, 100));
        btnOverView.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnOverView.setForeground(new java.awt.Color(255, 255, 255));
        btnOverView.setText("System Overview");
        btnOverView.setBorderPainted(false);
        btnOverView.setFocusPainted(false);
        btnOverView.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnOverView.addActionListener(this::btnOverViewActionPerformed);
        plnSidebar.add(btnOverView);

        btnUsers.setBackground(new java.awt.Color(45, 65, 100));
        btnUsers.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnUsers.setForeground(new java.awt.Color(255, 255, 255));
        btnUsers.setText("Manage All Users");
        btnUsers.setBorderPainted(false);
        btnUsers.setFocusPainted(false);
        btnUsers.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnUsers.addActionListener(this::btnUsersActionPerformed);
        plnSidebar.add(btnUsers);

        btnHostels.setBackground(new java.awt.Color(45, 65, 100));
        btnHostels.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnHostels.setForeground(new java.awt.Color(255, 255, 255));
        btnHostels.setText("Manage Hostels");
        btnHostels.setBorderPainted(false);
        btnHostels.setFocusPainted(false);
        btnHostels.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnHostels.addActionListener(this::btnHostelsActionPerformed);
        plnSidebar.add(btnHostels);

        btnWardens.setBackground(new java.awt.Color(45, 65, 100));
        btnWardens.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnWardens.setForeground(new java.awt.Color(255, 255, 255));
        btnWardens.setText("Manage Wardens");
        btnWardens.setBorderPainted(false);
        btnWardens.setFocusPainted(false);
        btnWardens.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnWardens.addActionListener(this::btnWardensActionPerformed);
        plnSidebar.add(btnWardens);

        btnLogout.setBackground(new java.awt.Color(45, 65, 100));
        btnLogout.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnLogout.setForeground(new java.awt.Color(255, 255, 255));
        btnLogout.setText("Manage Students");
        btnLogout.setBorderPainted(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnLogout.addActionListener(this::btnLogoutActionPerformed);
        plnSidebar.add(btnLogout);

        btnComplaints.setBackground(new java.awt.Color(45, 65, 100));
        btnComplaints.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnComplaints.setForeground(new java.awt.Color(255, 255, 255));
        btnComplaints.setText("Complaints");
        btnComplaints.setBorderPainted(false);
        btnComplaints.setFocusPainted(false);
        btnComplaints.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnComplaints.addActionListener(this::btnComplaintsActionPerformed);
        plnSidebar.add(btnComplaints);

        btnRoomAllocation.setBackground(new java.awt.Color(48, 69, 108));
        btnRoomAllocation.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnRoomAllocation.setForeground(new java.awt.Color(255, 255, 255));
        btnRoomAllocation.setText("Room Allocation(Stu.)");
        btnRoomAllocation.setFocusPainted(false);
        btnRoomAllocation.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnRoomAllocation.addActionListener(this::btnRoomAllocationActionPerformed);
        plnSidebar.add(btnRoomAllocation);

        btnBedAllocation.setBackground(new java.awt.Color(48, 69, 108));
        btnBedAllocation.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnBedAllocation.setForeground(new java.awt.Color(255, 255, 255));
        btnBedAllocation.setText("Bed Allocation(Room)");
        btnBedAllocation.setFocusPainted(false);
        btnBedAllocation.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnBedAllocation.addActionListener(this::btnBedAllocationActionPerformed);
        plnSidebar.add(btnBedAllocation);

        btnGatePass.setBackground(new java.awt.Color(45, 65, 100));
        btnGatePass.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnGatePass.setForeground(new java.awt.Color(255, 255, 255));
        btnGatePass.setText("Gate Pass");
        btnGatePass.setBorderPainted(false);
        btnGatePass.setFocusPainted(false);
        btnGatePass.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnGatePass.addActionListener(this::btnGatePassActionPerformed);
        plnSidebar.add(btnGatePass);

        btnNotifications.setBackground(new java.awt.Color(45, 65, 100));
        btnNotifications.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnNotifications.setForeground(new java.awt.Color(255, 255, 255));
        btnNotifications.setText("Send Notifications");
        btnNotifications.setBorderPainted(false);
        btnNotifications.setFocusPainted(false);
        btnNotifications.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNotifications.addActionListener(this::btnNotificationsActionPerformed);
        plnSidebar.add(btnNotifications);

        btnFeeBilling.setBackground(new java.awt.Color(48, 69, 108));
        btnFeeBilling.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnFeeBilling.setForeground(new java.awt.Color(255, 255, 255));
        btnFeeBilling.setText("Fee Billing & Payments");
        btnFeeBilling.setFocusPainted(false);
        btnFeeBilling.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnFeeBilling.addActionListener(this::btnFeeBillingActionPerformed);
        plnSidebar.add(btnFeeBilling);

        pnlContent.setBackground(new java.awt.Color(240, 244, 248));
        pnlContent.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        pnlContent.setLayout(new java.awt.BorderLayout());

        pnlKpiGrid.setOpaque(false);
        pnlKpiGrid.setPreferredSize(new java.awt.Dimension(500, 90));
        pnlKpiGrid.setLayout(new java.awt.GridLayout(1, 5, 12, 12));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(3, 0, 0, 0, new java.awt.Color(25, 118, 210)), javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        jPanel1.setForeground(new java.awt.Color(51, 51, 51));
        jPanel1.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        lblOccupancyTitle.setForeground(new java.awt.Color(90, 98, 110));
        lblOccupancyTitle.setText("Occupancy Rate");
        jPanel1.add(lblOccupancyTitle);

        pnlOccupancyVal.setForeground(new java.awt.Color(90, 98, 110));

        lblOccupancyVal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        javax.swing.GroupLayout pnlOccupancyValLayout = new javax.swing.GroupLayout(pnlOccupancyVal);
        pnlOccupancyVal.setLayout(pnlOccupancyValLayout);
        pnlOccupancyValLayout.setHorizontalGroup(
            pnlOccupancyValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(pnlOccupancyValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlOccupancyValLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(lblOccupancyVal)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        pnlOccupancyValLayout.setVerticalGroup(
            pnlOccupancyValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(pnlOccupancyValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlOccupancyValLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(lblOccupancyVal)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        jPanel1.add(pnlOccupancyVal);

        pnlKpiGrid.add(jPanel1);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(3, 0, 0, 0, new java.awt.Color(25, 118, 210)), javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        jPanel2.setForeground(new java.awt.Color(51, 51, 51));
        jPanel2.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        lblWardensTitle.setForeground(new java.awt.Color(90, 98, 110));
        lblWardensTitle.setText("Active Wardens");
        jPanel2.add(lblWardensTitle);

        pnlWardensVal.setForeground(new java.awt.Color(90, 98, 110));

        lblWardensVal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        javax.swing.GroupLayout pnlWardensValLayout = new javax.swing.GroupLayout(pnlWardensVal);
        pnlWardensVal.setLayout(pnlWardensValLayout);
        pnlWardensValLayout.setHorizontalGroup(
            pnlWardensValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(pnlWardensValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlWardensValLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(lblWardensVal)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        pnlWardensValLayout.setVerticalGroup(
            pnlWardensValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(pnlWardensValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlWardensValLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(lblWardensVal)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        jPanel2.add(pnlWardensVal);

        pnlKpiGrid.add(jPanel2);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(3, 0, 0, 0, new java.awt.Color(25, 118, 210)), javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        jPanel3.setForeground(new java.awt.Color(51, 51, 51));
        jPanel3.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        lblStudentsTitle.setForeground(new java.awt.Color(90, 98, 110));
        lblStudentsTitle.setText("Total Students");
        jPanel3.add(lblStudentsTitle);

        lblStudentsVal.setForeground(new java.awt.Color(90, 98, 110));

        javax.swing.GroupLayout pnlStudentsValLayout = new javax.swing.GroupLayout(pnlStudentsVal);
        pnlStudentsVal.setLayout(pnlStudentsValLayout);
        pnlStudentsValLayout.setHorizontalGroup(
            pnlStudentsValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlStudentsValLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblStudentsVal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlStudentsValLayout.setVerticalGroup(
            pnlStudentsValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblStudentsVal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jPanel3.add(pnlStudentsVal);

        pnlKpiGrid.add(jPanel3);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(3, 0, 0, 0, new java.awt.Color(25, 118, 210)), javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        jPanel4.setForeground(new java.awt.Color(51, 51, 51));
        jPanel4.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        lblRevenueTitle.setForeground(new java.awt.Color(90, 98, 110));
        lblRevenueTitle.setText("Monthly Revenue");
        jPanel4.add(lblRevenueTitle);

        lblRevenueVal.setForeground(new java.awt.Color(90, 98, 110));

        javax.swing.GroupLayout pnlRevenueValLayout = new javax.swing.GroupLayout(pnlRevenueVal);
        pnlRevenueVal.setLayout(pnlRevenueValLayout);
        pnlRevenueValLayout.setHorizontalGroup(
            pnlRevenueValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(pnlRevenueValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlRevenueValLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(lblRevenueVal, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        pnlRevenueValLayout.setVerticalGroup(
            pnlRevenueValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(pnlRevenueValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlRevenueValLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(lblRevenueVal, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        jPanel4.add(pnlRevenueVal);

        pnlKpiGrid.add(jPanel4);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(3, 0, 0, 0, new java.awt.Color(25, 118, 210)), javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        jPanel5.setForeground(new java.awt.Color(51, 51, 51));
        jPanel5.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        lblOverdueTitle.setForeground(new java.awt.Color(90, 98, 110));
        lblOverdueTitle.setText("Overdue Payments");
        jPanel5.add(lblOverdueTitle);

        lblOverdueVal.setForeground(new java.awt.Color(90, 98, 110));

        javax.swing.GroupLayout pnlOverdueValLayout = new javax.swing.GroupLayout(pnlOverdueVal);
        pnlOverdueVal.setLayout(pnlOverdueValLayout);
        pnlOverdueValLayout.setHorizontalGroup(
            pnlOverdueValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(pnlOverdueValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlOverdueValLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(lblOverdueVal, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        pnlOverdueValLayout.setVerticalGroup(
            pnlOverdueValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(pnlOverdueValLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlOverdueValLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(lblOverdueVal, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        jPanel5.add(pnlOverdueVal);

        pnlKpiGrid.add(jPanel5);

        pnlContent.add(pnlKpiGrid, java.awt.BorderLayout.PAGE_START);

        jScrollPane1.setBorder(javax.swing.BorderFactory.createTitledBorder("Block Occupancy Summary"));

        tblOccupancy.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Hostel block", "Capacity", "Occupied", "Occupancy %"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblOccupancy.setRowHeight(26);
        tblOccupancy.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblOccupancy.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblOccupancy);

        tabMain.addTab("Overview", jScrollPane1);

        jPanel16.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        jLabel1.setText("Search:");
        jPanel16.add(jLabel1);

        txtFilterHostel.setColumns(15);
        jPanel16.add(txtFilterHostel);

        jLabel2.setText("Warden Stauts:");
        jPanel16.add(jLabel2);

        cmbHostelWardenFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ALL", "ASSIGNED", "UNASSIGNED" }));
        jPanel16.add(cmbHostelWardenFilter);

        btnFilterHostel.setText("Filter");
        btnFilterHostel.addActionListener(this::btnFilterHostelActionPerformed);
        jPanel16.add(btnFilterHostel);

        btnClearHostelFilter.setText("Show All");
        btnClearHostelFilter.addActionListener(this::btnClearHostelFilterActionPerformed);
        jPanel16.add(btnClearHostelFilter);

        tblHostel.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Hostel ID", "Hostel Name", "Warden User ID"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblHostels.setViewportView(tblHostel);

        jButton1.setText("Edit Hostels");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        javax.swing.GroupLayout pnlHostelsLayout = new javax.swing.GroupLayout(pnlHostels);
        pnlHostels.setLayout(pnlHostelsLayout);
        pnlHostelsLayout.setHorizontalGroup(
            pnlHostelsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel16, javax.swing.GroupLayout.PREFERRED_SIZE, 802, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(tblHostels, javax.swing.GroupLayout.PREFERRED_SIZE, 802, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(jButton1)
        );
        pnlHostelsLayout.setVerticalGroup(
            pnlHostelsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHostelsLayout.createSequentialGroup()
                .addComponent(jPanel16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(tblHostels, javax.swing.GroupLayout.PREFERRED_SIZE, 458, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton1)
                .addContainerGap())
        );

        tabMain.addTab("Hostels", pnlHostels);

        jLabel3.setText("Search:");

        txtFilterWarden.setColumns(15);

        jLabel4.setText("Warden Stauts:");

        cmbWardenStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ALL", "ASSIGNED", "UNASSIGNED" }));

        btnFilterWarden.setText("Filter");
        btnFilterWarden.addActionListener(this::btnFilterWardenActionPerformed);

        btnClearWardenFilter.setText("Show All");
        btnClearWardenFilter.addActionListener(this::btnClearWardenFilterActionPerformed);

        tblWardens.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "User ID", "Full Name", "Warden ID", "Email", "Hostel ID"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblWarden.setViewportView(tblWardens);

        jButton2.setText("Assign Wardens");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        javax.swing.GroupLayout pnlWardensLayout = new javax.swing.GroupLayout(pnlWardens);
        pnlWardens.setLayout(pnlWardensLayout);
        pnlWardensLayout.setHorizontalGroup(
            pnlWardensLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlWardensLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(pnlWardensLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlWardensLayout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addGap(8, 8, 8)
                        .addComponent(txtFilterWarden, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(jLabel4)
                        .addGap(8, 8, 8)
                        .addComponent(cmbWardenStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnFilterWarden)
                        .addGap(8, 8, 8)
                        .addComponent(btnClearWardenFilter))
                    .addComponent(tblWarden, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
            .addGroup(pnlWardensLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton2))
        );
        pnlWardensLayout.setVerticalGroup(
            pnlWardensLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlWardensLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(pnlWardensLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtFilterWarden, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbWardenStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnFilterWarden)
                    .addComponent(btnClearWardenFilter)
                    .addGroup(pnlWardensLayout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addGroup(pnlWardensLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4))))
                .addGap(6, 6, 6)
                .addComponent(tblWarden, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton2)
                .addContainerGap())
        );

        tabMain.addTab("Wardens", pnlWardens);

        jLabel5.setText("Hostel Status:");

        cmbStudentHostelFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ALL", "ASSIGNED", "UNASSIGNED" }));

        jLabel6.setText("Faculty:");

        cmbStudentFacultyFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ALL", "Faculty of Humanities and Social Sciences", "Faculty of Management Studies and Commerce", "Faculty of Applied Sciences", "Faculty of Medical Sciences", "Faculty of Graduate Studies", "Faculty of Allied Health Sciences", "Faculty of Technology", "Faculty of Engineering", "Faculty of Dental Sciences", "Faculty of Urban and Aquatic Bioresources", "Faculty of Computing" }));

        jLabel7.setText("Search:");

        txtFilterStudent.setColumns(14);

        btnFilterStudent.setText("Filter");
        btnFilterStudent.addActionListener(this::btnFilterStudentActionPerformed);

        btnClearStudentFilter.setText("Show All");
        btnClearStudentFilter.addActionListener(this::btnClearStudentFilterActionPerformed);

        tblStudents.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "User ID", "Full Name", "Reg No", "Email", "Faculty", "Intake", "Hostel ID"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblStudent.setViewportView(tblStudents);

        javax.swing.GroupLayout pnlStudentsLayout = new javax.swing.GroupLayout(pnlStudents);
        pnlStudents.setLayout(pnlStudentsLayout);
        pnlStudentsLayout.setHorizontalGroup(
            pnlStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStudentsLayout.createSequentialGroup()
                .addGroup(pnlStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlStudentsLayout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addComponent(jLabel5)
                        .addGap(8, 8, 8)
                        .addComponent(cmbStudentHostelFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(jLabel6)
                        .addGap(8, 8, 8)
                        .addComponent(cmbStudentFacultyFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(jLabel7)
                        .addGap(8, 8, 8)
                        .addComponent(txtFilterStudent, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlStudentsLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(btnFilterStudent)
                        .addGap(8, 8, 8)
                        .addComponent(btnClearStudentFilter)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addComponent(tblStudent, javax.swing.GroupLayout.Alignment.TRAILING)
        );
        pnlStudentsLayout.setVerticalGroup(
            pnlStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStudentsLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(pnlStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbStudentHostelFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbStudentFacultyFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtFilterStudent, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlStudentsLayout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addGroup(pnlStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6)
                            .addComponent(jLabel7))))
                .addGap(18, 18, 18)
                .addGroup(pnlStudentsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnFilterStudent)
                    .addComponent(btnClearStudentFilter))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(tblStudent, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        tabMain.addTab("Students", pnlStudents);

        pnlContent.add(tabMain, java.awt.BorderLayout.PAGE_END);

        btnLogOut.setBackground(new java.awt.Color(204, 0, 0));
        btnLogOut.setForeground(new java.awt.Color(255, 255, 255));
        btnLogOut.setText("Logout");
        btnLogOut.addActionListener(this::btnLogOutActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(plnHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(plnSidebar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pnlContent, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnLogOut, javax.swing.GroupLayout.PREFERRED_SIZE, 196, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(plnHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(plnSidebar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlContent, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnLogOut)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnOverViewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOverViewActionPerformed
        tabMain.setSelectedIndex(0);
        loadKpis();
        loadBlockSummaryTable();
    }//GEN-LAST:event_btnOverViewActionPerformed

    private void btnHostelsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHostelsActionPerformed
        tabMain.setSelectedIndex(1);
        loadHostelsTable("", "ALL");
    }//GEN-LAST:event_btnHostelsActionPerformed

    private void btnWardensActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnWardensActionPerformed
        tabMain.setSelectedIndex(2);
        loadWardensTable("", "ALL");
    }//GEN-LAST:event_btnWardensActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        tabMain.setSelectedIndex(3);
        loadStudentsTable("ALL", "ALL", "");
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnFilterHostelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFilterHostelActionPerformed
        String status = (cmbHostelWardenFilter.getSelectedItem() != null)
            ? cmbHostelWardenFilter.getSelectedItem().toString() : "ALL";
        loadHostelsTable(txtFilterHostel.getText(), status);
    }//GEN-LAST:event_btnFilterHostelActionPerformed

    private void btnClearHostelFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearHostelFilterActionPerformed
        txtFilterHostel.setText("");
             cmbHostelWardenFilter.setSelectedItem("ALL");
        loadHostelsTable("", "ALL");
    }//GEN-LAST:event_btnClearHostelFilterActionPerformed

    private void btnFilterWardenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFilterWardenActionPerformed
        String status = (cmbWardenStatus.getSelectedItem() != null)
            ? cmbWardenStatus.getSelectedItem().toString() : "ALL";
        loadWardensTable(txtFilterWarden.getText(), status);
    }//GEN-LAST:event_btnFilterWardenActionPerformed

    private void btnClearWardenFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearWardenFilterActionPerformed
        txtFilterWarden.setText("");
        cmbWardenStatus.setSelectedItem("ALL");
        loadWardensTable("", "ALL");
    }//GEN-LAST:event_btnClearWardenFilterActionPerformed

    private void btnFilterStudentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFilterStudentActionPerformed
        String hostel = (cmbStudentHostelFilter.getSelectedItem() != null)
            ? cmbStudentHostelFilter.getSelectedItem().toString() : "ALL";
        String faculty = (cmbStudentFacultyFilter.getSelectedItem() != null)
            ? cmbStudentFacultyFilter.getSelectedItem().toString() : "ALL";
        loadStudentsTable(hostel, faculty, txtFilterStudent.getText());
    }//GEN-LAST:event_btnFilterStudentActionPerformed

    private void btnClearStudentFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearStudentFilterActionPerformed
        txtFilterStudent.setText("");
        cmbStudentHostelFilter.setSelectedItem("ALL");
        cmbStudentFacultyFilter.setSelectedItem("ALL");
        loadStudentsTable("ALL", "ALL", "");
    }//GEN-LAST:event_btnClearStudentFilterActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        new HostelManagementFrame().setVisible(true);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void btnComplaintsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnComplaintsActionPerformed
        new ComplaintManagementFrame("USR-ADM-001", "ADMIN", null).setVisible(true);
    }//GEN-LAST:event_btnComplaintsActionPerformed

    private void btnGatePassActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGatePassActionPerformed
       new GatePassManagementFrame().setVisible(true);
    }//GEN-LAST:event_btnGatePassActionPerformed

    private void btnNotificationsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNotificationsActionPerformed
        new SendNotificationFrame("USR-ADM-001", "ADMIN").setVisible(true);
    }//GEN-LAST:event_btnNotificationsActionPerformed

    private void btnFeeBillingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFeeBillingActionPerformed
        new FeeBillingForm().setVisible(true);
    }//GEN-LAST:event_btnFeeBillingActionPerformed

    private void btnRoomAllocationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRoomAllocationActionPerformed
        new RoomManagementFrame().setVisible(true);
    }//GEN-LAST:event_btnRoomAllocationActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        new HostelManagementFrame().setVisible(true);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void btnUsersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUsersActionPerformed
        try {
            com.hostel.model.User adminUser = new com.hostel.model.Admin(
                    "USR-ADM-001",
                    "System Administrator",
                    "admin@hostel.edu",
                    "0770000001",
                    true
            );
            UserManagementForm userForm = new UserManagementForm(adminUser);
            userForm.setLocationRelativeTo(this);
            userForm.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
            userForm.setVisible(true);
        } catch (com.hostel.exception.UnauthorizedAccessException ex) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Access Denied",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnUsersActionPerformed

    private void btnBedAllocationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBedAllocationActionPerformed
        new RoomInventoryFrame().setVisible(true);
    }//GEN-LAST:event_btnBedAllocationActionPerformed

    private void btnLogOutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogOutActionPerformed
        AuthHelper.logout(this);
        // TODO add your handling code here:
    }//GEN-LAST:event_btnLogOutActionPerformed

    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new AdminDashboardFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBedAllocation;
    private javax.swing.JButton btnClearHostelFilter;
    private javax.swing.JButton btnClearStudentFilter;
    private javax.swing.JButton btnClearWardenFilter;
    private javax.swing.JButton btnComplaints;
    private javax.swing.JButton btnFeeBilling;
    private javax.swing.JButton btnFilterHostel;
    private javax.swing.JButton btnFilterStudent;
    private javax.swing.JButton btnFilterWarden;
    private javax.swing.JButton btnGatePass;
    private javax.swing.JButton btnHostels;
    private javax.swing.JButton btnLogOut;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnNotifications;
    private javax.swing.JButton btnOverView;
    private javax.swing.JButton btnRoomAllocation;
    private javax.swing.JButton btnUsers;
    private javax.swing.JButton btnWardens;
    private javax.swing.JComboBox<String> cmbHostelWardenFilter;
    private javax.swing.JComboBox<String> cmbStudentFacultyFilter;
    private javax.swing.JComboBox<String> cmbStudentHostelFilter;
    private javax.swing.JComboBox<String> cmbWardenStatus;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblOccupancyTitle;
    private javax.swing.JLabel lblOccupancyVal;
    private javax.swing.JLabel lblOverdueTitle;
    private javax.swing.JLabel lblOverdueVal;
    private javax.swing.JLabel lblRevenueTitle;
    private javax.swing.JLabel lblRevenueVal;
    private javax.swing.JLabel lblStudentsTitle;
    private javax.swing.JLabel lblStudentsVal;
    private javax.swing.JLabel lblWardensTitle;
    private javax.swing.JLabel lblWardensVal;
    private javax.swing.JPanel plnHeader;
    private javax.swing.JLabel plnHeaderAD;
    private javax.swing.JLabel plnHeaderRA;
    private javax.swing.JPanel plnSidebar;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JPanel pnlHostels;
    private javax.swing.JPanel pnlKpiGrid;
    private javax.swing.JPanel pnlOccupancyVal;
    private javax.swing.JPanel pnlOverdueVal;
    private javax.swing.JPanel pnlRevenueVal;
    private javax.swing.JPanel pnlStudents;
    private javax.swing.JPanel pnlStudentsVal;
    private javax.swing.JPanel pnlWardens;
    private javax.swing.JPanel pnlWardensVal;
    private javax.swing.JTabbedPane tabMain;
    private javax.swing.JTable tblHostel;
    private javax.swing.JScrollPane tblHostels;
    private javax.swing.JTable tblOccupancy;
    private javax.swing.JScrollPane tblStudent;
    private javax.swing.JTable tblStudents;
    private javax.swing.JScrollPane tblWarden;
    private javax.swing.JTable tblWardens;
    private javax.swing.JTextField txtFilterHostel;
    private javax.swing.JTextField txtFilterStudent;
    private javax.swing.JTextField txtFilterWarden;
    // End of variables declaration//GEN-END:variables
}
