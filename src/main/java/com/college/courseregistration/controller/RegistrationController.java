package com.college.courseregistration.controller;

import com.college.courseregistration.dto.ApiResponse;
import com.college.courseregistration.dto.RegistrationRequest;
import com.college.courseregistration.dto.RegistrationResponse;
import com.college.courseregistration.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    /**
     * Register for a course (or place into waiting list if full).
     */
    @PostMapping("/enroll")
    public ResponseEntity<ApiResponse<RegistrationResponse>> enrollCourse(@Valid @RequestBody RegistrationRequest request) {
        RegistrationResponse response = registrationService.registerCourse(request.getStudentId(), request.getCourseId());
        return ResponseEntity.ok(ApiResponse.success(response.getMessage(), response));
    }

    /**
     * Cancel/drop a registered course and automatically promote the head of the waitlist if available.
     */
    @PostMapping("/cancel")
    public ResponseEntity<ApiResponse<RegistrationResponse>> cancelCourse(
            @RequestParam Long studentId,
            @RequestParam Long courseId) {
        RegistrationResponse response = registrationService.cancelRegistration(studentId, courseId);
        return ResponseEntity.ok(ApiResponse.success(response.getMessage(), response));
    }

    /**
     * View all registered courses for a student (ordered sequentially via CustomLinkedList).
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<RegistrationResponse>>> getStudentCourses(@PathVariable Long studentId) {
        List<RegistrationResponse> courses = registrationService.getStudentRegistrations(studentId);
        return ResponseEntity.ok(ApiResponse.success("Student courses retrieved", courses));
    }
}
