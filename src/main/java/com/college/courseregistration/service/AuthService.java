package com.college.courseregistration.service;

import com.college.courseregistration.dto.LoginRequest;
import com.college.courseregistration.dto.LoginResponse;
import com.college.courseregistration.dto.ProfileUpdateRequest;
import com.college.courseregistration.dto.StudentRegisterRequest;
import com.college.courseregistration.dto.StudentResponse;
import com.college.courseregistration.entity.Student;
import com.college.courseregistration.exception.DuplicateRegistrationException;
import com.college.courseregistration.exception.ResourceNotFoundException;
import com.college.courseregistration.repository.StudentRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuthService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(StudentRepository studentRepository, PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public StudentResponse registerStudent(StudentRegisterRequest request) {
        if (studentRepository.existsByStudentId(request.getStudentId())) {
            throw new DuplicateRegistrationException("Student ID " + request.getStudentId() + " already exists");
        }
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateRegistrationException("Email " + request.getEmail() + " is already registered");
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());
        Student student = new Student(
                request.getStudentId(),
                request.getFullName(),
                request.getEmail(),
                hashedPassword,
                request.getDepartment(),
                request.getSemester()
        );

        Student saved = studentRepository.save(student);
        return StudentResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public LoginResponse loginStudent(LoginRequest request) {
        String identifier = request.getIdentifier().trim();
        Student student = studentRepository.findByStudentId(identifier)
                .or(() -> studentRepository.findByEmail(identifier))
                .orElseThrow(() -> new ResourceNotFoundException("Invalid credentials: student not found"));

        if (!passwordEncoder.matches(request.getPassword(), student.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials: password does not match");
        }

        String sessionToken = "TOKEN-" + UUID.randomUUID();
        return new LoginResponse(StudentResponse.fromEntity(student), sessionToken, "Login successful");
    }

    @Transactional
    public StudentResponse updateProfile(Long id, ProfileUpdateRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            student.setFullName(request.getFullName().trim());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String newEmail = request.getEmail().trim();
            if (!newEmail.equalsIgnoreCase(student.getEmail()) && studentRepository.existsByEmail(newEmail)) {
                throw new DuplicateRegistrationException("Email " + newEmail + " is already taken");
            }
            student.setEmail(newEmail);
        }
        if (request.getDepartment() != null && !request.getDepartment().isBlank()) {
            student.setDepartment(request.getDepartment().trim());
        }
        if (request.getSemester() != null && request.getSemester() > 0) {
            student.setSemester(request.getSemester());
        }
        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()) {
            if (request.getCurrentPassword() == null || !passwordEncoder.matches(request.getCurrentPassword(), student.getPasswordHash())) {
                throw new IllegalArgumentException("Current password is incorrect");
            }
            student.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        }

        Student saved = studentRepository.save(student);
        return StudentResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
    }
}
