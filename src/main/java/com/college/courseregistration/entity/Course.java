package com.college.courseregistration.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.LocalDateTime;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_code", nullable = false, unique = true, length = 20)
    private String courseCode;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Integer credits;

    @Column(nullable = false)
    private Integer capacity;

    @Column(name = "enrolled_seats", nullable = false)
    private Integer enrolledSeats = 0;

    @Column(length = 100)
    private String instructor;

    @Column(length = 100)
    private String schedule;

    @Column(length = 100)
    private String department = "Computer Science";

    @Column(length = 50)
    private String category = "Core";

    @Column(columnDefinition = "TEXT")
    private String syllabus;

    @Column
    private Integer semester = 1;

    @Column(name = "registration_deadline")
    private LocalDateTime registrationDeadline;

    @Version
    private Long version = 0L;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Course() {
    }

    public Course(String courseCode, String title, String description, Integer credits, Integer capacity, String instructor, String schedule) {
        this(courseCode, title, description, credits, capacity, instructor, schedule, "Computer Science", "Core", null, 1, null);
    }

    public Course(String courseCode, String title, String description, Integer credits, Integer capacity, String instructor, String schedule, String department, String category, String syllabus, Integer semester, LocalDateTime registrationDeadline) {
        this.courseCode = courseCode != null ? courseCode.toUpperCase().trim() : null;
        this.title = title;
        this.description = description;
        this.credits = credits != null ? credits : 3;
        this.capacity = capacity != null ? capacity : 30;
        this.enrolledSeats = 0;
        this.instructor = instructor;
        this.schedule = schedule;
        this.department = (department != null && !department.isBlank()) ? department : "Computer Science";
        this.category = (category != null && !category.isBlank()) ? category : "Core";
        this.syllabus = syllabus;
        this.semester = semester != null ? semester : 1;
        this.registrationDeadline = registrationDeadline;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.enrolledSeats == null) {
            this.enrolledSeats = 0;
        }
    }

    public boolean hasAvailableSeats() {
        return enrolledSeats < capacity;
    }

    public int getAvailableSeats() {
        return Math.max(0, capacity - enrolledSeats);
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
        this.courseCode = courseCode != null ? courseCode.toUpperCase().trim() : null;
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

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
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

    public LocalDateTime getRegistrationDeadline() {
        return registrationDeadline;
    }

    public void setRegistrationDeadline(LocalDateTime registrationDeadline) {
        this.registrationDeadline = registrationDeadline;
    }
}
