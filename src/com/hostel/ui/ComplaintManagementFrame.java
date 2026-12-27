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
    private final String currentUserId;
    private final String currentRole;
    private final String currentHostelId;
    private int selectedComplaintId = -1;

    public ComplaintManagementFrame() {
        this("USR-ADM-001", "ADMIN", null);
    }

    public ComplaintManagementFrame(String userId, String role, String hostelId) {
        this.currentUserId = userId;
        this.currentRole = role != null ? role.toUpperCase() : "ADMIN";
        this.currentHostelId = hostelId;
        initComponents();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        configureForRole();
        loadComplaintsTable();
    }

private void configureForRole() {
    boolean isStaff = "STAFF".equals(currentRole);
    if (isStaff) {
        lblTitle.setText("Maintenance Complaints (Staff View)");
    } else {
        lblTitle.setText("Complaint Management (" + currentRole + " View)");
    }
}

    private Connection getConnection() throws SQLException {
        return com.hostel.util.DBConnection.getConnection();
    }

private void loadComplaintsTable() {
    String selectedStatus = cmbStatusFilter.getSelectedItem() == null
            ? "ALL" : cmbStatusFilter.getSelectedItem().toString();
    boolean isStaff = "STAFF".equals(currentRole);

    String[] columns = isStaff
            ? new String[]{"ID", "Room No", "Category", "Subject", "Description", "Status", "Submitted At", "Resolved At", "Remarks"}
            : new String[]{"ID", "Student", "Room No", "Anonymous", "Category", "Subject", "Description", "Status", "Submitted At", "Resolved At", "Resolved By", "Remarks"};

    DefaultTableModel model = new DefaultTableModel(columns, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    StringBuilder sql = new StringBuilder(
        "SELECT c.complaint_id, " +
        "COALESCE(c.student_id, 'ANONYMOUS') AS student, " +
        "COALESCE(a.room_no, 'N/A') AS room_no, " +
        "c.is_anonymous, c.category, c.subject, c.description, c.status, " +
        "c.created_at, c.resolved_at, " +
        "COALESCE(CONCAT(c.resolved_by, ' - ', u.full_name), '') AS resolved_by_info, " +
        "COALESCE(c.resolution_remarks, '') AS remarks " +
        "FROM complaints c " +
        "LEFT JOIN allocations a ON c.student_id = a.student_id AND a.status = 'ACTIVE' " +
        "LEFT JOIN users u ON c.resolved_by = u.user_id "
    );

    if (!"ALL".equalsIgnoreCase(selectedStatus)) {
        sql.append("WHERE c.status = ? ");
    }
    sql.append("ORDER BY c.created_at DESC");

    try (Connection conn = com.hostel.util.DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql.toString())) {

        if (!"ALL".equalsIgnoreCase(selectedStatus)) {
            ps.setString(1, selectedStatus);
        }

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                if (isStaff) {
                    model.addRow(new Object[]{
                        rs.getInt("complaint_id"),
                        rs.getString("room_no"),
                        rs.getString("category"),
                        rs.getString("subject"),
                        rs.getString("description"),
                        rs.getString("status"),
                        rs.getString("created_at"),
                        rs.getString("resolved_at") == null ? "" : rs.getString("resolved_at"),
                        rs.getString("remarks")
                    });
                } else {
                    model.addRow(new Object[]{
                        rs.getInt("complaint_id"),
                        rs.getString("student"),
                        rs.getString("room_no"),
                        rs.getBoolean("is_anonymous") ? "Yes" : "No",
                        rs.getString("category"),
                        rs.getString("subject"),
                        rs.getString("description"),
                        rs.getString("status"),
                        rs.getString("created_at"),
                        rs.getString("resolved_at") == null ? "" : rs.getString("resolved_at"),
                        rs.getString("resolved_by_info"),
                        rs.getString("remarks")
                    });
                }
            }
        }
        tblComplaints.setModel(model);
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Failed to load complaints: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
    }
    tblComplaints.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
for (int i = 0; i < tblComplaints.getColumnCount(); i++) {
    tblComplaints.getColumnModel().getColumn(i).setPreferredWidth(115);
}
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

    String sql = "SELECT complaint_id, COALESCE(student_id, 'ANONYMOUS'), is_anonymous, category, subject, status, created_at, COALESCE(resolved_at, ''), COALESCE(resolution_remarks, '') FROM complaints ORDER BY created_at DESC";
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
        pnlMain = new javax.swing.JPanel();
        lblFilter = new javax.swing.JLabel();
        cmbStatusFilter = new javax.swing.JComboBox<>();
        btnRefresh = new javax.swing.JButton();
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
        lblTitle.setText("Complaint Management");
        jPanel1.add(lblTitle, java.awt.BorderLayout.CENTER);

        lblSubtitle.setForeground(new java.awt.Color(203, 213, 225));
        lblSubtitle.setText("Track complaints, anonymous reports, resolutions & Excel exports");
        jPanel1.add(lblSubtitle, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(jPanel1, java.awt.BorderLayout.PAGE_START);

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
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 389, Short.MAX_VALUE)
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

    private void cmbStatusFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusFilterActionPerformed
        loadComplaintsTable();
    }//GEN-LAST:event_cmbStatusFilterActionPerformed

    private void btnExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportActionPerformed
        exportToCsv();
    }//GEN-LAST:event_btnExportActionPerformed

    private void jScrollPane4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jScrollPane4MouseClicked
    int row = tblComplaints.getSelectedRow();
    if (row >= 0) {
        selectedComplaintId = Integer.parseInt(tblComplaints.getValueAt(row, 0).toString());
        lblSelectedInfo.setText("Selected Complaint ID: #" + selectedComplaintId);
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
    private javax.swing.JButton btnExport;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JComboBox<String> cmbStatusFilter;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JLabel lblFilter;
    private javax.swing.JLabel lblSelectedInfo;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlMain;
    private javax.swing.JTable tblComplaints;
    // End of variables declaration//GEN-END:variables
}
