package com.college.courseregistration.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

public class CourseCreateRequest {

    @NotBlank(message = "Course code is required")
    private String courseCode;

    @NotBlank(message = "Course title is required")
    private String title;

    private String description;

    @NotNull(message = "Credits are required")
    @Min(value = 1, message = "Credits must be at least 1")
    private Integer credits;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    private String instructor;
    private String schedule;
    private String department;
    private String category;
    private String syllabus;
    private Integer semester;
    private java.time.LocalDateTime registrationDeadline;
    private List<String> prerequisiteCodes = new ArrayList<>();

    public CourseCreateRequest() {
    }

    public CourseCreateRequest(String courseCode, String title, String description, Integer credits, Integer capacity, String instructor, String schedule, List<String> prerequisiteCodes) {
        this(courseCode, title, description, credits, capacity, instructor, schedule, "Computer Science", "Core", null, 1, null, prerequisiteCodes);
    }

    public CourseCreateRequest(String courseCode, String title, String description, Integer credits, Integer capacity, String instructor, String schedule, String department, String category, String syllabus, Integer semester, java.time.LocalDateTime registrationDeadline, List<String> prerequisiteCodes) {
        this.courseCode = courseCode;
        this.title = title;
        this.description = description;
        this.credits = credits;
        this.capacity = capacity;
        this.instructor = instructor;
        this.schedule = schedule;
        this.department = department != null ? department : "Computer Science";
        this.category = category != null ? category : "Core";
        this.syllabus = syllabus;
        this.semester = semester != null ? semester : 1;
        this.registrationDeadline = registrationDeadline;
        this.prerequisiteCodes = prerequisiteCodes != null ? prerequisiteCodes : new ArrayList<>();
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getCredits() {
        return credits;
    }

    public void setCredits(Integer credits) {
        this.credits = credits;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }

    public String getSchedule() {
        return schedule;
    }

    public void setSchedule(String schedule) {
        this.schedule = schedule;
    }

    public List<String> getPrerequisiteCodes() {
        return prerequisiteCodes;
    }

    public void setPrerequisiteCodes(List<String> prerequisiteCodes) {
        this.prerequisiteCodes = prerequisiteCodes;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSyllabus() {
        return syllabus;
    }

    public void setSyllabus(String syllabus) {
        this.syllabus = syllabus;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public java.time.LocalDateTime getRegistrationDeadline() {
        return registrationDeadline;
    }

    public void setRegistrationDeadline(java.time.LocalDateTime registrationDeadline) {
        this.registrationDeadline = registrationDeadline;
    }
}
