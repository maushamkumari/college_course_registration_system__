package com.college.courseregistration.service;

import com.college.courseregistration.dsa.CustomHashMap;
import com.college.courseregistration.dsa.PrerequisiteGraph;
import com.college.courseregistration.dto.CourseCreateRequest;
import com.college.courseregistration.dto.CourseDTO;
import com.college.courseregistration.entity.Course;
import com.college.courseregistration.entity.CoursePrerequisite;
import com.college.courseregistration.exception.DuplicateRegistrationException;
import com.college.courseregistration.exception.ResourceNotFoundException;
import com.college.courseregistration.repository.CoursePrerequisiteRepository;
import com.college.courseregistration.repository.CourseRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final CoursePrerequisiteRepository prerequisiteRepository;

    // DSA Component 1: Custom HashMap for O(1) in-memory course code lookup
    private final CustomHashMap<String, CourseDTO> courseCache = new CustomHashMap<>();

    // DSA Component 4: Graph with DFS cycle detection and BFS prerequisite traversal
    private final PrerequisiteGraph prerequisiteGraph = new PrerequisiteGraph();

    public CourseService(CourseRepository courseRepository, CoursePrerequisiteRepository prerequisiteRepository) {
        this.courseRepository = courseRepository;
        this.prerequisiteRepository = prerequisiteRepository;
    }

    @PostConstruct
    public synchronized void initializeCaches() {
        refreshCaches();
    }

    /**
     * Refreshes the CustomHashMap and PrerequisiteGraph from the database.
     */
    @Transactional(readOnly = true)
    public synchronized void refreshCaches() {
        courseCache.clear();
        prerequisiteGraph.clear();

        List<Course> allCourses = courseRepository.findAll();
        for (Course c : allCourses) {
            prerequisiteGraph.addCourse(c.getCourseCode());
        }

        List<CoursePrerequisite> allPrereqs = prerequisiteRepository.findAll();
        for (CoursePrerequisite cp : allPrereqs) {
            try {
                prerequisiteGraph.addPrerequisite(
                        cp.getCourse().getCourseCode(),
                        cp.getPrerequisiteCourse().getCourseCode()
                );
            } catch (Exception ignored) {
            }
        }

        for (Course c : allCourses) {
            List<String> prereqCodes = prerequisiteGraph.getDirectPrerequisites(c.getCourseCode())
                    .stream().sorted().collect(Collectors.toList());
            CourseDTO dto = CourseDTO.fromEntity(c, prereqCodes);
            courseCache.put(c.getCourseCode().toUpperCase(), dto);
        }
    }

    /**
     * O(1) Fast Course Lookup using Custom HashMap.
     */
    public Optional<CourseDTO> getCourseByCode(String courseCode) {
        if (courseCode == null) return Optional.empty();
        String codeUpper = courseCode.toUpperCase().trim();
        CourseDTO cached = courseCache.get(codeUpper);
        if (cached != null) {
            return Optional.of(cached);
        }

        // Fallback to database if not in cache
        return courseRepository.findByCourseCode(codeUpper).map(course -> {
            List<String> prereqs = new ArrayList<>(prerequisiteGraph.getDirectPrerequisites(codeUpper));
            CourseDTO dto = CourseDTO.fromEntity(course, prereqs);
            courseCache.put(codeUpper, dto);
            return dto;
        });
    }

    @Transactional(readOnly = true)
    public List<CourseDTO> getAllCourses() {
        List<Course> courses = courseRepository.findAllByOrderByCourseCodeAsc();
        return courses.stream().map(c -> {
            List<String> prereqs = new ArrayList<>(prerequisiteGraph.getDirectPrerequisites(c.getCourseCode()));
            return CourseDTO.fromEntity(c, prereqs);
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Course getCourseEntityById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + id));
    }

    @Transactional
    public CourseDTO createCourse(CourseCreateRequest request) {
        String code = request.getCourseCode().toUpperCase().trim();
        if (courseRepository.existsByCourseCode(code)) {
            throw new DuplicateRegistrationException("Course code " + code + " already exists");
        }

        // Cycle Check using PrerequisiteGraph:
        // Test whether adding proposed prerequisites would introduce a circular dependency
        if (request.getPrerequisiteCodes() != null && !request.getPrerequisiteCodes().isEmpty()) {
            for (String prereqCode : request.getPrerequisiteCodes()) {
                String pUpper = prereqCode.toUpperCase().trim();
                if (code.equals(pUpper)) {
                    throw new IllegalArgumentException("Course cannot be a prerequisite of itself: " + code);
                }
                // Check if pUpper indirectly requires code
                Set<String> existingPrereqs = prerequisiteGraph.getAllPrerequisites(pUpper);
                if (existingPrereqs.contains(code)) {
                    throw new IllegalArgumentException("Circular prerequisite detected between " + code + " and " + pUpper);
                }
            }
        }

        Course course = new Course(
                code,
                request.getTitle(),
                request.getDescription(),
                request.getCredits(),
                request.getCapacity(),
                request.getInstructor(),
                request.getSchedule(),
                request.getDepartment() != null ? request.getDepartment() : "Computer Science",
                request.getCategory() != null ? request.getCategory() : "Core",
                request.getSyllabus(),
                request.getSemester() != null ? request.getSemester() : 1,
                request.getRegistrationDeadline()
        );
        Course saved = courseRepository.save(course);

        // Save prerequisites
        List<String> addedPrereqs = new ArrayList<>();
        if (request.getPrerequisiteCodes() != null) {
            for (String prereqCode : request.getPrerequisiteCodes()) {
                String pUpper = prereqCode.toUpperCase().trim();
                Course prereqEntity = courseRepository.findByCourseCode(pUpper)
                        .orElseThrow(() -> new ResourceNotFoundException("Prerequisite course not found: " + pUpper));
                CoursePrerequisite cp = new CoursePrerequisite(saved, prereqEntity);
                prerequisiteRepository.save(cp);
                addedPrereqs.add(pUpper);
            }
        }

        // Update in-memory DSA structures
        prerequisiteGraph.addCourse(code);
        for (String p : addedPrereqs) {
            prerequisiteGraph.addPrerequisite(code, p);
        }

        CourseDTO dto = CourseDTO.fromEntity(saved, addedPrereqs);
        courseCache.put(code, dto);
        return dto;
    }

    @Transactional
    public CourseDTO updateCourse(Long id, CourseCreateRequest request) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + id));

        if (request.getTitle() != null) course.setTitle(request.getTitle());
        if (request.getDescription() != null) course.setDescription(request.getDescription());
        if (request.getCredits() != null) course.setCredits(request.getCredits());
        if (request.getCapacity() != null) course.setCapacity(request.getCapacity());
        if (request.getInstructor() != null) course.setInstructor(request.getInstructor());
        if (request.getSchedule() != null) course.setSchedule(request.getSchedule());
        if (request.getDepartment() != null) course.setDepartment(request.getDepartment());
        if (request.getCategory() != null) course.setCategory(request.getCategory());
        if (request.getSyllabus() != null) course.setSyllabus(request.getSyllabus());
        if (request.getSemester() != null) course.setSemester(request.getSemester());
        if (request.getRegistrationDeadline() != null) course.setRegistrationDeadline(request.getRegistrationDeadline());

        Course saved = courseRepository.save(course);
        refreshCaches();
        return getCourseByCode(saved.getCourseCode())
                .orElse(CourseDTO.fromEntity(saved, Collections.emptyList()));
    }

    @Transactional
    public void deleteCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + id));
        prerequisiteRepository.deleteByCourse(course);
        prerequisiteRepository.deleteByPrerequisiteCourse(course);
        courseRepository.delete(course);
        refreshCaches();
    }

    public PrerequisiteGraph getPrerequisiteGraph() {
        return prerequisiteGraph;
    }

    public CustomHashMap<String, CourseDTO> getCourseCache() {
        return courseCache;
    }
}
