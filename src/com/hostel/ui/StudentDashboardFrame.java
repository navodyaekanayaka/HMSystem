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
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Student Dashboard UI showing personal room, payment, and complaint KPIs.
 */
public class StudentDashboardFrame extends JFrame {

    private final ReportService reportService = new ReportService();
    private final NavigationShell shell;
    private final String studentId;

    public StudentDashboardFrame(String studentId) {
        this.studentId = (studentId != null && !studentId.trim().isEmpty())
                ? studentId.trim()
                : "Unknown";

        setTitle("Hostel Management System - Student Dashboard");
        setSize(1050, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        shell = new NavigationShell("Student Dashboard", "Student (" + this.studentId + ")");

        shell.addNavButton("My Overview", e -> showOverview());
        shell.addNavButton("Warden View", e -> {
            new WardenDashboardFrame().setVisible(true);
            dispose();
        });
        shell.addNavButton("Admin View", e -> {
            new AdminDashboardFrame().setVisible(true);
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
            kpis = reportService.getStudentKPISummaries(studentId);
        } catch (Exception ex) {
            // Prevents startup crash if database/XAMPP is offline
        }

        int cols = (kpis != null && !kpis.isEmpty()) ? kpis.size() : 1;
        JPanel kpiGrid = new JPanel(new GridLayout(1, cols, 12, 12));
        kpiGrid.setOpaque(false);

        if (kpis != null && !kpis.isEmpty()) {
            for (Map.Entry<String, String> entry : kpis.entrySet()) {
                kpiGrid.add(createKpiCard(entry.getKey(), entry.getValue(), new Color(123, 31, 162)));
            }
        } else {
            kpiGrid.add(createKpiCard("Student Status", "No KPI data available (check database)", new Color(185, 45, 45)));
        }

        JTextArea notices = new JTextArea(
                "Hostel Notices:\n"
                + "• Quiet hours start at 10:30 PM.\n"
                + "• Next semester room renewal deadline: 2027-01-15.\n"
                + "• Submit maintenance complaints via the Student Portal."
        );
        notices.setEditable(false);
        notices.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        notices.setBackground(Color.WHITE);
        notices.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JScrollPane scrollPane = new JScrollPane(notices);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Announcements"));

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
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        valueLbl.setForeground(new Color(30, 40, 55));

        card.add(titleLbl);
        card.add(valueLbl);
        return card;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentDashboardFrame("STU-2026-001").setVisible(true));
    }
}