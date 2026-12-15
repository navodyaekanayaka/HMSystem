package com.hostel.ui;

import com.hostel.dao.UserDAO;
import com.hostel.model.User;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;
import com.hostel.exception.DuplicateRecordException;
import com.hostel.exception.InvalidInputException;
import com.hostel.model.AdministrativeStaff;
import com.hostel.model.Student;
import com.hostel.model.Warden;
import com.hostel.util.ValidationUtil;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridLayout;

/**
 * Screen where the Warden manages user accounts (view, deactivate).
 */
public class UserManagementFrame extends JFrame {

    private final UserDAO userDAO = new UserDAO();

    private JTable tblUsers;
    private DefaultTableModel tableModel;
    private JButton btnAdd;
    private JButton btnEdit;
    private JButton btnDeactivate;
    private JButton btnRefresh;

    public UserManagementFrame() {
        setTitle("User Account Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(null); // open in the middle of the screen

        initComponents();
        loadUsers();
    }

    /** Builds the table and the buttons. */
    private void initComponents() {
        // Table model: column names, 0 rows at the start
        String[] columns = {"User ID", "Full Name", "Email", "Role", "Phone", "Active"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // the user cannot type inside the table cells
            }
        };
        tblUsers = new JTable(tableModel);

        // Buttons
        btnAdd = new JButton("Add User");
        btnEdit = new JButton("Edit User");
        btnDeactivate = new JButton("Deactivate");
        btnRefresh = new JButton("Refresh");

        // What happens when each button is clicked
         btnAdd.addActionListener(e -> showAddUserDialog());
        btnEdit.addActionListener(e -> JOptionPane.showMessageDialog(this, "Edit User: coming next."));
        btnDeactivate.addActionListener(e -> deactivateSelectedUser());
        btnRefresh.addActionListener(e -> loadUsers());

        // Put the buttons in a panel at the bottom
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDeactivate);
        buttonPanel.add(btnRefresh);
        // Table in the middle (inside a scroll pane), buttons at the bottom
        setLayout(new BorderLayout());
        add(new JScrollPane(tblUsers), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    /** Reads all users from the database and fills the table. */
    private void loadUsers() {
        tableModel.setRowCount(0); // clear old rows
        try {
            List<User> users = userDAO.getAllUsers();
            for (User u : users) {
                tableModel.addRow(new Object[]{
                    u.getUserId(),
                    u.getFullName(),
                    u.getEmail(),
                    u.getRole(),
                    u.getPhone(),
                    u.isActive() ? "Yes" : "No"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not load users: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Deactivates the user selected in the table (the record is not deleted). */
    private void deactivateSelectedUser() {
        int row = tblUsers.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user first.");
            return;
        }

        String userId = tableModel.getValueAt(row, 0).toString();
        int choice = JOptionPane.showConfirmDialog(this,
                "Deactivate user " + userId + "?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                userDAO.deactivateUser(userId);
                loadUsers(); // refresh the table
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Could not deactivate: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    /** Shows a form, validates the input and saves a new user. */
    private void showAddUserDialog() {
        JTextField txtId = new JTextField();
        JTextField txtName = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtPhone = new JTextField();
        JPasswordField txtPassword = new JPasswordField();
        JComboBox<String> cmbRole = new JComboBox<>(new String[]{"STUDENT", "WARDEN", "STAFF"});
        JTextField txtRegNo = new JTextField();      // students only
        JTextField txtFaculty = new JTextField();    // students only
        JTextField txtYear = new JTextField();       // students only

        // Two-column form: label on the left, input on the right
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("User ID:"));            panel.add(txtId);
        panel.add(new JLabel("Full Name:"));          panel.add(txtName);
        panel.add(new JLabel("Email:"));              panel.add(txtEmail);
        panel.add(new JLabel("Phone:"));              panel.add(txtPhone);
        panel.add(new JLabel("Password:"));           panel.add(txtPassword);
        panel.add(new JLabel("Role:"));               panel.add(cmbRole);
        panel.add(new JLabel("Reg No (students):"));  panel.add(txtRegNo);
        panel.add(new JLabel("Faculty (students):")); panel.add(txtFaculty);
        panel.add(new JLabel("Year (students):"));    panel.add(txtYear);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New User",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return; // the user pressed Cancel
        }

        try {
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String email = txtEmail.getText().trim();
            String phone = txtPhone.getText().trim();
            String password = new String(txtPassword.getPassword());
            String role = (String) cmbRole.getSelectedItem();

            // 1. Validate the input (custom exception is thrown if invalid)
            ValidationUtil.validateNotEmpty(id, "User ID");
            ValidationUtil.validateNotEmpty(name, "Full name");
            ValidationUtil.validateEmail(email);
            ValidationUtil.validatePhone(phone);
            ValidationUtil.validateNotEmpty(password, "Password");

            // 2. Create the correct kind of user (polymorphism)
            User user;
            if (role.equals("STUDENT")) {
                String regNo = txtRegNo.getText().trim();
                String faculty = txtFaculty.getText().trim();
                String year = txtYear.getText().trim();
                ValidationUtil.validateRegNo(regNo);
                ValidationUtil.validateNotEmpty(faculty, "Faculty");
                ValidationUtil.validateNotEmpty(year, "Year");
                user = new Student(id, name, email, phone, true, regNo, faculty, year);
            } else if (role.equals("WARDEN")) {
                user = new Warden(id, name, email, phone, true);
            } else {
                user = new AdministrativeStaff(id, name, email, phone, true);
            }

            // 3. Save to the database
            userDAO.addUser(user, password);
            loadUsers(); // refresh the table
            JOptionPane.showMessageDialog(this, "User added successfully.");

        } catch (InvalidInputException | DuplicateRecordException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            // thrown by the User model's own setters
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    // Temporary main method, only so we can test this screen on its own
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UserManagementFrame().setVisible(true));
    }
}