package com.college.courseregistration.dto;

import com.college.courseregistration.enums.RegistrationStatus;

import java.time.LocalDateTime;

public class RegistrationResponse {
    private Long registrationId;
    private Long studentId;
    private String studentIdentifier;
    private Long courseId;
    private String courseCode;
    private String courseTitle;
    private RegistrationStatus status;
    private Integer queuePosition;
    private LocalDateTime registeredAt;
    private String message;

    public RegistrationResponse() {
    }

    public RegistrationResponse(Long registrationId, Long studentId, String studentIdentifier, Long courseId, String courseCode, String courseTitle, RegistrationStatus status, Integer queuePosition, LocalDateTime registeredAt, String message) {
        this.registrationId = registrationId;
        this.studentId = studentId;
        this.studentIdentifier = studentIdentifier;
        this.courseId = courseId;
        this.courseCode = courseCode;
        this.courseTitle = courseTitle;
        this.status = status;
        this.queuePosition = queuePosition;
        this.registeredAt = registeredAt;
        this.message = message;
    }

    public Long getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(Long registrationId) {
        this.registrationId = registrationId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentIdentifier() {
        return studentIdentifier;
    }

    public void setStudentIdentifier(String studentIdentifier) {
        this.studentIdentifier = studentIdentifier;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public RegistrationStatus getStatus() {
        return status;
    }

    public void setStatus(RegistrationStatus status) {
        this.status = status;
    }

    public Integer getQueuePosition() {
        return queuePosition;
    }

    public void setQueuePosition(Integer queuePosition) {
        this.queuePosition = queuePosition;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(LocalDateTime registeredAt) {
        this.registeredAt = registeredAt;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
