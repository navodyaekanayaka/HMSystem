package com.hostel.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.YearMonth;
import java.util.List;
import javax.swing.JTable;
import javax.swing.table.TableModel;

public class FileExportUtil {

    /**
     * Backward-compatible export using the current year and month.
     */
    public static String exportMonthlyAudit(String prefix, List<String> rows) throws IOException {
        return exportMonthlyAudit(prefix, rows, YearMonth.now(), null);
    }

    /**
     * Export monthly audit text file for a user-selected year and month
     * into the application working directory.
     */
    public static String exportMonthlyAudit(String prefix, List<String> rows, YearMonth targetMonth) throws IOException {
        return exportMonthlyAudit(prefix, rows, targetMonth, null);
    }

    /**
     * Export monthly audit text file for a user-selected year and month
     * into an optional target directory.
     */
    public static String exportMonthlyAudit(
            String prefix,
            List<String> rows,
            YearMonth targetMonth,
            File outputDirectory
    ) throws IOException {
        YearMonth ym = (targetMonth != null) ? targetMonth : YearMonth.now();
        String safePrefix = (prefix == null || prefix.trim().isEmpty())
                ? "report"
                : prefix.trim();
        String fileName = String.format("%s_audit_%d_%02d.txt", safePrefix, ym.getYear(), ym.getMonthValue());

        File outputFile;
        if (outputDirectory != null) {
            if (!outputDirectory.exists()) {
                outputDirectory.mkdirs();
            }
            outputFile = new File(outputDirectory, fileName);
        } else {
            outputFile = new File(fileName);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== UNIVERSITY HOSTEL MANAGEMENT SYSTEM AUDIT ===\n");
        sb.append("Report Type: ").append(safePrefix.toUpperCase()).append("\n");
        sb.append("Billing/Log Month: ").append(ym).append("\n");
        sb.append("-------------------------------------------------\n");

        if (rows == null || rows.isEmpty()) {
            sb.append("No records found for this month.\n");
        } else {
            for (String row : rows) {
                sb.append(row).append("\n");
            }
        }

        try (BufferedWriter writer = Files.newBufferedWriter(outputFile.toPath(), StandardCharsets.UTF_8)) {
            writer.write(sb.toString());
        }

        return (outputDirectory != null) ? outputFile.getAbsolutePath() : fileName;
    }

    public static void exportTableToCSV(JTable table, File file) throws IOException {
        TableModel model = table.getModel();
        try (BufferedWriter bw = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            for (int col = 0; col < model.getColumnCount(); col++) {
                bw.write(model.getColumnName(col));
                if (col < model.getColumnCount() - 1) {
                    bw.write(",");
                }
            }
            bw.newLine();

            for (int row = 0; row < model.getRowCount(); row++) {
                for (int col = 0; col < model.getColumnCount(); col++) {
                    Object value = model.getValueAt(row, col);
                    String text = (value == null) ? "" : value.toString().replace(",", " ");
                    bw.write(text);
                    if (col < model.getColumnCount() - 1) {
                        bw.write(",");
                    }
                }
                bw.newLine();
            }
        }
    }
package com.hostel.util;

import java.time.YearMonth;
import java.util.List;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.JTable;
import javax.swing.table.TableModel;

public class FileExportUtil {

    public static String exportMonthlyAudit(String prefix, List<String> rows) throws IOException {
        YearMonth ym = YearMonth.now();
        String fileName = String.format("%s_audit_%d_%02d.txt", prefix, ym.getYear(), ym.getMonthValue());

        StringBuilder sb = new StringBuilder();
        sb.append("=== UNIVERSITY HOSTEL MANAGEMENT SYSTEM AUDIT ===\n");
        sb.append("Report Type: ").append(prefix.toUpperCase()).append("\n");
        sb.append("Billing/Log Month: ").append(ym).append("\n");
        sb.append("-------------------------------------------------\n");

        for (String row : rows) {
            sb.append(row).append("\n");
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write(sb.toString());
        }
        return fileName;
    }
    
    public static void exportTableToCSV(JTable table, File file) throws IOException {
        TableModel model = table.getModel();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (int col = 0; col < model.getColumnCount(); col++) {
                bw.write(model.getColumnName(col));
                if (col < model.getColumnCount() - 1) {
                    bw.write(",");
                }
            }
            bw.newLine();

            for (int row = 0; row < model.getRowCount(); row++) {
                for (int col = 0; col < model.getColumnCount(); col++) {
                    Object value = model.getValueAt(row, col);
                    String text = (value == null) ? "" : value.toString().replace(",", " ");
                    bw.write(text);
                    if (col < model.getColumnCount() - 1) {
                        bw.write(",");
                    }
                }
                bw.newLine();
            }
        }
    }
}