package com.college.courseregistration.dto;

import com.college.courseregistration.entity.Course;

import java.util.ArrayList;
import java.util.List;

public class CourseDTO {
    private Long id;
    private String courseCode;
    private String title;
    private String description;
    private Integer credits;
    private Integer capacity;
    private Integer enrolledSeats;
    private Integer availableSeats;
    private String instructor;
    private String schedule;
    private String department;
    private String category;
    private String syllabus;
    private Integer semester;
    private java.time.LocalDateTime registrationDeadline;
    private List<String> prerequisites = new ArrayList<>();

    public CourseDTO() {
    }

    public static CourseDTO fromEntity(Course course, List<String> prerequisites) {
        if (course == null) return null;
        CourseDTO dto = new CourseDTO();
        dto.setId(course.getId());
        dto.setCourseCode(course.getCourseCode());
        dto.setTitle(course.getTitle());
        dto.setDescription(course.getDescription());
        dto.setCredits(course.getCredits());
        dto.setCapacity(course.getCapacity());
        dto.setEnrolledSeats(course.getEnrolledSeats());
        dto.setAvailableSeats(course.getAvailableSeats());
        dto.setInstructor(course.getInstructor());
        dto.setSchedule(course.getSchedule());
        dto.setDepartment(course.getDepartment() != null ? course.getDepartment() : "Computer Science");
        dto.setCategory(course.getCategory() != null ? course.getCategory() : "Core");
        dto.setSyllabus(course.getSyllabus());
        dto.setSemester(course.getSemester() != null ? course.getSemester() : 1);
        dto.setRegistrationDeadline(course.getRegistrationDeadline());
        dto.setPrerequisites(prerequisites != null ? prerequisites : new ArrayList<>());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Integer getEnrolledSeats() {
        return enrolledSeats;
    }

    public void setEnrolledSeats(Integer enrolledSeats) {
        this.enrolledSeats = enrolledSeats;
    }

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Integer availableSeats) {
        this.availableSeats = availableSeats;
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

    public List<String> getPrerequisites() {
        return prerequisites;
    }

    public void setPrerequisites(List<String> prerequisites) {
        this.prerequisites = prerequisites;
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
