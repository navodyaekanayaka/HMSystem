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
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Admin Dashboard UI displaying system-wide KPI summaries and hostel stats.
 */
public class AdminDashboardFrame extends JFrame {

    private final ReportService reportService = new ReportService();
    private final NavigationShell shell;

    public AdminDashboardFrame() {
        setTitle("Hostel Management System - Admin Dashboard");
        setSize(1050, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        shell = new NavigationShell("Admin Dashboard", "Administrator");

        shell.addNavButton("System Overview", e -> showOverview());
        shell.addNavButton("Warden View", e -> {
            new WardenDashboardFrame().setVisible(true);
            dispose();
        });
        shell.addNavButton("Student View", e -> {
            new StudentDashboardFrame("STU-2026-001").setVisible(true);
            dispose();
        });

        add(shell);
        showOverview();
    }

    private void showOverview() {
        JPanel main = new JPanel(new BorderLayout(16, 16));
        main.setOpaque(false);

        Map<String, String> kpis = null;
        try {
            kpis = reportService.getAdminKPISummaries();
        } catch (Exception ex) {
            // Prevents startup crash if database/XAMPP is offline
        }

        int cols = (kpis != null && !kpis.isEmpty()) ? kpis.size() : 1;
        JPanel kpiGrid = new JPanel(new GridLayout(1, cols, 12, 12));
        kpiGrid.setOpaque(false);

        if (kpis != null && !kpis.isEmpty()) {
            for (Map.Entry<String, String> entry : kpis.entrySet()) {
                kpiGrid.add(createKpiCard(entry.getKey(), entry.getValue(), new Color(25, 118, 210)));
            }
        } else {
            kpiGrid.add(createKpiCard("System Status", "No KPI data available (check database)", new Color(185, 45, 45)));
        }

        String[] columns = {"Hostel Block", "Capacity", "Occupied", "Occupancy %"};
        Object[][] data = {
            {"Block A", 40, 38, "95.0%"},
            {"Block B", 40, 34, "85.0%"},
            {"Block C", 40, 32, "80.0%"}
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
        scrollPane.setBorder(BorderFactory.createTitledBorder("Block Occupancy Summary"));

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
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLbl.setForeground(new Color(30, 40, 55));

        card.add(titleLbl);
        card.add(valueLbl);
        return card;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboardFrame().setVisible(true));
    }
}