package com.hostel.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Shared navigation shell (top header + left sidebar + content area)
 * used across Warden, Admin, and Student dashboard frames.
 */
public class NavigationShell extends JPanel {

    private final JPanel sidebarPanel;
    private final JPanel contentPanel;
    private final JLabel titleLabel;
    private final JLabel userRoleLabel;

    public NavigationShell(String appTitle, String roleName) {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        String safeTitle = (appTitle != null) ? appTitle : "Hostel Management System";
        String safeRole = (roleName != null) ? roleName : "User";

        // Top Header Bar
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(28, 45, 74));
        headerPanel.setPreferredSize(new Dimension(0, 56));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        titleLabel = new JLabel(safeTitle);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));

        userRoleLabel = new JLabel("Role: " + safeRole + "  ", SwingConstants.RIGHT);
        userRoleLabel.setForeground(new Color(210, 220, 235));
        userRoleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        rightHeader.setOpaque(false);
        rightHeader.add(userRoleLabel);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(rightHeader, BorderLayout.EAST);

        // Left Sidebar
        sidebarPanel = new JPanel();
        sidebarPanel.setBackground(new Color(38, 56, 89));
        sidebarPanel.setPreferredSize(new Dimension(210, 0));
        sidebarPanel.setLayout(new GridLayout(0, 1, 0, 6));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

        // Main Content Container
        contentPanel = new JPanel(new BorderLayout(16, 16));
        contentPanel.setBackground(new Color(245, 247, 250));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(headerPanel, BorderLayout.NORTH);
        add(sidebarPanel, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    public void addNavButton(String label, ActionListener listener) {
        JButton btn = new JButton((label != null) ? label : "");
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(52, 74, 112));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        if (listener != null) {
            btn.addActionListener(listener);
        }
        sidebarPanel.add(btn);
        sidebarPanel.revalidate();
        sidebarPanel.repaint();
    }

    public void setContent(JPanel panel) {
        contentPanel.removeAll();
        if (panel != null) {
            contentPanel.add(panel, BorderLayout.CENTER);
        }
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void setPageTitle(String title) {
        titleLabel.setText((title != null) ? title : "");
    }
}