package com.hostel.ui;

import com.hostel.exception.InvalidInputException;
import com.hostel.exception.UnauthorizedAccessException;
import com.hostel.model.MaintenanceTicket;
import com.hostel.service.MaintenanceService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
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

public class StaffMaintenancePanel extends JPanel {

    private final MaintenanceService service = new MaintenanceService();
    private final String role;   // login එකෙන් එන role එක ("STAFF")

    private final JComboBox<String> cmbFilterStatus =
            new JComboBox<>(new String[]{"ALL", "PENDING", "IN_PROGRESS", "RESOLVED"});
    private final JTextField txtFilterBlock = new JTextField(8);

    private final JComboBox<String> cmbUpdateStatus =
            new JComboBox<>(new String[]{"PENDING", "IN_PROGRESS", "RESOLVED"});
    private final JTextField txtRemarks = new JTextField(20);

    private final DefaultTableModel tableModel;
    private final JTable table;

    public StaffMaintenancePanel(String role) {
        this.role = role;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top: filters
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filter Tickets"));
        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(cmbFilterStatus);
        filterPanel.add(new JLabel("Block:"));
        filterPanel.add(txtFilterBlock);

        JButton btnFilter = new JButton("Apply Filter");
        btnFilter.addActionListener(e -> refreshTable());
        JButton btnShowAll = new JButton("Show All");
        btnShowAll.addActionListener(e -> {
            cmbFilterStatus.setSelectedItem("ALL");
            txtFilterBlock.setText("");
            refreshTable();
        });
        filterPanel.add(btnFilter);
        filterPanel.add(btnShowAll);

        // Center: table (HIGH priority first)
        String[] columns = {"Ticket ID", "Student ID", "Block", "Room", "Priority", "Status", "Description", "Remarks"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Repair Queue"));

        // Bottom: update
        JPanel updatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        updatePanel.setBorder(BorderFactory.createTitledBorder("Update Selected Ticket"));
        updatePanel.add(new JLabel("New Status:"));
        updatePanel.add(cmbUpdateStatus);
        updatePanel.add(new JLabel("Remarks:"));
        updatePanel.add(txtRemarks);
        JButton btnUpdate = new JButton("Update Ticket");
        btnUpdate.addActionListener(e -> handleUpdate());
        updatePanel.add(btnUpdate);

        add(filterPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(updatePanel, BorderLayout.SOUTH);

        refreshTable();
    }

    private void handleUpdate() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a ticket first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int ticketId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        String newStatus = (String) cmbUpdateStatus.getSelectedItem();
        String remarks = txtRemarks.getText().trim();

        try {
            service.updateTicket(ticketId, newStatus, remarks, role);
            txtRemarks.setText("");
            refreshTable();
            JOptionPane.showMessageDialog(this, "Ticket updated successfully.");
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (UnauthorizedAccessException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Access Denied", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable() {
        try {
            String status = (String) cmbFilterStatus.getSelectedItem();
            String block = txtFilterBlock.getText().trim();
            List<MaintenanceTicket> tickets = service.getRepairQueue(status, block);

            tableModel.setRowCount(0);
            for (MaintenanceTicket t : tickets) {
                tableModel.addRow(new Object[]{
                    t.getTicketId(), t.getStudentId(), t.getBlockName(), t.getRoomNo(),
                    t.getPriority(), t.getStatus(), t.getDescription(), t.getRemarks()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load tickets: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}