package com.college.courseregistration.dto;

public class ProfileUpdateRequest {

    private String fullName;
    private String email;
    private String department;
    private Integer semester;
    private String currentPassword;
    private String newPassword;

    public ProfileUpdateRequest() {
    }

    public ProfileUpdateRequest(String fullName, String email, String department, Integer semester) {
        this.fullName = fullName;
        this.email = email;
        this.department = department;
        this.semester = semester;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
