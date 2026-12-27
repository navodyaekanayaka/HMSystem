package com.hostel.model;

public class Student extends User {
    private String regNo;
    private String faculty;
    private String academicYear; // 1st Year, 2nd Year, 3rd Year, 4th Year

    public Student(String userId, String fullName, String email, String phone, boolean active,
                   String regNo, String faculty, String academicYear) {
        super(userId, fullName, email, "STUDENT", phone, active);
        this.regNo = regNo;
        this.faculty = faculty;
        this.academicYear = academicYear;
    }

    public String getRegNo() { return regNo; }
    public void setRegNo(String regNo) { this.regNo = regNo; }

    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    @Override
    public String getDashboardTitle() {
        return "Student Resident Portal - " + getFullName() + " (" + regNo + ")";
    }
}