package com.college.courseregistration.controller;

import com.college.courseregistration.dto.ApiResponse;
import com.college.courseregistration.dto.LoginRequest;
import com.college.courseregistration.dto.LoginResponse;
import com.college.courseregistration.dto.ProfileUpdateRequest;
import com.college.courseregistration.dto.StudentRegisterRequest;
import com.college.courseregistration.dto.StudentResponse;
import com.college.courseregistration.entity.Student;
import com.college.courseregistration.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<StudentResponse>> registerStudent(@Valid @RequestBody StudentRegisterRequest request) {
        StudentResponse response = authService.registerStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student registered successfully", response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> loginStudent(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.loginStudent(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @GetMapping("/profile/{id}")
    public ResponseEntity<ApiResponse<StudentResponse>> getProfile(@PathVariable Long id) {
        Student student = authService.getStudentById(id);
        return ResponseEntity.ok(ApiResponse.success("Student profile retrieved", StudentResponse.fromEntity(student)));
    }

    @PutMapping("/profile/{id}")
    public ResponseEntity<ApiResponse<StudentResponse>> updateProfile(@PathVariable Long id, @RequestBody ProfileUpdateRequest request) {
        StudentResponse updated = authService.updateProfile(id, request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", updated));
    }
}
