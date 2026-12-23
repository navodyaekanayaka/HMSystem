/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.hostel.ui;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author LapMart_lk
 */
public class ComplaintManagementFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ComplaintManagementFrame.class.getName());

    /**
     * Creates new form ComplaintManagementFrame
     */
    private final String dbUrl = "jdbc:mysql://localhost:3306/hostel_management_db";
    private final String dbUser = "root";
    private final String dbPassword = "";
    private int selectedComplaintId = -1;

    public ComplaintManagementFrame() {
        initComponents();
        setLocationRelativeTo(null);
        loadComplaintsTable();
    }
    
    private Connection getConnection() throws SQLException {
    return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
}

private void loadComplaintsTable() {
    String selectedStatus = cmbStatusFilter.getSelectedItem() == null ? "ALL" : cmbStatusFilter.getSelectedItem().toString();
    DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Student", "Anonymous", "Category", "Subject", "Status", "Submitted At", "Resolved At", "Remarks"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    String sql = "SELECT complaint_id, COALESCE(student_id, 'ANONYMOUS') AS student, is_anonymous, category, subject, status, submitted_at, resolved_at, COALESCE(resolution_remarks, '') AS remarks FROM complaints";
    if (!"ALL".equalsIgnoreCase(selectedStatus)) {
        sql += " WHERE status = ?";
    }
    sql += " ORDER BY submitted_at DESC";

    try (Connection conn = getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        if (!"ALL".equalsIgnoreCase(selectedStatus)) {
            ps.setString(1, selectedStatus);
        }
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("complaint_id"),
                    rs.getString("student"),
                    rs.getBoolean("is_anonymous") ? "Yes" : "No",
                    rs.getString("category"),
                    rs.getString("subject"),
                    rs.getString("status"),
                    rs.getString("submitted_at"),
                    rs.getString("resolved_at") == null ? "" : rs.getString("resolved_at"),
                    rs.getString("remarks")
                });
            }
        }
        tblComplaints.setModel(model);
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Failed to load complaints: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}

private void submitComplaint() {
    boolean isAnonymous = chkAnonymous.isSelected();
    String studentId = txtStudentId.getText().trim();
    String category = cmbCategory.getSelectedItem().toString();
    String subject = txtSubject.getText().trim();
    String description = txtDescription.getText().trim();

    if (!isAnonymous && studentId.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter Student ID or check Submit Anonymously.");
        return;
    }
    if (subject.isEmpty() || description.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Subject and Description are required.");
        return;
    }

    String formattedDateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    String insertComplaint = "INSERT INTO complaints (student_id, is_anonymous, category, subject, description, status, submitted_at) VALUES (?, ?, ?, ?, ?, 'PENDING', ?)";
    String insertNotification = "INSERT INTO notifications (student_id, complaint_id, title, message) VALUES (?, ?, ?, ?)";

    try (Connection conn = getConnection();
         PreparedStatement ps = conn.prepareStatement(insertComplaint, Statement.RETURN_GENERATED_KEYS)) {
        if (isAnonymous) {
            ps.setNull(1, Types.VARCHAR);
        } else {
            ps.setString(1, studentId);
        }
        ps.setBoolean(2, isAnonymous);
        ps.setString(3, category);
        ps.setString(4, subject);
        ps.setString(5, description);
        ps.setString(6, formattedDateTime);

        int rows = ps.executeUpdate();
        if (rows > 0) {
            int complaintId = -1;
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    complaintId = rs.getInt(1);
                }
            }
            if (!isAnonymous && complaintId != -1) {
                try (PreparedStatement nps = conn.prepareStatement(insertNotification)) {
                    nps.setString(1, studentId);
                    nps.setInt(2, complaintId);
                    nps.setString(3, "Complaint Submitted (#" + complaintId + ")");
                    nps.setString(4, "Your complaint '" + subject + "' was submitted on " + formattedDateTime);
                    nps.executeUpdate();
                }
            }
            JOptionPane.showMessageDialog(this, "Complaint #" + complaintId + " submitted at " + formattedDateTime);
            clearForm();
            loadComplaintsTable();
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}

private void resolveSelectedComplaint() {
    if (selectedComplaintId == -1) {
        JOptionPane.showMessageDialog(this, "Please select a complaint from the table first.");
        return;
    }
    String remarks = txtRemarks.getText().trim();
    if (remarks.isEmpty()) {
        remarks = "Resolved by warden.";
    }

    String updateSql = "UPDATE complaints SET status = 'RESOLVED', resolution_remarks = ?, resolved_at = NOW() WHERE complaint_id = ?";
    String fetchSql = "SELECT student_id, is_anonymous, subject FROM complaints WHERE complaint_id = ?";
    String notifySql = "INSERT INTO notifications (student_id, complaint_id, title, message) VALUES (?, ?, ?, ?)";

    try (Connection conn = getConnection()) {
        try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
            ps.setString(1, remarks);
            ps.setInt(2, selectedComplaintId);
            ps.executeUpdate();
        }

        try (PreparedStatement fps = conn.prepareStatement(fetchSql)) {
            fps.setInt(1, selectedComplaintId);
            try (ResultSet rs = fps.executeQuery()) {
                if (rs.next()) {
                    String studentId = rs.getString("student_id");
                    boolean isAnon = rs.getBoolean("is_anonymous");
                    String subject = rs.getString("subject");

                    try (PreparedStatement nps = conn.prepareStatement(notifySql)) {
                        if (isAnon || studentId == null) {
                            nps.setNull(1, Types.VARCHAR);
                        } else {
                            nps.setString(1, studentId);
                        }
                        nps.setInt(2, selectedComplaintId);
                        nps.setString(3, "Complaint Resolved (#" + selectedComplaintId + ")");
                        nps.setString(4, "Complaint '" + subject + "' has been resolved. Remarks: " + remarks);
                        nps.executeUpdate();
                    }
                }
            }
        }
        JOptionPane.showMessageDialog(this, "Complaint #" + selectedComplaintId + " marked as RESOLVED and notification created.");
        clearForm();
        loadComplaintsTable();
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Error resolving complaint: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}

private void viewNotifications() {
    String studentFilter = txtStudentId.getText().trim();
    String sql = "SELECT title, message, created_at FROM notifications";
    if (!studentFilter.isEmpty()) {
        sql += " WHERE student_id = ? OR student_id IS NULL";
    }
    sql += " ORDER BY created_at DESC LIMIT 20";

    StringBuilder sb = new StringBuilder();
    try (Connection conn = getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        if (!studentFilter.isEmpty()) {
            ps.setString(1, studentFilter);
        }
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sb.append("[").append(rs.getString("created_at")).append("] ")
                  .append(rs.getString("title")).append("\n")
                  .append(rs.getString("message")).append("\n\n");
            }
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Failed to load notifications: " + e.getMessage());
        return;
    }

    if (sb.length() == 0) {
        sb.append("No notifications found.");
    }
    JOptionPane.showMessageDialog(this, sb.toString(), "Notifications", JOptionPane.INFORMATION_MESSAGE);
}

private void exportToCsv() {
    JFileChooser chooser = new JFileChooser();
    chooser.setSelectedFile(new File("complaints_report.csv"));
    if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
        return;
    }

    File file = chooser.getSelectedFile();
    if (!file.getName().toLowerCase().endsWith(".csv")) {
        file = new File(file.getAbsolutePath() + ".csv");
    }

    String sql = "SELECT complaint_id, COALESCE(student_id, 'ANONYMOUS'), is_anonymous, category, subject, status, submitted_at, COALESCE(resolved_at, ''), COALESCE(resolution_remarks, '') FROM complaints ORDER BY submitted_at DESC";

    try (Connection conn = getConnection();
         Statement st = conn.createStatement();
         ResultSet rs = st.executeQuery(sql);
         PrintWriter pw = new PrintWriter(new FileWriter(file))) {
        pw.println("Complaint ID,Student ID,Anonymous,Category,Subject,Status,Submitted At,Resolved At,Remarks");
        while (rs.next()) {
            pw.printf("%d,\"%s\",%b,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                rs.getInt(1),
                rs.getString(2),
                rs.getBoolean(3),
                rs.getString(4).replace("\"", "\"\""),
                rs.getString(5).replace("\"", "\"\""),
                rs.getString(6),
                rs.getString(7),
                rs.getString(8),
                rs.getString(9).replace("\"", "\"\"")
            );
        }
        JOptionPane.showMessageDialog(this, "Exported to:\n" + file.getAbsolutePath());
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Export failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}

private void clearForm() {
    chkAnonymous.setSelected(false);
    txtStudentId.setEnabled(true);
    txtSubject.setText("");
    txtDescription.setText("");
    txtRemarks.setText("");
    selectedComplaintId = -1;
    lblSelectedInfo.setText("Selected Complaint ID: None");
}
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        pnlForm = new javax.swing.JPanel();
        lblStudentId = new javax.swing.JLabel();
        txtStudentId = new javax.swing.JTextField();
        chkAnonymous = new javax.swing.JCheckBox();
        lblCategory = new javax.swing.JLabel();
        cmbCategory = new javax.swing.JComboBox<>();
        lblSubject = new javax.swing.JLabel();
        txtSubject = new javax.swing.JTextField();
        lblDescription = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtDescription = new javax.swing.JTextArea();
        lblRemarks = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtRemarks = new javax.swing.JTextArea();
        btnSubmit = new javax.swing.JButton();
        btnResolve = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        pnlMain = new javax.swing.JPanel();
        lblFilter = new javax.swing.JLabel();
        cmbStatusFilter = new javax.swing.JComboBox<>();
        btnRefresh = new javax.swing.JButton();
        btnNotifications = new javax.swing.JButton();
        btnExport = new javax.swing.JButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblComplaints = new javax.swing.JTable();
        lblSelectedInfo = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("UniServe - Complaint Management");
        setBackground(new java.awt.Color(244, 246, 250));
        setPreferredSize(new java.awt.Dimension(1050, 680));
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(30, 41, 59));
        jPanel1.setLayout(new java.awt.BorderLayout(5, 0));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Complaint Management & Notifications");
        jPanel1.add(lblTitle, java.awt.BorderLayout.CENTER);

        lblSubtitle.setForeground(new java.awt.Color(203, 213, 225));
        lblSubtitle.setText("Track complaints, anonymous reports, resolutions & Excel exports");
        jPanel1.add(lblSubtitle, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(jPanel1, java.awt.BorderLayout.PAGE_START);

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));
        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0), "Submit / Manage Complaint"));
        pnlForm.setPreferredSize(new java.awt.Dimension(250, 550));
        pnlForm.setLayout(new java.awt.GridLayout(14, 1, 5, 5));

        lblStudentId.setForeground(new java.awt.Color(71, 85, 105));
        lblStudentId.setText("Student ID");
        pnlForm.add(lblStudentId);
        pnlForm.add(txtStudentId);

        chkAnonymous.setForeground(new java.awt.Color(15, 23, 42));
        chkAnonymous.setText("Submit Anonymously");
        chkAnonymous.addActionListener(this::chkAnonymousActionPerformed);
        pnlForm.add(chkAnonymous);

        lblCategory.setForeground(new java.awt.Color(71, 85, 105));
        lblCategory.setText("Category");
        pnlForm.add(lblCategory);

        cmbCategory.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Water", "Electricity", "Furniture", "Internet", "Noise", "Security", "Other" }));
        cmbCategory.setToolTipText("");
        pnlForm.add(cmbCategory);

        lblSubject.setForeground(new java.awt.Color(71, 85, 105));
        lblSubject.setText("Subject");
        pnlForm.add(lblSubject);
        pnlForm.add(txtSubject);

        lblDescription.setForeground(new java.awt.Color(71, 85, 105));
        lblDescription.setText("Description");
        pnlForm.add(lblDescription);

        txtDescription.setColumns(4);
        txtDescription.setLineWrap(true);
        txtDescription.setRows(5);
        txtDescription.setWrapStyleWord(true);
        jScrollPane1.setViewportView(txtDescription);

        pnlForm.add(jScrollPane1);

        lblRemarks.setText("Resolution Remarks (Warden)");
        pnlForm.add(lblRemarks);

        txtRemarks.setColumns(3);
        txtRemarks.setLineWrap(true);
        txtRemarks.setRows(5);
        txtRemarks.setWrapStyleWord(true);
        jScrollPane2.setViewportView(txtRemarks);

        pnlForm.add(jScrollPane2);

        btnSubmit.setBackground(new java.awt.Color(37, 99, 235));
        btnSubmit.setForeground(new java.awt.Color(255, 255, 255));
        btnSubmit.setText("Submit Complaint");
        btnSubmit.addActionListener(this::btnSubmitActionPerformed);
        pnlForm.add(btnSubmit);

        btnResolve.setBackground(new java.awt.Color(22, 163, 74));
        btnResolve.setForeground(new java.awt.Color(255, 255, 255));
        btnResolve.setText("Mark Resolved");
        btnResolve.addActionListener(this::btnResolveActionPerformed);
        pnlForm.add(btnResolve);

        btnClear.setBackground(new java.awt.Color(100, 116, 139));
        btnClear.setForeground(new java.awt.Color(255, 255, 255));
        btnClear.setText("Clear");
        btnClear.addActionListener(this::btnClearActionPerformed);
        pnlForm.add(btnClear);

        getContentPane().add(pnlForm, java.awt.BorderLayout.LINE_START);

        pnlMain.setBackground(new java.awt.Color(255, 255, 255));
        pnlMain.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        lblFilter.setForeground(new java.awt.Color(71, 85, 105));
        lblFilter.setText("Status:");

        cmbStatusFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ALL", "PENDING", "IN_PROGRESS", "RESOLVED" }));
        cmbStatusFilter.addActionListener(this::cmbStatusFilterActionPerformed);

        btnRefresh.setBackground(new java.awt.Color(100, 116, 139));
        btnRefresh.setForeground(new java.awt.Color(255, 255, 255));
        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);

        btnNotifications.setBackground(new java.awt.Color(30, 41, 59));
        btnNotifications.setForeground(new java.awt.Color(255, 255, 255));
        btnNotifications.setText("View Notifications");
        btnNotifications.addActionListener(this::btnNotificationsActionPerformed);

        btnExport.setBackground(new java.awt.Color(15, 118, 110));
        btnExport.setForeground(new java.awt.Color(255, 255, 255));
        btnExport.setText("Export to Excel (CSV)");
        btnExport.addActionListener(this::btnExportActionPerformed);

        jScrollPane4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jScrollPane4MouseClicked(evt);
            }
        });

        tblComplaints.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4", "null", "null", "null", "null", "null"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblComplaints.setRowHeight(26);
        jScrollPane4.setViewportView(tblComplaints);

        lblSelectedInfo.setForeground(new java.awt.Color(71, 85, 105));
        lblSelectedInfo.setText("Selected Complaint ID: None");

        javax.swing.GroupLayout pnlMainLayout = new javax.swing.GroupLayout(pnlMain);
        pnlMain.setLayout(pnlMainLayout);
        pnlMainLayout.setHorizontalGroup(
            pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMainLayout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane4)
                    .addGroup(pnlMainLayout.createSequentialGroup()
                        .addComponent(lblSelectedInfo)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(pnlMainLayout.createSequentialGroup()
                        .addComponent(lblFilter)
                        .addGap(18, 18, 18)
                        .addComponent(cmbStatusFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(125, 125, 125)
                        .addComponent(btnRefresh)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnNotifications)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnExport)))
                .addContainerGap())
        );
        pnlMainLayout.setVerticalGroup(
            pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMainLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFilter)
                    .addComponent(cmbStatusFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefresh)
                    .addComponent(btnNotifications)
                    .addComponent(btnExport))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 446, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblSelectedInfo)
                .addGap(16, 16, 16))
        );

        getContentPane().add(pnlMain, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        loadComplaintsTable();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void chkAnonymousActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkAnonymousActionPerformed
        txtStudentId.setEnabled(!chkAnonymous.isSelected());
        if (chkAnonymous.isSelected()) {
            txtStudentId.setText("");
        }
    }//GEN-LAST:event_chkAnonymousActionPerformed

    private void btnSubmitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitActionPerformed
        submitComplaint();
    }//GEN-LAST:event_btnSubmitActionPerformed

    private void btnResolveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResolveActionPerformed
        resolveSelectedComplaint();
    }//GEN-LAST:event_btnResolveActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        clearForm();
    }//GEN-LAST:event_btnClearActionPerformed

    private void cmbStatusFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusFilterActionPerformed
        loadComplaintsTable();
    }//GEN-LAST:event_cmbStatusFilterActionPerformed

    private void btnExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportActionPerformed
        exportToCsv();
    }//GEN-LAST:event_btnExportActionPerformed

    private void btnNotificationsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNotificationsActionPerformed
        viewNotifications();
    }//GEN-LAST:event_btnNotificationsActionPerformed

    private void jScrollPane4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jScrollPane4MouseClicked
        int row = tblComplaints.getSelectedRow();
        if (row >= 0) {
            selectedComplaintId = Integer.parseInt(tblComplaints.getValueAt(row, 0).toString());
            lblSelectedInfo.setText("Selected Complaint ID: #" + selectedComplaintId);
            txtRemarks.setText(tblComplaints.getValueAt(row, 8) == null ? "" : tblComplaints.getValueAt(row, 8).toString());
        }
    }//GEN-LAST:event_jScrollPane4MouseClicked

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
        java.awt.EventQueue.invokeLater(() -> new ComplaintManagementFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnExport;
    private javax.swing.JButton btnNotifications;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnResolve;
    private javax.swing.JButton btnSubmit;
    private javax.swing.JCheckBox chkAnonymous;
    private javax.swing.JComboBox<String> cmbCategory;
    private javax.swing.JComboBox<String> cmbStatusFilter;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JLabel lblCategory;
    private javax.swing.JLabel lblDescription;
    private javax.swing.JLabel lblFilter;
    private javax.swing.JLabel lblRemarks;
    private javax.swing.JLabel lblSelectedInfo;
    private javax.swing.JLabel lblStudentId;
    private javax.swing.JLabel lblSubject;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlMain;
    private javax.swing.JTable tblComplaints;
    private javax.swing.JTextArea txtDescription;
    private javax.swing.JTextArea txtRemarks;
    private javax.swing.JTextField txtStudentId;
    private javax.swing.JTextField txtSubject;
    // End of variables declaration//GEN-END:variables
}
