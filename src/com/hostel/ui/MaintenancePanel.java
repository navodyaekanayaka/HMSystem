package com.hostel.ui;

import com.hostel.dao.MaintenanceDAO;
import com.hostel.model.MaintenanceTicket;
import com.hostel.service.MaintenanceService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class MaintenancePanel extends JPanel {

    private final MaintenanceService service = new MaintenanceService();
    private final MaintenanceDAO dao = new MaintenanceDAO();

    private final JTextField txtStudentId = new JTextField(10);
    private final JTextField txtBlock = new JTextField(10);
    private final JTextField txtRoom = new JTextField(8);
    private final JTextField txtDescription = new JTextField(22);
    private final JComboBox<String> cmbPriority = new JComboBox<>(new String[]{"LOW", "MEDIUM", "HIGH"});

    private final JComboBox<String> cmbFilterStatus = new JComboBox<>(new String[]{"ALL", "PENDING", "IN_PROGRESS", "RESOLVED"});
    private final JTextField txtFilterBlock = new JTextField(10);

    private final JComboBox<String> cmbUpdateStatus = new JComboBox<>(new String[]{"PENDING", "IN_PROGRESS", "RESOLVED"});
    private final JTextField txtRemarks = new JTextField(18);

    private final DefaultTableModel tableModel;
    private final JTable ticketTable;
    private int nextLocalTicketId = 1;

    public MaintenancePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top: Create Ticket Form
        JPanel formPanel = new JPanel(new GridLayout(2, 6, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Submit Maintenance Ticket"));

        formPanel.add(new JLabel("Student ID:"));
        formPanel.add(txtStudentId);
        formPanel.add(new JLabel("Block:"));
        formPanel.add(txtBlock);
        formPanel.add(new JLabel("Room No:"));
        formPanel.add(txtRoom);

        formPanel.add(new JLabel("Priority:"));
        formPanel.add(cmbPriority);
        formPanel.add(new JLabel("Description:"));
        formPanel.add(txtDescription);

        JButton btnSubmit = new JButton("Submit Ticket");
        btnSubmit.addActionListener(e -> handleSubmitTicket());
        formPanel.add(new JLabel(""));
        formPanel.add(btnSubmit);

        // Center: Filter + Table
        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filter Tickets"));
        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(cmbFilterStatus);
        filterPanel.add(new JLabel("Block:"));
        filterPanel.add(txtFilterBlock);

        JButton btnFilter = new JButton("Apply Filter");
        btnFilter.addActionListener(e -> refreshTable());
        JButton btnRefresh = new JButton("Show All");
        btnRefresh.addActionListener(e -> {
            cmbFilterStatus.setSelectedItem("ALL");
            txtFilterBlock.setText("");
            refreshTable();
        });

        filterPanel.add(btnFilter);
        filterPanel.add(btnRefresh);

        String[] columns = {"Ticket ID", "Student ID", "Block", "Room", "Priority", "Status", "Description", "Remarks"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ticketTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(ticketTable);

        centerPanel.add(filterPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom: Update Status & Remarks
        JPanel updatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        updatePanel.setBorder(BorderFactory.createTitledBorder("Update Selected Ticket"));
        updatePanel.add(new JLabel("New Status:"));
        updatePanel.add(cmbUpdateStatus);
        updatePanel.add(new JLabel("Remarks:"));
        updatePanel.add(txtRemarks);

        JButton btnUpdate = new JButton("Update Ticket");
        btnUpdate.addActionListener(e -> handleUpdateTicket());
        updatePanel.add(btnUpdate);

        add(formPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(updatePanel, BorderLayout.SOUTH);

        refreshTable();
    }

    private void handleSubmitTicket() {
        String studentId = txtStudentId.getText().trim();
        String block = txtBlock.getText().trim();
        String room = txtRoom.getText().trim();
        String description = txtDescription.getText().trim();
        String priority = (String) cmbPriority.getSelectedItem();

        if (studentId.isEmpty() || block.isEmpty() || room.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in Student ID, Block, Room No, and Description.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            MaintenanceTicket ticket = new MaintenanceTicket(
                    nextLocalTicketId++,
                    studentId,
                    block,
                    room,
                    description,
                    priority,
                    "PENDING",
                    ""
            );

            boolean savedToDb = false;
            try {
                savedToDb = dao.createTicket(ticket);
            } catch (SQLException ex) {
                // Fallback to in-memory service if DB is not connected yet
                service.addTicket(ticket);
            }

            if (savedToDb) {
                service.addTicket(ticket);
            }

            txtDescription.setText("");
            refreshTable();
            JOptionPane.showMessageDialog(this, "Maintenance ticket submitted successfully.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdateTicket() {
        int selectedRow = ticketTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a ticket from the table first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int ticketId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
        String newStatus = (String) cmbUpdateStatus.getSelectedItem();
        String remarks = txtRemarks.getText().trim();

        try {
            try {
                dao.updateTicketStatusAndRemarks(ticketId, newStatus, remarks);
            } catch (SQLException ex) {
                // Fallback if DB is not connected yet
            }
            service.updateTicketStatusAndRemarks(ticketId, newStatus, remarks);
            txtRemarks.setText("");
            refreshTable();
            JOptionPane.showMessageDialog(this, "Ticket updated successfully.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Status", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable() {
        List<MaintenanceTicket> tickets;
        try {
            tickets = dao.getAllTickets();
            serviceSync(tickets);
        } catch (SQLException ex) {
            tickets = service.getAllTickets();
        }

        String selectedStatus = (String) cmbFilterStatus.getSelectedItem();
        String blockFilter = txtFilterBlock.getText().trim().toUpperCase();

        tableModel.setRowCount(0);
        for (MaintenanceTicket t : tickets) {
            boolean statusMatch = selectedStatus == null
                    || "ALL".equalsIgnoreCase(selectedStatus)
                    || (t.getStatus() != null && t.getStatus().equalsIgnoreCase(selectedStatus));

            boolean blockMatch = blockFilter.isEmpty()
                    || (t.getBlockName() != null && t.getBlockName().toUpperCase().contains(blockFilter));

            if (statusMatch && blockMatch) {
                tableModel.addRow(new Object[]{
                    t.getTicketId(),
                    t.getStudentId(),
                    t.getBlockName(),
                    t.getRoomNo(),
                    t.getPriority(),
                    t.getStatus(),
                    t.getDescription(),
                    t.getRemarks()
                });
            }
        }
    }

    private void serviceSync(List<MaintenanceTicket> dbTickets) {
        // Keep local list aligned when DB succeeds
        service.getAllTickets().clear();
        for (MaintenanceTicket t : dbTickets) {
            service.addTicket(t);
        }
    }
}
