package com.college.courseregistration.dto;

import com.college.courseregistration.entity.Student;

public class StudentResponse {
    private Long id;
    private String studentId;
    private String fullName;
    private String email;
    private String department;
    private Integer semester;
    private String role;

    public StudentResponse() {
    }

    public StudentResponse(Long id, String studentId, String fullName, String email, String department, Integer semester) {
        this(id, studentId, fullName, email, department, semester, "STUDENT");
    }

    public StudentResponse(Long id, String studentId, String fullName, String email, String department, Integer semester, String role) {
        this.id = id;
        this.studentId = studentId;
        this.fullName = fullName;
        this.email = email;
        this.department = department;
        this.semester = semester;
        this.role = role != null ? role : "STUDENT";
    }

    public static StudentResponse fromEntity(Student student) {
        if (student == null) return null;
        return new StudentResponse(
                student.getId(),
                student.getStudentId(),
                student.getFullName(),
                student.getEmail(),
                student.getDepartment(),
                student.getSemester(),
                student.getRole()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
