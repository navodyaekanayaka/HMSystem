package com.hostel.ui;

import com.hostel.service.ReportService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Warden Dashboard UI displaying KPI summary cards and pending approvals.
 */
public class WardenDashboardFrame extends JFrame {

    private final ReportService reportService = new ReportService();
    private final NavigationShell shell;

    public WardenDashboardFrame() {
        setTitle("Hostel Management System - Warden Dashboard");
        setSize(1050, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        shell = new NavigationShell("Warden Dashboard", "Warden");

        shell.addNavButton("Overview", e -> showOverview());
        shell.addNavButton("Admin View", e -> {
            new AdminDashboardFrame().setVisible(true);
            dispose();
        });
        shell.addNavButton("Student View", e -> {
            new StudentDashboardFrame("STU-2026-001").setVisible(true);
            dispose();
        });
        shell.addNavButton("Generate Report", e ->
                JOptionPane.showMessageDialog(this, "Warden KPI summary exported to console/report log.")
        );

        add(shell);
        showOverview();
    }

    private void showOverview() {
        JPanel main = new JPanel(new BorderLayout(16, 16));
        main.setOpaque(false);

        Map<String, String> kpis = null;
        try {
            kpis = reportService.getWardenKPISummaries();
        } catch (Exception ex) {
            // Prevents startup crash if database/XAMPP is offline
        }

        int cols = (kpis != null && !kpis.isEmpty()) ? kpis.size() : 1;
        JPanel kpiGrid = new JPanel(new GridLayout(1, cols, 12, 12));
        kpiGrid.setOpaque(false);

        if (kpis != null && !kpis.isEmpty()) {
            for (Map.Entry<String, String> entry : kpis.entrySet()) {
                kpiGrid.add(createKpiCard(entry.getKey(), entry.getValue(), new Color(46, 125, 50)));
            }
        } else {
            kpiGrid.add(createKpiCard("Warden Status", "No KPI data available (check database)", new Color(185, 45, 45)));
        }

        String[] columns = {"Request ID", "Student Name", "Room", "Type", "Status"};
        Object[][] data = {
            {"REQ-101", "Nethmi Perera", "A-102", "Room Change", "Pending"},
            {"REQ-102", "Heshan Silva", "B-205", "Maintenance", "Pending"},
            {"REQ-103", "Isuri Fernando", "C-301", "Late Entry", "Approved"}
        };
        DefaultTableModel model = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Recent Warden Tasks"));

        main.add(kpiGrid, BorderLayout.NORTH);
        main.add(scrollPane, BorderLayout.CENTER);
        shell.setContent(main);
    }

    private JPanel createKpiCard(String title, String value, Color accent) {
        JPanel card = new JPanel(new GridLayout(2, 1, 4, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accent),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel titleLbl = new JLabel(title != null ? title : "");
        titleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLbl.setForeground(new Color(90, 98, 110));

        JLabel valueLbl = new JLabel(value != null ? value : "-");
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLbl.setForeground(new Color(30, 40, 55));

        card.add(titleLbl);
        card.add(valueLbl);
        return card;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WardenDashboardFrame().setVisible(true));
    }
}