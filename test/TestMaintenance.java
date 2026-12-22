

import com.hostel.ui.StaffMaintenanceDashboardForm;
import com.hostel.ui.StudentMaintenancePanel;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

public class TestMaintenance {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Student View", new StudentMaintenancePanel("STU001"));
            tabs.addTab("Staff View", new StaffMaintenanceDashboardForm("STAFF"));

            JFrame f = new JFrame("Maintenance Module Test");
            f.setContentPane(tabs);
            f.setSize(950, 600);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}