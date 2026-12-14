package com.college.courseregistration.repository;

import com.college.courseregistration.entity.Course;
import com.college.courseregistration.entity.Registration;
import com.college.courseregistration.entity.Student;
import com.college.courseregistration.enums.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    Optional<Registration> findByStudentAndCourse(Student student, Course course);
    Optional<Registration> findByStudentIdAndCourseId(Long studentId, Long courseId);

    List<Registration> findByStudentId(Long studentId);
    List<Registration> findByStudentStudentId(String studentId);

    List<Registration> findByCourseIdAndStatus(Long courseId, RegistrationStatus status);
    List<Registration> findByStatus(RegistrationStatus status);
    long countByStatus(RegistrationStatus status);

    boolean existsByStudentIdAndCourseIdAndStatus(Long studentId, Long courseId, RegistrationStatus status);
    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
}
