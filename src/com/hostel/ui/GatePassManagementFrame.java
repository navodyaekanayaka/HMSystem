/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.hostel.ui;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import com.hostel.dao.GateLogDAO;
import com.hostel.model.LeaveLog;
import com.hostel.model.VisitorLog;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import com.hostel.util.FileExportUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;

/**
 *
 * @author LapMart_lk
 */
public class GatePassManagementFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(GatePassManagementFrame.class.getName());

    /**
     * Creates new form GatePassManagementFrame
     */
    private com.hostel.dao.GateLogDAO gateLogDAO;

public GatePassManagementFrame() {
        initComponents();
        this.gateLogDAO = new com.hostel.dao.GateLogDAO();
        setLocationRelativeTo(null);
        loadLeaveLogs();
        loadVisitorLogs();
    }

    private void exportCurrentTabToCSV() {
        boolean isLeaveTab = (jTabbedPane1.getSelectedIndex() == 0);
        JTable targetTable = isLeaveTab ? tblLeaveLogs : tblVisitorLogs;
        String defaultName = isLeaveTab ? "gate_pass_leave_logs.csv" : "visitor_logs.csv";

        if (targetTable.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                this,
                "There are no records to export in this tab.",
                "No Data",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Report as CSV");
        chooser.setSelectedFile(new File(defaultName));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            try {
                FileExportUtil.exportTableToCSV(targetTable, file);
                JOptionPane.showMessageDialog(
                    this,
                    "Report exported successfully to:\n" + file.getAbsolutePath(),
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Export failed: " + ex.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

private void loadLeaveLogs() {
    javax.swing.table.DefaultTableModel model =
        (javax.swing.table.DefaultTableModel) tblLeaveLogs.getModel();
    model.setRowCount(0);
    try {
        java.util.List<com.hostel.model.LeaveLog> list = gateLogDAO.getAllLeaveLogs();
        if (list == null) {
            return;
        }
        for (com.hostel.model.LeaveLog l : list) {
            model.addRow(new Object[]{
                l.getLeaveId(),
                l.getStudentId(),
                l.getDestination(),
                l.getDepartureTime(),
                l.getExpectedReturn()
            });
        }
    } catch (java.sql.SQLException ex) {
        javax.swing.JOptionPane.showMessageDialog(
            this,
            "Failed to load leave logs: " + ex.getMessage(),
            "Database Error",
            javax.swing.JOptionPane.ERROR_MESSAGE
        );
    }
}

private void loadVisitorLogs() {
    javax.swing.table.DefaultTableModel model =
        (javax.swing.table.DefaultTableModel) tblVisitorLogs.getModel();
    model.setRowCount(0);
    try {
        java.util.List<com.hostel.model.VisitorLog> list = gateLogDAO.getAllVisitorLogs();
        if (list == null) {
            return;
        }
        for (com.hostel.model.VisitorLog v : list) {
            model.addRow(new Object[]{
                v.getVisitorId(),
                v.getStudentId(),
                v.getVisitorName(),
                v.getCheckIn(),
                v.getCheckOut()
            });
        }
    } catch (java.sql.SQLException ex) {
        javax.swing.JOptionPane.showMessageDialog(
            this,
            "Failed to load visitor logs: " + ex.getMessage(),
            "Database Error",
            javax.swing.JOptionPane.ERROR_MESSAGE
        );
    }
}


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        JScrollPane = new javax.swing.JScrollPane();
        tblLeaveLogs = new javax.swing.JTable();
        btnRefreshLeave = new javax.swing.JButton();
        btnExportLeave = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        JScrollPanel = new javax.swing.JScrollPane();
        tblVisitorLogs = new javax.swing.JTable();
        btnRefreshVisitor = new javax.swing.JButton();
        btnExportVisitor = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Gate Pass & Visitor Logs");

        jPanel1.setBackground(new java.awt.Color(22, 36, 62));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel1.setText("Gate Pass & Visitor Logs");
        jPanel1.add(jLabel1, java.awt.BorderLayout.CENTER);

        getContentPane().add(jPanel1, java.awt.BorderLayout.PAGE_START);

        tblLeaveLogs.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Log ID", "Student ID", "Reason", "Out Time", "Expected In"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        JScrollPane.setViewportView(tblLeaveLogs);

        btnRefreshLeave.setText("Refresh");
        btnRefreshLeave.addActionListener(this::btnRefreshLeaveActionPerformed);

        btnExportLeave.setText("Export");
        btnExportLeave.addActionListener(this::btnExportLeaveActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(btnRefreshLeave)
                        .addGap(18, 18, 18)
                        .addComponent(btnExportLeave)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(JScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 828, Short.MAX_VALUE)))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(JScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 36, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRefreshLeave)
                    .addComponent(btnExportLeave))
                .addContainerGap())
        );

        jTabbedPane1.addTab("Leave / Gate Pass", jPanel2);

        tblVisitorLogs.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Visitor ID", "Student ID", "Visitor Name", "Entry Time", "Exit Time"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        JScrollPanel.setViewportView(tblVisitorLogs);

        btnRefreshVisitor.setText("Refresh");
        btnRefreshVisitor.addActionListener(this::btnRefreshVisitorActionPerformed);

        btnExportVisitor.setText("Export");
        btnExportVisitor.addActionListener(this::btnExportVisitorActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnRefreshVisitor)
                .addGap(18, 18, 18)
                .addComponent(btnExportVisitor)
                .addContainerGap(666, Short.MAX_VALUE))
            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel3Layout.createSequentialGroup()
                    .addComponent(JScrollPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 828, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(469, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRefreshVisitor)
                    .addComponent(btnExportVisitor))
                .addContainerGap())
            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel3Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(JScrollPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 421, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(71, Short.MAX_VALUE)))
        );

        jTabbedPane1.addTab("Visitor Logs", jPanel3);

        getContentPane().add(jTabbedPane1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>                        

    private void exportTableToCSV(javax.swing.JTable table, String defaultFileName) {
    if (table.getRowCount() == 0) {
        javax.swing.JOptionPane.showMessageDialog(this, "No records to export.");
        return;
    }
    javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
    chooser.setDialogTitle("Save Report as CSV");
    chooser.setSelectedFile(new java.io.File(defaultFileName));

    if (chooser.showSaveDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {
        java.io.File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new java.io.File(file.getAbsolutePath() + ".csv");
        }
        try {
            com.hostel.util.FileExportUtil.exportTableToCSV(table, file);
            javax.swing.JOptionPane.showMessageDialog(this, "Report saved to:\n" + file.getAbsolutePath());
        } catch (java.io.IOException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage());
        }
    }
}
    
    
    private void btnRefreshVisitorActionPerformed(java.awt.event.ActionEvent evt) {                                                  
        loadVisitorLogs();
    }                                                 

    private void btnRefreshLeaveActionPerformed(java.awt.event.ActionEvent evt) {                                                
        loadLeaveLogs();
    }                                               

    private void btnExportVisitorActionPerformed(java.awt.event.ActionEvent evt) {                                                 
        exportTableToCSV(tblVisitorLogs, "visitor_logs.csv");
    }                                                

    private void btnExportLeaveActionPerformed(java.awt.event.ActionEvent evt) {                                               
        exportTableToCSV(tblLeaveLogs, "gate_pass_leave_logs.csv");
    }                                              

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
        java.awt.EventQueue.invokeLater(() -> new GatePassManagementFrame().setVisible(true));
    }

    // Variables declaration - do not modify                     
    private javax.swing.JScrollPane JScrollPane;
    private javax.swing.JScrollPane JScrollPanel;
    private javax.swing.JButton btnExportLeave;
    private javax.swing.JButton btnExportVisitor;
    private javax.swing.JButton btnRefreshLeave;
    private javax.swing.JButton btnRefreshVisitor;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable tblLeaveLogs;
    private javax.swing.JTable tblVisitorLogs;
    // End of variables declaration                   
}
