package com.college.courseregistration.controller;

import com.college.courseregistration.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    @Value("${spring.application.name:college-course-registration}")
    private String appName;

    @Value("${spring.profiles.active:h2}")
    private String activeProfile;

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkHealth() {
        Map<String, Object> details = new HashMap<>();
        details.put("application", appName);
        details.put("status", "UP");
        details.put("activeProfile", activeProfile);
        details.put("database", activeProfile.contains("mysql") ? "MySQL" : "H2 (In-Memory)");
        details.put("javaVersion", System.getProperty("java.version"));
        details.put("os", System.getProperty("os.name"));
        details.put("message", "College Course Registration Backend is running successfully");

        return ResponseEntity.ok(ApiResponse.success("Application is running healthy", details));
    }
}
