package com.hostel.model;

public class Hostel {
    private String hostelId;
    private String hostelName;
    private String wardenId;

    public Hostel(String hostelId, String hostelName, String wardenId) {
        this.hostelId = hostelId;
        this.hostelName = hostelName;
        this.wardenId = wardenId;
    }

    public String getHostelId() {
        return hostelId;
    }

    public void setHostelId(String hostelId) {
        this.hostelId = hostelId;
    }

    public String getHostelName() {
        return hostelName;
    }

    public void setHostelName(String hostelName) {
        this.hostelName = hostelName;
    }

    public String getWardenId() {
        return wardenId;
    }

    public void setWardenId(String wardenId) {
        this.wardenId = wardenId;
    }

    @Override
    public String toString() {
        return hostelId + " - " + hostelName;
    }
}