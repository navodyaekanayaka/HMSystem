/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.hostel.ui;

import com.hostel.model.MaintenanceTicket;
import com.hostel.service.MaintenanceService;
import java.util.List;


/**
 *
 * @author KTP
 */
public class MaintenanceFrame extends javax.swing.JFrame {
    
    private final MaintenanceService maintenanceService = new MaintenanceService();
    private String currentUserId = "STU001";
    private String currentRole = "STUDENT";
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MaintenanceFrame.class.getName());

    /**
     * Creates new form MaintenanceFrame
     */
     public MaintenanceFrame() {
        initComponents();
        setupTableSelectionListeners();
        bindActions();
         txtStudentId.setEnabled(true);
         txtStudentId.setEditable(true);
    }

    public MaintenanceFrame(String currentUserId, String currentRole) {
        this();
        this.currentUserId = currentUserId;
        this.currentRole = currentRole;

        if (currentUserId != null) {
            txtStudentId.setText(currentUserId);
        }

        applyRoleAccess();
        refreshTables();
    }

    private void applyRoleAccess() {
        boolean isStaff = "STAFF".equalsIgnoreCase(currentRole);
        boolean isStudent = "STUDENT".equalsIgnoreCase(currentRole);

        if (isStudent) {
            jTabbedPane1.setEnabledAt(1, true);
            jTabbedPane1.setSelectedIndex(0);
        } else if (isStaff) {
            jTabbedPane1.setEnabledAt(0, true);
            jTabbedPane1.setSelectedIndex(1);
        }
    }

    private void bindActions() {
        btnSubmit.addActionListener(e -> handleSubmitTicket());
        btnFilter.addActionListener(e -> loadAllTickets());
        btnUpdate.addActionListener(e -> handleUpdateTicket());
        btnDeactivate.addActionListener(e -> handleDeactivateTicket());
    }

    private void setupTableSelectionListeners() {
        tblAllTickets.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = tblAllTickets.getSelectedRow();
            if (row >= 0) {
                Object ticketId = tblAllTickets.getValueAt(row, 0);
                Object status = tblAllTickets.getValueAt(row, 6);
                Object remarks = tblAllTickets.getValueAt(row, 7);

                lblSelectedTicketId.setText(ticketId != null ? ticketId.toString() : "None");
                if (status != null) {
                    cmbUpdateStatus.setSelectedItem(status.toString());
                }
                txtRemarks.setText(remarks != null ? remarks.toString() : "");
            } else {
                lblSelectedTicketId.setText("None");
            }
        });
    }

    private void refreshTables() {
        loadStudentTickets();
        loadAllTickets();
    }

private void handleSubmitTicket() {
  
    String studentId = txtStudentId.getText().trim();
    String roomNo = txtRoomNo.getText().trim();
    String blockName = txtBlockName.getText().trim();
    String priority = String.valueOf(cmbPriority.getSelectedItem()).trim().toUpperCase();
    String description = txtDescription.getText().trim();

   if (studentId.isEmpty() || roomNo.isEmpty() || blockName.isEmpty() || description.isEmpty()) {
    javax.swing.JOptionPane.showMessageDialog(
            this,
            "Please fill Student ID, Room No, Block Name, and Issue Description."
    );
    return;
}


    MaintenanceTicket ticket = new MaintenanceTicket();
    ticket.setStudentId(studentId);
    ticket.setRoomNo(roomNo);
    ticket.setBlockName(blockName);
    ticket.setPriority(priority);
    ticket.setDescription(description);

    try {
        maintenanceService.submitTicket(ticket, currentUserId);
        javax.swing.JOptionPane.showMessageDialog(this, "Ticket submitted successfully!");
    } catch (Exception ex) {
        ex.printStackTrace();
        javax.swing.JOptionPane.showMessageDialog(this, "Error submitting ticket: " + ex.getMessage());
        return;
    }

    txtRoomNo.setText("");
    txtBlockName.setText("");
    txtDescription.setText("");
    cmbPriority.setSelectedIndex(0);
    refreshTables();
}

private void loadStudentTickets() {
    javax.swing.table.DefaultTableModel model =
            (javax.swing.table.DefaultTableModel) tblMyTickets.getModel();
    model.setRowCount(0);

    String studentId = txtStudentId.getText().trim();
    if (studentId.isBlank()) {
        return;
    }

    try {
        List<MaintenanceTicket> tickets = maintenanceService.getStudentTickets(studentId);
        for (MaintenanceTicket t : tickets) {
            model.addRow(new Object[]{
                t.getTicketId(),
                t.getRoomNo(),
                t.getBlockName(),
                t.getDescription(),
                t.getPriority(),
                t.getStatus(),
                t.getRemarks()
            });
        }
    } catch (Exception ex) {
        ex.printStackTrace();
    }
}
    private void loadAllTickets() {
        String blockFilter = txtSearch.getText().trim();
        String rawStatus = String.valueOf(cmbFilterStatus.getSelectedItem());
        String statusFilter = "All".equalsIgnoreCase(rawStatus)
                ? "ALL"
                : rawStatus.trim().toUpperCase().replace(" ", "_");

        javax.swing.table.DefaultTableModel model =
                (javax.swing.table.DefaultTableModel) tblAllTickets.getModel();
        model.setRowCount(0);

        try {
            List<MaintenanceTicket> tickets = maintenanceService.getRepairQueue(statusFilter, blockFilter);
            for (MaintenanceTicket t : tickets) {
                model.addRow(new Object[]{
                    t.getTicketId(),
                    t.getStudentId(),
                    t.getRoomNo(),
                    t.getBlockName(),
                    t.getDescription(),
                    t.getPriority(),
                    t.getStatus(),
                    t.getRemarks()
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Failed to load repair queue: " + ex.getMessage());
        }
    }



private void handleUpdateTicket() {
    String ticketIdText = lblSelectedTicketId.getText();
    if ("None".equals(ticketIdText) || ticketIdText.isBlank()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Select a ticket from the queue first.");
        return;
    }

    String rawStatus = String.valueOf(cmbUpdateStatus.getSelectedItem());
    String newStatus = rawStatus.trim().toUpperCase().replace(" ", "_");
    String remarks = txtRemarks.getText().trim();

    try {
        int ticketId = Integer.parseInt(ticketIdText.trim());
        maintenanceService.updateTicket(ticketId, newStatus, remarks, "STAFF");
        javax.swing.JOptionPane.showMessageDialog(this, "Ticket updated successfully!");
        refreshTables();
    } catch (Exception ex) {
        ex.printStackTrace();
        javax.swing.JOptionPane.showMessageDialog(this, "Error updating ticket: " + ex.getMessage());
    }
}


private void handleDeactivateTicket() {
    String ticketIdText = lblSelectedTicketId.getText();
    if ("None".equals(ticketIdText) || ticketIdText.isBlank()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Select a ticket from the queue first.");
        return;
    }

    int confirm = javax.swing.JOptionPane.showConfirmDialog(
            this,
            "Deactivate ticket " + ticketIdText + "?",
            "Confirm Deactivation",
            javax.swing.JOptionPane.YES_NO_OPTION
    );

    if (confirm == javax.swing.JOptionPane.YES_OPTION) {
        try {
            int ticketId = Integer.parseInt(ticketIdText.trim());
            maintenanceService.deactivateTicket(ticketId, currentRole);
            javax.swing.JOptionPane.showMessageDialog(this, "Ticket deactivated successfully!");
            lblSelectedTicketId.setText("None");
            txtRemarks.setText("");
            refreshTables();
        } catch (Exception ex) {
            ex.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Error deactivating ticket: " + ex.getMessage());
        }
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

        jPanel3 = new javax.swing.JPanel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        pnlStudentTab = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtStudentId = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtRoomNo = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtBlockName = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        cmbPriority = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtDescription = new javax.swing.JTextArea();
        btnSubmit = new javax.swing.JButton();
        pnlMyTickets = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblMyTickets = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        pnlFilterTickets = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        cmbFilterPriority = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        cmbFilterStatus = new javax.swing.JComboBox<>();
        btnFilter = new javax.swing.JButton();
        pnlTicketQueue = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblAllTickets = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        pnlUpdateTicket = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        lblSelectedTicketId = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        cmbUpdateStatus = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        txtRemarks = new javax.swing.JTextField();
        btnUpdate = new javax.swing.JButton();
        btnDeactivate = new javax.swing.JButton();

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("University Hostel & Accommodation Management System - Maintenance & Repair Ticketing [Student 4 Module]");

        pnlStudentTab.setBorder(javax.swing.BorderFactory.createTitledBorder("Submit New Repair Request"));

        jLabel1.setText("Student ID:");

        txtStudentId.setEditable(false);

        jLabel2.setText("Room No:");

        jLabel3.setText("Block Name:");

        jLabel4.setText("Priority:");

        cmbPriority.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Low", "Medium", "High", " " }));
        cmbPriority.addActionListener(this::cmbPriorityActionPerformed);

        jLabel5.setText("Issue Description:");

        txtDescription.setColumns(20);
        txtDescription.setRows(5);
        jScrollPane1.setViewportView(txtDescription);

        btnSubmit.setText("Submit Ticket");

        pnlMyTickets.setBorder(javax.swing.BorderFactory.createTitledBorder("My Submitted Tickets"));

        tblMyTickets.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Ticket ID", "Room", "Block", "Description", "Priority", "Status", "Remarks "
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblMyTickets);

        javax.swing.GroupLayout pnlMyTicketsLayout = new javax.swing.GroupLayout(pnlMyTickets);
        pnlMyTickets.setLayout(pnlMyTicketsLayout);
        pnlMyTicketsLayout.setHorizontalGroup(
            pnlMyTicketsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMyTicketsLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2)
                .addContainerGap())
        );
        pnlMyTicketsLayout.setVerticalGroup(
            pnlMyTicketsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMyTicketsLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 502, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlStudentTabLayout = new javax.swing.GroupLayout(pnlStudentTab);
        pnlStudentTab.setLayout(pnlStudentTabLayout);
        pnlStudentTabLayout.setHorizontalGroup(
            pnlStudentTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStudentTabLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlStudentTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlStudentTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(pnlStudentTabLayout.createSequentialGroup()
                            .addGroup(pnlStudentTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel3))
                            .addGap(39, 39, 39)
                            .addGroup(pnlStudentTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(txtStudentId, javax.swing.GroupLayout.DEFAULT_SIZE, 1332, Short.MAX_VALUE)
                                .addComponent(txtRoomNo, javax.swing.GroupLayout.DEFAULT_SIZE, 1332, Short.MAX_VALUE)
                                .addComponent(txtBlockName)))
                        .addGroup(pnlStudentTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbPriority, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1338, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnSubmit))))
                .addContainerGap(30, Short.MAX_VALUE))
            .addComponent(pnlMyTickets, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlStudentTabLayout.setVerticalGroup(
            pnlStudentTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlStudentTabLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlStudentTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtStudentId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlStudentTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtRoomNo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlStudentTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtBlockName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlStudentTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlStudentTabLayout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(18, 18, 18))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlStudentTabLayout.createSequentialGroup()
                        .addComponent(cmbPriority, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                .addGroup(pnlStudentTabLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnSubmit)
                .addGap(12, 12, 12)
                .addComponent(pnlMyTickets, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlStudentTab, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(15, Short.MAX_VALUE)
                .addComponent(pnlStudentTab, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Student: Submit & Track", jPanel1);

        pnlFilterTickets.setBorder(javax.swing.BorderFactory.createTitledBorder("Filter & Search Tickets"));

        jLabel6.setText("Search:");

        jLabel7.setText("Priority:");

        cmbFilterPriority.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Low", "Medium", "High" }));

        jLabel8.setText("Status:");

        cmbFilterStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Pending", "In Progress", "Resolved" }));

        btnFilter.setText("Apply Filter");

        pnlTicketQueue.setBorder(javax.swing.BorderFactory.createTitledBorder("Maintenance Repair Queue (All Active Tickets)"));

        tblAllTickets.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Ticket ID", "Student ID", "Room", "Block", "Description/Issue", "Priority", "Status", "Remarks"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(tblAllTickets);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 795, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 299, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout pnlTicketQueueLayout = new javax.swing.GroupLayout(pnlTicketQueue);
        pnlTicketQueue.setLayout(pnlTicketQueueLayout);
        pnlTicketQueueLayout.setHorizontalGroup(
            pnlTicketQueueLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTicketQueueLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlTicketQueueLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 1388, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(36, Short.MAX_VALUE))
        );
        pnlTicketQueueLayout.setVerticalGroup(
            pnlTicketQueueLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTicketQueueLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 261, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(19, 19, 19))
        );

        pnlUpdateTicket.setBorder(javax.swing.BorderFactory.createTitledBorder("Update Selected Ticket Status"));
        pnlUpdateTicket.setToolTipText("");

        jLabel9.setText("Selected Ticket ID:");

        lblSelectedTicketId.setText("None");

        jLabel10.setText("New Status:");

        cmbUpdateStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pending", "In Progress", "Resolved" }));

        jLabel11.setText("Remarks:");

        btnUpdate.setText("Update Ticket");

        btnDeactivate.setForeground(new java.awt.Color(255, 0, 0));
        btnDeactivate.setText("Deactivate Ticket");

        javax.swing.GroupLayout pnlUpdateTicketLayout = new javax.swing.GroupLayout(pnlUpdateTicket);
        pnlUpdateTicket.setLayout(pnlUpdateTicketLayout);
        pnlUpdateTicketLayout.setHorizontalGroup(
            pnlUpdateTicketLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlUpdateTicketLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlUpdateTicketLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10)
                    .addComponent(jLabel11))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlUpdateTicketLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtRemarks)
                    .addGroup(pnlUpdateTicketLayout.createSequentialGroup()
                        .addGroup(pnlUpdateTicketLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlUpdateTicketLayout.createSequentialGroup()
                                .addComponent(btnUpdate)
                                .addGap(18, 18, 18)
                                .addComponent(btnDeactivate))
                            .addComponent(cmbUpdateStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblSelectedTicketId))
                        .addGap(0, 1011, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlUpdateTicketLayout.setVerticalGroup(
            pnlUpdateTicketLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlUpdateTicketLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlUpdateTicketLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(lblSelectedTicketId))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlUpdateTicketLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(cmbUpdateStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlUpdateTicketLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(txtRemarks, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlUpdateTicketLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnDeactivate)
                    .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(209, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlFilterTicketsLayout = new javax.swing.GroupLayout(pnlFilterTickets);
        pnlFilterTickets.setLayout(pnlFilterTicketsLayout);
        pnlFilterTicketsLayout.setHorizontalGroup(
            pnlFilterTicketsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFilterTicketsLayout.createSequentialGroup()
                .addComponent(pnlTicketQueue, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(pnlFilterTicketsLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFilterTicketsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlUpdateTicket, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlFilterTicketsLayout.createSequentialGroup()
                        .addGroup(pnlFilterTicketsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlFilterTicketsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnFilter)
                            .addGroup(pnlFilterTicketsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(cmbFilterStatus, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(cmbFilterPriority, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 1271, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlFilterTicketsLayout.setVerticalGroup(
            pnlFilterTicketsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFilterTicketsLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlFilterTicketsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFilterTicketsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addComponent(cmbFilterPriority, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFilterTicketsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnFilter)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 31, Short.MAX_VALUE)
                .addComponent(pnlTicketQueue, javax.swing.GroupLayout.PREFERRED_SIZE, 308, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlUpdateTicket, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlFilterTickets, javax.swing.GroupLayout.PREFERRED_SIZE, 1419, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(60, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlFilterTickets, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Staff: Manage Tickets", jPanel2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1, javax.swing.GroupLayout.Alignment.TRAILING)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbPriorityActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbPriorityActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbPriorityActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new MaintenanceFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDeactivate;
    private javax.swing.JButton btnFilter;
    private javax.swing.JButton btnSubmit;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<String> cmbFilterPriority;
    private javax.swing.JComboBox<String> cmbFilterStatus;
    private javax.swing.JComboBox<String> cmbPriority;
    private javax.swing.JComboBox<String> cmbUpdateStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblSelectedTicketId;
    private javax.swing.JPanel pnlFilterTickets;
    private javax.swing.JPanel pnlMyTickets;
    private javax.swing.JPanel pnlStudentTab;
    private javax.swing.JPanel pnlTicketQueue;
    private javax.swing.JPanel pnlUpdateTicket;
    private javax.swing.JTable tblAllTickets;
    private javax.swing.JTable tblMyTickets;
    private javax.swing.JTextField txtBlockName;
    private javax.swing.JTextArea txtDescription;
    private javax.swing.JTextField txtRemarks;
    private javax.swing.JTextField txtRoomNo;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtStudentId;
    // End of variables declaration//GEN-END:variables
}
