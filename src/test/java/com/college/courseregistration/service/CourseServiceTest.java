package com.college.courseregistration.service;

import com.college.courseregistration.dto.CourseCreateRequest;
import com.college.courseregistration.dto.CourseDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class CourseServiceTest {

    @Autowired
    private CourseService courseService;

    @Test
    public void testCreateAndFastLookupCourse() {
        CourseCreateRequest req = new CourseCreateRequest(
                "CS101",
                "Introduction to Computer Science",
                "Foundational course",
                4,
                30,
                "Dr. Turing",
                "MWF 10:00 AM",
                Collections.emptyList()
        );

        CourseDTO created = courseService.createCourse(req);
        assertNotNull(created.getId());
        assertEquals("CS101", created.getCourseCode());
        assertEquals(30, created.getAvailableSeats());

        // Test O(1) CustomHashMap lookup
        Optional<CourseDTO> found = courseService.getCourseByCode("CS101");
        assertTrue(found.isPresent());
        assertEquals("Introduction to Computer Science", found.get().getTitle());
    }

    @Test
    public void testPrerequisiteCyclePrevention() {
        // Create CS101
        courseService.createCourse(new CourseCreateRequest(
                "CS101", "Intro CS", "", 3, 30, "Prof A", "TTh", Collections.emptyList()
        ));

        // Create CS201 with prereq CS101
        courseService.createCourse(new CourseCreateRequest(
                "CS201", "Data Structures", "", 4, 30, "Prof B", "MWF", List.of("CS101")
        ));

        // Attempt to create CS301 with prereq CS201
        courseService.createCourse(new CourseCreateRequest(
                "CS301", "Algorithms", "", 4, 30, "Prof C", "MWF", List.of("CS201")
        ));

        // Now attempt to add CS101 with prereq CS301 (creates cycle CS101 -> CS301 -> CS201 -> CS101)
        CourseCreateRequest cyclicReq = new CourseCreateRequest(
                "CS999", "Cycle Test", "", 3, 30, "Prof D", "TTh", List.of("CS301")
        );
        courseService.createCourse(cyclicReq);

        // Making CS101 require CS999 would be a cycle
        assertThrows(IllegalArgumentException.class, () -> {
            courseService.getPrerequisiteGraph().addPrerequisite("CS101", "CS999");
        });
    }
}
