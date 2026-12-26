
package com.hostel.ui;

import com.hostel.dao.GateLogDAO;
import com.hostel.model.LeaveLog;
import com.hostel.model.VisitorLog;
import com.hostel.util.FileExportUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author LapMart_lk
 */
public class GatePassManagementFrame extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(GatePassManagementFrame.class.getName());

    private GateLogDAO gateLogDAO;
    private JButton btnExportLogs;

    /**
     * Creates new form GatePassManagementFrame
     */
    public GatePassManagementFrame() {
        initComponents();
        initCustomComponents();
        this.gateLogDAO = new GateLogDAO();
        setLocationRelativeTo(null);
        loadLeaveLogs();
        loadVisitorLogs();
    }

    /**
     * Adds the Export button outside NetBeans' guarded initComponents() block
     * so opening the form in Design view will not overwrite it.
     */
    private void initCustomComponents() {
        jPanel1.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        btnExportLogs = new JButton("Export Monthly Audit (.txt)");
        btnExportLogs.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnExportLogs.setFocusPainted(false);
        btnExportLogs.setBackground(new Color(29, 78, 216));
        btnExportLogs.setForeground(Color.WHITE);
        btnExportLogs.setOpaque(true);
        btnExportLogs.setBorderPainted(false);
        btnExportLogs.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btnExportLogs.addActionListener(e -> openExportMonthlyDialog());

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        headerActions.setOpaque(false);
        headerActions.add(btnExportLogs);

        jPanel1.add(headerActions, BorderLayout.LINE_END);
    }

    private void openExportMonthlyDialog() {
        JDialog dialog = new JDialog(this, "Export Monthly Gate Pass & Visitor Logs", true);
        dialog.setLayout(new BorderLayout(0, 12));
        dialog.setResizable(false);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(18, 20, 8, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        YearMonth currentYm = YearMonth.now();

        // Year selector (disable thousands separator comma)
        JSpinner spnYear = new JSpinner(new SpinnerNumberModel(currentYm.getYear(), 2000, 2100, 1));
        spnYear.setEditor(new JSpinner.NumberEditor(spnYear, "#"));

        // Month selector
        String[] monthItems = new String[12];
        for (int m = 1; m <= 12; m++) {
            String monthName = Month.of(m).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            monthItems[m - 1] = String.format("%02d - %s", m, monthName);
        }
        JComboBox<String> cmbMonth = new JComboBox<>(monthItems);
        cmbMonth.setSelectedIndex(currentYm.getMonthValue() - 1);

        // Log types to include
        JCheckBox chkLeave = new JCheckBox("Leave / Gate Pass Logs", true);
        JCheckBox chkVisitor = new JCheckBox("Visitor Logs", true);

        // Optional output directory
        JTextField txtFolder = new JTextField(22);
        txtFolder.setToolTipText("Leave empty to save in the application folder");
        JButton btnBrowse = new JButton("Browse...");
        btnBrowse.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Select Export Folder");
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (chooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                txtFolder.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        JPanel folderPanel = new JPanel(new BorderLayout(6, 0));
        folderPanel.add(txtFolder, BorderLayout.CENTER);
        folderPanel.add(btnBrowse, BorderLayout.EAST);

        // Row 0: Year
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Year:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(spnYear, gbc);

        // Row 1: Month
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Month:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(cmbMonth, gbc);

        // Row 2: Export checkboxes
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Include:"), gbc);
        JPanel checkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        checkPanel.add(chkLeave);
        checkPanel.add(chkVisitor);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(checkPanel, gbc);

        // Row 3: Optional folder
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(new JLabel("Save Folder:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(folderPanel, gbc);

        // Action buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 6, 12));
        JButton btnCancel = new JButton("Cancel");
        JButton btnDoExport = new JButton("Export .txt");

        btnCancel.addActionListener(e -> dialog.dispose());
        btnDoExport.addActionListener(e -> {
            boolean includeLeave = chkLeave.isSelected();
            boolean includeVisitor = chkVisitor.isSelected();

            if (!includeLeave && !includeVisitor) {
                JOptionPane.showMessageDialog(
                    dialog,
                    "Please select at least one log type to export.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            int year = (Integer) spnYear.getValue();
            int month = cmbMonth.getSelectedIndex() + 1;
            YearMonth selectedYm = YearMonth.of(year, month);

            String folderPath = txtFolder.getText().trim();
            File outputDir = folderPath.isEmpty() ? null : new File(folderPath);
            if (outputDir != null && outputDir.exists() && !outputDir.isDirectory()) {
                JOptionPane.showMessageDialog(
                    dialog,
                    "The selected save path is not a valid folder.",
                    "Invalid Folder",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            boolean exported = exportLogsForMonth(selectedYm, includeLeave, includeVisitor, outputDir, dialog);
            if (exported) {
                dialog.dispose();
            }
        });

        buttonPanel.add(btnCancel);
        buttonPanel.add(btnDoExport);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(btnDoExport);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private boolean exportLogsForMonth(
            YearMonth selectedYm,
            boolean includeLeave,
            boolean includeVisitor,
            File outputDir,
            JDialog parentDialog
    ) {
        try {
            List<String> leaveRows = new ArrayList<>();
            List<String> visitorRows = new ArrayList<>();

            if (includeLeave) {
                List<LeaveLog> allLeave = gateLogDAO.getAllLeaveLogs();
                if (allLeave != null) {
                    for (LeaveLog l : allLeave) {
                        if (matchesYearMonth(l.getDepartureTime(), selectedYm)) {
                            leaveRows.add(String.format(
                                "Log ID: %s | Student ID: %s | Reason: %s | Out Time: %s | Expected In: %s",
                                valueOrDash(l.getLeaveId()),
                                valueOrDash(l.getStudentId()),
                                valueOrDash(l.getDestination()),
                                valueOrDash(l.getDepartureTime()),
                                valueOrDash(l.getExpectedReturn())
                            ));
                        }
                    }
                }
            }

            if (includeVisitor) {
                List<VisitorLog> allVisitors = gateLogDAO.getAllVisitorLogs();
                if (allVisitors != null) {
                    for (VisitorLog v : allVisitors) {
                        if (matchesYearMonth(v.getCheckIn(), selectedYm)) {
                            visitorRows.add(String.format(
                                "Visitor ID: %s | Student ID: %s | Visitor Name: %s | Entry Time: %s | Exit Time: %s",
                                valueOrDash(v.getVisitorId()),
                                valueOrDash(v.getStudentId()),
                                valueOrDash(v.getVisitorName()),
                                valueOrDash(v.getCheckIn()),
                                valueOrDash(v.getCheckOut())
                            ));
                        }
                    }
                }
            }

            boolean nothingMatched = (!includeLeave || leaveRows.isEmpty())
                    && (!includeVisitor || visitorRows.isEmpty());
            if (nothingMatched) {
                int confirm = JOptionPane.showConfirmDialog(
                    parentDialog,
                    "No matching logs found for " + selectedYm + ".\nDo you still want to create empty report file(s)?",
                    "No Records Found",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE
                );
                if (confirm != JOptionPane.YES_OPTION) {
                    return false;
                }
            }

            StringBuilder summary = new StringBuilder();
            summary.append("Monthly audit export completed for ").append(selectedYm).append(":\n\n");

            if (includeLeave) {
                String leaveFile = FileExportUtil.exportMonthlyAudit("leave_logs", leaveRows, selectedYm, outputDir);
                summary.append("- Leave / Gate Pass (").append(leaveRows.size()).append(" records)\n")
                       .append("  ").append(leaveFile).append("\n\n");
            }

            if (includeVisitor) {
                String visitorFile = FileExportUtil.exportMonthlyAudit("visitor_logs", visitorRows, selectedYm, outputDir);
                summary.append("- Visitor Logs (").append(visitorRows.size()).append(" records)\n")
                       .append("  ").append(visitorFile);
            }

            JOptionPane.showMessageDialog(
                parentDialog,
                summary.toString(),
                "Export Successful",
                JOptionPane.INFORMATION_MESSAGE
            );
            return true;

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                parentDialog,
                "Failed to read logs from database: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
            return false;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                parentDialog,
                "Failed to write audit text file: " + ex.getMessage(),
                "File Export Error",
                JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    /**
     * Safely compares Timestamp, Date, LocalDateTime, LocalDate, or ISO text
     * against the target YearMonth (compatible with Java 8+).
     */
    private boolean matchesYearMonth(Object dateValue, YearMonth target) {
        if (dateValue == null) {
            return false;
        }
        YearMonth recordYm = null;
        if (dateValue instanceof Timestamp) {
            recordYm = YearMonth.from(((Timestamp) dateValue).toLocalDateTime());
        } else if (dateValue instanceof java.sql.Date) {
            recordYm = YearMonth.from(((java.sql.Date) dateValue).toLocalDate());
        } else if (dateValue instanceof LocalDateTime) {
            recordYm = YearMonth.from((LocalDateTime) dateValue);
        } else if (dateValue instanceof LocalDate) {
            recordYm = YearMonth.from((LocalDate) dateValue);
        } else if (dateValue instanceof java.util.Date) {
            recordYm = YearMonth.from(
                ((java.util.Date) dateValue).toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
            );
        } else {
            String text = dateValue.toString().trim();
            if (text.length() >= 7) {
                try {
                    recordYm = YearMonth.parse(text.substring(0, 7));
                } catch (DateTimeParseException ignored) {
                    return false;
                }
            }
        }
        return target.equals(recordYm);
    }

    private String valueOrDash(Object value) {
        if (value == null) {
            return "-";
        }
        String text = value.toString().trim();
        return text.isEmpty() ? "-" : text;
    }

    private void loadLeaveLogs() {
        DefaultTableModel model = (DefaultTableModel) tblLeaveLogs.getModel();
        model.setRowCount(0);
        try {
            List<LeaveLog> list = gateLogDAO.getAllLeaveLogs();
            if (list == null) {
                return;
            }
            for (LeaveLog l : list) {
                model.addRow(new Object[]{
                    l.getLeaveId(),
                    l.getStudentId(),
                    l.getDestination(),
                    l.getDepartureTime(),
                    l.getExpectedReturn()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Failed to load leave logs: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadVisitorLogs() {
        DefaultTableModel model = (DefaultTableModel) tblVisitorLogs.getModel();
        model.setRowCount(0);
        try {
            List<VisitorLog> list = gateLogDAO.getAllVisitorLogs();
            if (list == null) {
                return;
            }
            for (VisitorLog v : list) {
                model.addRow(new Object[]{
                    v.getVisitorId(),
                    v.getStudentId(),
                    v.getVisitorName(),
                    v.getCheckIn(),
                    v.getCheckOut()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Failed to load visitor logs: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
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
        jLabel1 = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        JScrollPane = new javax.swing.JScrollPane();
        tblLeaveLogs = new javax.swing.JTable();
        btnRefreshLeave = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        JScrollPanel = new javax.swing.JScrollPane();
        tblVisitorLogs = new javax.swing.JTable();
        btnRefreshVisitor = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Gate Pass & Visitor Logs");
        setPreferredSize(new java.awt.Dimension(1050, 640));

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
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(JScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 828, Short.MAX_VALUE)))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(JScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 36, Short.MAX_VALUE)
                .addComponent(btnRefreshLeave)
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

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnRefreshVisitor)
                .addContainerGap(756, Short.MAX_VALUE))
            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel3Layout.createSequentialGroup()
                    .addComponent(JScrollPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 828, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(469, Short.MAX_VALUE)
                .addComponent(btnRefreshVisitor)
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
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshVisitorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshVisitorActionPerformed
        loadVisitorLogs();
    }//GEN-LAST:event_btnRefreshVisitorActionPerformed

    private void btnRefreshLeaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshLeaveActionPerformed
        loadLeaveLogs();
    }//GEN-LAST:event_btnRefreshLeaveActionPerformed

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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane JScrollPane;
    private javax.swing.JScrollPane JScrollPanel;
    private javax.swing.JButton btnRefreshLeave;
    private javax.swing.JButton btnRefreshVisitor;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable tblLeaveLogs;
    private javax.swing.JTable tblVisitorLogs;
    // End of variables declaration//GEN-END:variables
}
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
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        JScrollPane = new javax.swing.JScrollPane();
        tblLeaveLogs = new javax.swing.JTable();
        btnRefreshLeave = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        JScrollPanel = new javax.swing.JScrollPane();
        tblVisitorLogs = new javax.swing.JTable();
        btnRefreshVisitor = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Gate Pass & Visitor Logs");
        setPreferredSize(new java.awt.Dimension(1050, 640));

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
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(JScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 828, Short.MAX_VALUE)))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(JScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 36, Short.MAX_VALUE)
                .addComponent(btnRefreshLeave)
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

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnRefreshVisitor)
                .addContainerGap(756, Short.MAX_VALUE))
            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel3Layout.createSequentialGroup()
                    .addComponent(JScrollPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 828, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(469, Short.MAX_VALUE)
                .addComponent(btnRefreshVisitor)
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
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshVisitorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshVisitorActionPerformed
        loadVisitorLogs();
    }//GEN-LAST:event_btnRefreshVisitorActionPerformed

    private void btnRefreshLeaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshLeaveActionPerformed
        loadLeaveLogs();
    }//GEN-LAST:event_btnRefreshLeaveActionPerformed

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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane JScrollPane;
    private javax.swing.JScrollPane JScrollPanel;
    private javax.swing.JButton btnRefreshLeave;
    private javax.swing.JButton btnRefreshVisitor;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable tblLeaveLogs;
    private javax.swing.JTable tblVisitorLogs;
    // End of variables declaration//GEN-END:variables
}
