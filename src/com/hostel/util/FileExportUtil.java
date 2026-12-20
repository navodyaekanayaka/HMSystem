package com.hostel.util;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.YearMonth;
import java.util.List;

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
}