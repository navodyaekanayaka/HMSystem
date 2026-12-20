package com.hostel.ui;

import com.hostel.exception.InvalidInputException;
import com.hostel.exception.UnauthorizedAccessException;
import com.hostel.model.MaintenanceTicket;
import com.hostel.service.MaintenanceService;
import java.awt.BorderLayout;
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
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class StudentMaintenancePanel extends JPanel {

    private final MaintenanceService service = new MaintenanceService();
    private final String studentId;

    private final JTextField txtBlock = new JTextField(8);
    private final JTextField txtRoom = new JTextField(8);
    private final JTextField txtDescription = new JTextField(25);
    private final JComboBox<String> cmbPriority =
            new JComboBox<>(new String[]{"LOW", "MEDIUM", "HIGH"});

    private final DefaultTableModel tableModel;

    public StudentMaintenancePanel(String studentId) {
        this.studentId = (studentId != null && !studentId.trim().isEmpty())
                ? studentId.trim()
                : "";

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top: submit form
        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Submit Maintenance Request"));
        form.add(new JLabel("Block:"));
        form.add(txtBlock);
        form.add(new JLabel("Room No:"));
        form.add(txtRoom);
        form.add(new JLabel("Priority:"));
        form.add(cmbPriority);
        form.add(new JLabel("Description:"));
        form.add(txtDescription);

        JButton btnSubmit = new JButton("Submit Request");
        btnSubmit.addActionListener(e -> handleSubmit());
        form.add(new JLabel(""));
        form.add(new JLabel(""));
        form.add(new JLabel(""));
        form.add(btnSubmit);

        // Center: this student's tickets (read-only)
        String[] columns = {"Ticket ID", "Block", "Room", "Priority", "Status", "Description", "Remarks"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("My Requests"));

        add(form, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        refreshTable();
    }

    private void handleSubmit() {
        if (studentId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Student ID is missing. Please log in again.",
                    "Invalid Session", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String block = (txtBlock.getText() != null) ? txtBlock.getText().trim() : "";
            String room = (txtRoom.getText() != null) ? txtRoom.getText().trim() : "";
            String priority = (cmbPriority.getSelectedItem() != null)
                    ? cmbPriority.getSelectedItem().toString()
                    : "LOW";
            String description = (txtDescription.getText() != null) ? txtDescription.getText().trim() : "";

            MaintenanceTicket ticket = new MaintenanceTicket();
            ticket.setStudentId(studentId);
            ticket.setBlockName(block);
            ticket.setRoomNo(room);
            ticket.setPriority(priority);
            ticket.setDescription(description);
            ticket.setRemarks("");

            service.submitTicket(ticket, studentId);

            txtDescription.setText("");
            refreshTable();
            JOptionPane.showMessageDialog(this, "Request submitted successfully.");
        } catch (InvalidInputException | IllegalArgumentException ex) {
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
        if (studentId.isEmpty()) {
            tableModel.setRowCount(0);
            return;
        }

        try {
            List<MaintenanceTicket> tickets = service.getStudentTickets(studentId);
            tableModel.setRowCount(0);
            if (tickets != null) {
                for (MaintenanceTicket t : tickets) {
                    if (t == null) {
                        continue;
                    }
                    tableModel.addRow(new Object[]{
                        t.getTicketId(), t.getBlockName(), t.getRoomNo(),
                        t.getPriority(), t.getStatus(), t.getDescription(), t.getRemarks()
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load tickets: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}