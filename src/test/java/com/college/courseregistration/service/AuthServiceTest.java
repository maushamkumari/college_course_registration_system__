package com.college.courseregistration.service;

import com.college.courseregistration.dto.LoginRequest;
import com.college.courseregistration.dto.LoginResponse;
import com.college.courseregistration.dto.StudentRegisterRequest;
import com.college.courseregistration.dto.StudentResponse;
import com.college.courseregistration.exception.DuplicateRegistrationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Test
    public void testStudentRegistrationAndLogin() {
        StudentRegisterRequest reg = new StudentRegisterRequest(
                "STU2001",
                "Alice Smith",
                "alice@college.edu",
                "password123",
                "Computer Science",
                2
        );

        StudentResponse resp = authService.registerStudent(reg);
        assertNotNull(resp.getId());
        assertEquals("STU2001", resp.getStudentId());
        assertEquals("Alice Smith", resp.getFullName());

        // Test Login with studentId
        LoginResponse loginResp = authService.loginStudent(new LoginRequest("STU2001", "password123"));
        assertNotNull(loginResp.getToken());
        assertEquals("STU2001", loginResp.getStudent().getStudentId());

        // Test Login with email
        LoginResponse loginEmailResp = authService.loginStudent(new LoginRequest("alice@college.edu", "password123"));
        assertEquals("STU2001", loginEmailResp.getStudent().getStudentId());

        // Test wrong password
        assertThrows(IllegalArgumentException.class, () -> {
            authService.loginStudent(new LoginRequest("STU2001", "wrongpass"));
        });
    }

    @Test
    public void testDuplicateStudentIdOrEmail() {
        StudentRegisterRequest reg1 = new StudentRegisterRequest(
                "STU2002",
                "Bob Jones",
                "bob@college.edu",
                "secret123",
                "Math",
                1
        );
        authService.registerStudent(reg1);

        // Duplicate studentId
        StudentRegisterRequest dupId = new StudentRegisterRequest(
                "STU2002",
                "Bob Another",
                "bob2@college.edu",
                "secret123",
                "Math",
                1
        );
        assertThrows(DuplicateRegistrationException.class, () -> authService.registerStudent(dupId));

        // Duplicate email
        StudentRegisterRequest dupEmail = new StudentRegisterRequest(
                "STU2003",
                "Bob Third",
                "bob@college.edu",
                "secret123",
                "Math",
                1
        );
        assertThrows(DuplicateRegistrationException.class, () -> authService.registerStudent(dupEmail));
    }
}
