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

public class StaffMaintenanceFrame extends JFrame {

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

    public StaffMaintenanceFrame(String role) {
        this.role = (role != null && !role.trim().isEmpty()) ? role.trim() : "STAFF";

        // Window (JFrame) settings
        setTitle("UniServe - Maintenance & Repair Queue (" + this.role + ")");
        setSize(950, 560);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Closes only this window, not the whole app
        setLocationRelativeTo(null); // Centers window on screen

        // Main container panel with padding
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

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
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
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

        mainPanel.add(filterPanel, BorderLayout.NORTH);
        mainPanel.add(scroll, BorderLayout.CENTER);
        mainPanel.add(updatePanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
        refreshTable();
    }

    private void handleUpdate() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a ticket first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        Object ticketIdObj = tableModel.getValueAt(modelRow, 0);
        if (ticketIdObj == null) {
            JOptionPane.showMessageDialog(this, "Selected ticket has an invalid ID.",
                    "Invalid Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int ticketId;
        try {
            ticketId = Integer.parseInt(ticketIdObj.toString().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Could not read Ticket ID: " + ticketIdObj,
                    "Invalid Ticket ID", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String newStatus = (cmbUpdateStatus.getSelectedItem() != null)
                ? cmbUpdateStatus.getSelectedItem().toString()
                : "PENDING";
        String remarks = (txtRemarks.getText() != null) ? txtRemarks.getText().trim() : "";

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
            String status = (cmbFilterStatus.getSelectedItem() != null)
                    ? cmbFilterStatus.getSelectedItem().toString()
                    : "ALL";
            String block = (txtFilterBlock.getText() != null) ? txtFilterBlock.getText().trim() : "";
            List<MaintenanceTicket> tickets = service.getRepairQueue(status, block);

            tableModel.setRowCount(0);
            if (tickets != null) {
                for (MaintenanceTicket t : tickets) {
                    if (t == null) {
                        continue;
                    }
                    tableModel.addRow(new Object[]{
                        t.getTicketId(), t.getStudentId(), t.getBlockName(), t.getRoomNo(),
                        t.getPriority(), t.getStatus(), t.getDescription(), t.getRemarks()
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load tickets: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Allows you to run this JFrame directly in NetBeans (Shift + F6) to test it
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StaffMaintenanceFrame("STAFF").setVisible(true));
    }
}