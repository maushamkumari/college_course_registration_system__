package com.college.courseregistration.service;

import com.college.courseregistration.dto.CourseCreateRequest;
import com.college.courseregistration.dto.CourseDTO;
import com.college.courseregistration.dto.RegistrationResponse;
import com.college.courseregistration.dto.StudentRegisterRequest;
import com.college.courseregistration.dto.StudentResponse;
import com.college.courseregistration.enums.RegistrationStatus;
import com.college.courseregistration.exception.DuplicateRegistrationException;
import com.college.courseregistration.exception.PrerequisiteNotMetException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class RegistrationServiceTest {

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private AuthService authService;

    @Test
    public void testSuccessfulEnrollmentAndDuplicatePrevention() {
        StudentResponse student = authService.registerStudent(new StudentRegisterRequest(
                "STU3001", "Emma Watson", "emma@college.edu", "pass123", "CS", 1
        ));

        CourseDTO course = courseService.createCourse(new CourseCreateRequest(
                "CS101", "Intro CS", "Basics", 3, 20, "Prof X", "MWF", Collections.emptyList()
        ));

        RegistrationResponse reg = registrationService.registerCourse(student.getId(), course.getId());
        assertEquals(RegistrationStatus.ENROLLED, reg.getStatus());
        assertEquals("CS101", reg.getCourseCode());

        // Attempting duplicate registration should throw DuplicateRegistrationException
        assertThrows(DuplicateRegistrationException.class, () -> {
            registrationService.registerCourse(student.getId(), course.getId());
        });
    }

    @Test
    public void testPrerequisiteEnforcement() {
        StudentResponse student = authService.registerStudent(new StudentRegisterRequest(
                "STU3002", "David Miller", "david@college.edu", "pass123", "CS", 2
        ));

        CourseDTO cs101 = courseService.createCourse(new CourseCreateRequest(
                "CS101", "Intro CS", "Basics", 3, 20, "Prof X", "MWF", Collections.emptyList()
        ));

        CourseDTO cs201 = courseService.createCourse(new CourseCreateRequest(
                "CS201", "Data Structures", "Intermediate", 4, 20, "Prof Y", "TTh", List.of("CS101")
        ));

        // Attempting to register for CS201 without CS101 should throw PrerequisiteNotMetException
        PrerequisiteNotMetException ex = assertThrows(PrerequisiteNotMetException.class, () -> {
            registrationService.registerCourse(student.getId(), cs201.getId());
        });
        assertTrue(ex.getMissingPrerequisites().contains("CS101"));

        // Now register for CS101 first
        registrationService.registerCourse(student.getId(), cs101.getId());

        // Now registering for CS201 should succeed!
        RegistrationResponse reg201 = registrationService.registerCourse(student.getId(), cs201.getId());
        assertEquals(RegistrationStatus.ENROLLED, reg201.getStatus());
    }

    @Test
    public void testWaitingListQueueAndPromotionOnCancellation() {
        // Create course with capacity = 1
        CourseDTO limitedCourse = courseService.createCourse(new CourseCreateRequest(
                "CS_CAP1", "Seminar", "Special", 1, 1, "Prof Z", "Fri", Collections.emptyList()
        ));

        StudentResponse student1 = authService.registerStudent(new StudentRegisterRequest(
                "STU_Q1", "Student One", "s1@college.edu", "pass123", "CS", 1
        ));

        StudentResponse student2 = authService.registerStudent(new StudentRegisterRequest(
                "STU_Q2", "Student Two", "s2@college.edu", "pass123", "CS", 1
        ));

        StudentResponse student3 = authService.registerStudent(new StudentRegisterRequest(
                "STU_Q3", "Student Three", "s3@college.edu", "pass123", "CS", 1
        ));

        // Student 1 gets the 1 available seat
        RegistrationResponse reg1 = registrationService.registerCourse(student1.getId(), limitedCourse.getId());
        assertEquals(RegistrationStatus.ENROLLED, reg1.getStatus());

        // Student 2 attempts -> Course full -> Enqueued at position 1
        RegistrationResponse reg2 = registrationService.registerCourse(student2.getId(), limitedCourse.getId());
        assertEquals(RegistrationStatus.WAITLISTED, reg2.getStatus());
        assertEquals(1, reg2.getQueuePosition());

        // Student 3 attempts -> Course full -> Enqueued at position 2
        RegistrationResponse reg3 = registrationService.registerCourse(student3.getId(), limitedCourse.getId());
        assertEquals(RegistrationStatus.WAITLISTED, reg3.getStatus());
        assertEquals(2, reg3.getQueuePosition());

        // Now Student 1 cancels their course!
        registrationService.cancelRegistration(student1.getId(), limitedCourse.getId());

        // Student 2 (head of queue) should be automatically promoted to ENROLLED!
        List<RegistrationResponse> s2Regs = registrationService.getStudentRegistrations(student2.getId());
        assertEquals(1, s2Regs.size());
        assertEquals(RegistrationStatus.ENROLLED, s2Regs.get(0).getStatus());

        // Student 3 should now be shifted to position #1 in the waiting list!
        List<RegistrationResponse> s3Regs = registrationService.getStudentRegistrations(student3.getId());
        assertEquals(1, s3Regs.size());
        assertEquals(RegistrationStatus.WAITLISTED, s3Regs.get(0).getStatus());
        assertEquals(1, s3Regs.get(0).getQueuePosition());
    }

    @Test
    public void testStudentRegistrationsUsingCustomLinkedList() {
        StudentResponse student = authService.registerStudent(new StudentRegisterRequest(
                "STU_LIST", "List User", "list@college.edu", "pass123", "CS", 1
        ));

        CourseDTO c1 = courseService.createCourse(new CourseCreateRequest(
                "C1", "Course 1", "", 3, 10, "Prof 1", "M", Collections.emptyList()
        ));
        CourseDTO c2 = courseService.createCourse(new CourseCreateRequest(
                "C2", "Course 2", "", 3, 10, "Prof 2", "T", Collections.emptyList()
        ));

        registrationService.registerCourse(student.getId(), c1.getId());
        registrationService.registerCourse(student.getId(), c2.getId());

        List<RegistrationResponse> list = registrationService.getStudentRegistrations(student.getId());
        assertEquals(2, list.size());
        assertEquals("C1", list.get(0).getCourseCode());
        assertEquals("C2", list.get(1).getCourseCode());
    }
}
