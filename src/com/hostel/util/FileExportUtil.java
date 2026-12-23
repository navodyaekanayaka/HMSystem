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