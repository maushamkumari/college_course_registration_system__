package com.college.courseregistration.controller;

import com.college.courseregistration.dto.ApiResponse;
import com.college.courseregistration.entity.Course;
import com.college.courseregistration.entity.Registration;
import com.college.courseregistration.entity.Student;
import com.college.courseregistration.enums.RegistrationStatus;
import com.college.courseregistration.exception.ResourceNotFoundException;
import com.college.courseregistration.repository.CourseRepository;
import com.college.courseregistration.repository.RegistrationRepository;
import com.college.courseregistration.repository.StudentRepository;
import com.college.courseregistration.repository.WaitingListRepository;
import com.college.courseregistration.service.RegistrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final RegistrationRepository registrationRepository;
    private final WaitingListRepository waitingListRepository;
    private final RegistrationService registrationService;

    public AdminController(
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            RegistrationRepository registrationRepository,
            WaitingListRepository waitingListRepository,
            RegistrationService registrationService) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.registrationRepository = registrationRepository;
        this.waitingListRepository = waitingListRepository;
        this.registrationService = registrationService;
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAdminStats() {
        long totalStudents = studentRepository.count();
        long totalCourses = courseRepository.count();
        long totalEnrollments = registrationRepository.countByStatus(RegistrationStatus.ENROLLED);
        long totalWaitlisted = waitingListRepository.count();

        List<Course> allCourses = courseRepository.findAll();
        int totalCapacity = allCourses.stream().mapToInt(Course::getCapacity).sum();
        int totalSeatsFilled = allCourses.stream().mapToInt(Course::getEnrolledSeats).sum();

        double occupancyRate = totalCapacity > 0 ? ((double) totalSeatsFilled / totalCapacity) * 100.0 : 0.0;

        Map<String, Integer> deptCourseCount = new HashMap<>();
        for (Course c : allCourses) {
            String dept = c.getDepartment() != null ? c.getDepartment() : "General";
            deptCourseCount.put(dept, deptCourseCount.getOrDefault(dept, 0) + 1);
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStudents", totalStudents);
        stats.put("totalCourses", totalCourses);
        stats.put("totalEnrollments", totalEnrollments);
        stats.put("totalWaitlisted", totalWaitlisted);
        stats.put("totalCapacity", totalCapacity);
        stats.put("totalSeatsFilled", totalSeatsFilled);
        stats.put("occupancyRate", Math.round(occupancyRate * 10.0) / 10.0);
        stats.put("departmentDistribution", deptCourseCount);

        return ResponseEntity.ok(ApiResponse.success("Admin stats retrieved successfully", stats));
    }

    @GetMapping("/students")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllStudents() {
        List<Student> students = studentRepository.findAll();
        List<Map<String, Object>> response = new ArrayList<>();

        for (Student s : students) {
            List<Registration> regs = registrationRepository.findByStudentId(s.getId());
            long enrolledCount = regs.stream().filter(r -> r.getStatus() == RegistrationStatus.ENROLLED).count();
            long waitlistCount = regs.stream().filter(r -> r.getStatus() == RegistrationStatus.WAITLISTED).count();

            Map<String, Object> map = new HashMap<>();
            map.put("id", s.getId());
            map.put("studentId", s.getStudentId());
            map.put("fullName", s.getFullName());
            map.put("email", s.getEmail());
            map.put("department", s.getDepartment());
            map.put("semester", s.getSemester());
            map.put("role", s.getRole());
            map.put("enrolledCount", enrolledCount);
            map.put("waitlistCount", waitlistCount);
            map.put("createdAt", s.getCreatedAt());

            response.add(map);
        }

        return ResponseEntity.ok(ApiResponse.success("All students retrieved successfully", response));
    }

    @GetMapping("/registrations")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllRegistrations() {
        List<Registration> registrations = registrationRepository.findAll();
        List<Map<String, Object>> response = new ArrayList<>();

        for (Registration r : registrations) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("studentId", r.getStudent().getId());
            map.put("studentCode", r.getStudent().getStudentId());
            map.put("studentName", r.getStudent().getFullName());
            map.put("courseId", r.getCourse().getId());
            map.put("courseCode", r.getCourse().getCourseCode());
            map.put("courseTitle", r.getCourse().getTitle());
            map.put("credits", r.getCourse().getCredits());
            map.put("status", r.getStatus().name());
            map.put("registeredAt", r.getRegisteredAt());

            response.add(map);
        }

        return ResponseEntity.ok(ApiResponse.success("All registrations retrieved successfully", response));
    }

    @DeleteMapping("/registrations/{id}")
    public ResponseEntity<ApiResponse<Void>> dropRegistrationByAdmin(@PathVariable Long id) {
        Registration reg = registrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with ID: " + id));

        registrationService.cancelRegistration(reg.getStudent().getId(), reg.getCourse().getId());
        return ResponseEntity.ok(ApiResponse.success("Registration dropped by admin", null));
    }
}
