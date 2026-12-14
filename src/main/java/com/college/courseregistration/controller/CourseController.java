package com.college.courseregistration.controller;

import com.college.courseregistration.dto.ApiResponse;
import com.college.courseregistration.dto.CourseCreateRequest;
import com.college.courseregistration.dto.CourseDTO;
import com.college.courseregistration.exception.ResourceNotFoundException;
import com.college.courseregistration.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    /**
     * View all available courses with current capacity and direct prerequisites.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CourseDTO>>> getAllCourses() {
        List<CourseDTO> courses = courseService.getAllCourses();
        return ResponseEntity.ok(ApiResponse.success("Courses retrieved successfully", courses));
    }

    /**
     * Fast O(1) course lookup using CustomHashMap.
     */
    @GetMapping("/{courseCode}")
    public ResponseEntity<ApiResponse<CourseDTO>> getCourseByCode(@PathVariable String courseCode) {
        CourseDTO course = courseService.getCourseByCode(courseCode)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with code: " + courseCode));
        return ResponseEntity.ok(ApiResponse.success("Course found", course));
    }

    /**
     * Add new course with prerequisite cycle validation via PrerequisiteGraph.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<CourseDTO>> createCourse(@Valid @RequestBody CourseCreateRequest request) {
        CourseDTO created = courseService.createCourse(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Course created successfully", created));
    }

    /**
     * Check course prerequisites (direct and all transitive prerequisites via Graph BFS).
     */
    @GetMapping("/{courseCode}/prerequisites")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPrerequisites(@PathVariable String courseCode) {
        String code = courseCode.toUpperCase().trim();
        Set<String> direct = courseService.getPrerequisiteGraph().getDirectPrerequisites(code);
        Set<String> all = courseService.getPrerequisiteGraph().getAllPrerequisites(code);

        Map<String, Object> data = new HashMap<>();
        data.put("courseCode", code);
        data.put("directPrerequisites", direct);
        data.put("allTransitivePrerequisites", all);
        return ResponseEntity.ok(ApiResponse.success("Prerequisites for " + code, data));
    }

    @GetMapping("/curriculum/sequence")
    public ResponseEntity<ApiResponse<List<String>>> getCurriculumSequence() {
        List<String> sequence = courseService.getPrerequisiteGraph().getTopologicalSort();
        return ResponseEntity.ok(ApiResponse.success("Recommended academic course sequence (Topological Order)", sequence));
    }

    /**
     * Update an existing course (Admin).
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseDTO>> updateCourse(@PathVariable Long id, @RequestBody CourseCreateRequest request) {
        CourseDTO updated = courseService.updateCourse(id, request);
        return ResponseEntity.ok(ApiResponse.success("Course updated successfully", updated));
    }

    /**
     * Delete an existing course (Admin).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok(ApiResponse.success("Course deleted successfully", null));
    }
}
