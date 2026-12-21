package com.hostel.util;

import com.hostel.model.LeaveLog;
import com.hostel.model.VisitorLog;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FileExportUtil {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static String exportMonthlyGateReport(int year, int month,
                                                 List<LeaveLog> leaveLogs,
                                                 List<VisitorLog> visitorLogs) throws IOException {
        // 1. Create "reports" folder if it doesn't exist
        File folder = new File("reports");
        if (!folder.exists()) {
            folder.mkdirs();
        }

        // 2. Build file name, e.g., reports/GateLog_Report_2026_12.txt
        String fileName = String.format("reports/GateLog_Report_%d_%02d.txt", year, month);

        // 3. Write report contents to the .txt file
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("============================================================");
            writer.println("         UNIVERSITY HOSTEL MANAGEMENT SYSTEM                ");
            writer.println("          MONTHLY GATE-LOG SUMMARY REPORT                   ");
            writer.println("============================================================");
            writer.printf("Report Month : %d-%02d%n", year, month);
            writer.println("Generated On : " + LocalDateTime.now().format(FORMATTER));
            writer.println("Total Leaves : " + leaveLogs.size());
            writer.println("Total Visits : " + visitorLogs.size());
            writer.println("------------------------------------------------------------");

            // Section 1: Weekend Leave Logs
            writer.println();
            writer.println("1. STUDENT WEEKEND LEAVE LOGS");
            writer.println("------------------------------------------------------------");
            if (leaveLogs.isEmpty()) {
                writer.println("No leave records found for this month.");
            } else {
                for (LeaveLog l : leaveLogs) {
                    writer.printf("ID: %d | Student: %s | To: %s | Depart: %s | Return: %s | Status: %s%n",
                            l.getLeaveId(),
                            l.getStudentId(),
                            l.getDestination(),
                            formatDate(l.getDepartureTime()),
                            formatDate(l.getExpectedReturn()),
                            l.getApprovalStatus());
                }
            }

            // Section 2: Visitor Logs
            writer.println();
            writer.println("2. VISITOR GATE LOGS");
            writer.println("------------------------------------------------------------");
            if (visitorLogs.isEmpty()) {
                writer.println("No visitor records found for this month.");
            } else {
                for (VisitorLog v : visitorLogs) {
                    String checkOutText = (v.getCheck_out()!= null)
                            ? formatDate(v.getCheck_out()) : "Still Inside";

                    writer.printf("Student: %s | Visitor: %s | NIC: %s | Purpose: %s | In: %s | Out: %s%n",
        v.getStudent_id(),
        v.getVisitor_name(),
        v.getNic_number(),
        v.getPurpose(),
        formatDate(v.getCheck_in()),
        checkOutText);
                }
            }

            writer.println();
            writer.println("============================================================");
            writer.println("                      END OF REPORT                         ");
            writer.println("============================================================");
        }

        return fileName;
    }

    private static String formatDate(LocalDateTime dateTime) {
        return (dateTime != null) ? dateTime.format(FORMATTER) : "-";
    }
    

}