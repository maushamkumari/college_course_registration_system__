package com.college.courseregistration.dto;

public class LoginResponse {
    private StudentResponse student;
    private String token;
    private String message;

    public LoginResponse() {
    }

    public LoginResponse(StudentResponse student, String token, String message) {
        this.student = student;
        this.token = token;
        this.message = message;
    }

    public StudentResponse getStudent() {
        return student;
    }

    public void setStudent(StudentResponse student) {
        this.student = student;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
