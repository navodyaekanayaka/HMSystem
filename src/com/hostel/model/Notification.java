package com.hostel.model;

import java.sql.Timestamp;

public class Notification {
    private int notificationId;
    private String studentId; // null if sent to all students
    private String title;
    private String message;
    private String notificationType;
    private boolean isRead;
    private Timestamp createdAt;

    public Notification(int notificationId, String studentId, String title,
                        String message, String notificationType, boolean isRead, Timestamp createdAt) {
        this.notificationId = notificationId;
        this.studentId = studentId;
        this.title = title;
        this.message = message;
        this.notificationType = notificationType;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }

    // Getters
    public int getNotificationId() { return notificationId; }
    public String getStudentId() { return studentId; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getNotificationType() { return notificationType; }
    public boolean isRead() { return isRead; }
    public Timestamp getCreatedAt() { return createdAt; }
}