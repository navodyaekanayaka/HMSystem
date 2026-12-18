package com.hostel.service;

import java.util.HashMap;
import java.util.Map;

/**
 * Generates KPI summaries using HashMap for fast key-value lookup
 * across Warden, Admin, and Student dashboards.
 */
public class ReportService {

    /**
     * Returns KPI metrics for the Warden dashboard.
     */
    public Map<String, String> getWardenKPISummaries() {
        Map<String, String> kpis = new HashMap<>();
        kpis.put("Total Rooms", "120");
        kpis.put("Occupied Rooms", "104");
        kpis.put("Vacant Rooms", "16");
        kpis.put("Pending Requests", "7");
        kpis.put("Open Complaints", "3");
        return kpis;
    }

    /**
     * Returns KPI metrics for the Admin dashboard.
     */
    public Map<String, String> getAdminKPISummaries() {
        Map<String, String> kpis = new HashMap<>();
        kpis.put("Total Students", "412");
        kpis.put("Active Wardens", "4");
        kpis.put("Occupancy Rate", "86.7%");
        kpis.put("Monthly Revenue", "LKR 2,060,000");
        kpis.put("Overdue Payments", "11");
        return kpis;
    }

    /**
     * Returns KPI metrics for the Student dashboard.
     */
    public Map<String, String> getStudentKPISummaries(String studentId) {
        Map<String, String> kpis = new HashMap<>();
        kpis.put("Student ID", studentId);
        kpis.put("Room Number", "B-204");
        kpis.put("Payment Status", "Paid");
        kpis.put("Active Complaints", "0");
        kpis.put("Check-In Date", "2026-04-15");
        return kpis;
    }

    /**
     * Helper method to calculate occupancy percentage safely.
     */
    public double calculateOccupancyRate(int occupied, int total) {
        if (total <= 0) {
            return 0.0;
        }
        return ((double) occupied / total) * 100.0;
    }
}