package com.college.courseregistration.repository;

import com.college.courseregistration.entity.Course;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    Optional<Course> findByCourseCode(String courseCode);
    boolean existsByCourseCode(String courseCode);

    List<Course> findAllByOrderByCourseCodeAsc();

    /**
     * Pessimistic write lock for strict concurrency control during seat allocation.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Course c WHERE c.id = :id")
    Optional<Course> findByIdWithLock(@Param("id") Long id);

    /**
     * Concurrency-safe atomic seat increment query.
     * Guarantees at database level that enrolledSeats cannot exceed capacity even under high concurrency.
     * Returns 1 if seat successfully allocated, 0 if course is full.
     */
    @Modifying
    @Query("UPDATE Course c SET c.enrolledSeats = c.enrolledSeats + 1, c.version = c.version + 1 WHERE c.id = :id AND c.enrolledSeats < c.capacity")
    int allocateSeatAtomic(@Param("id") Long id);

    /**
     * Concurrency-safe atomic seat decrement query.
     * Returns 1 if seat freed, 0 otherwise.
     */
    @Modifying
    @Query("UPDATE Course c SET c.enrolledSeats = c.enrolledSeats - 1, c.version = c.version + 1 WHERE c.id = :id AND c.enrolledSeats > 0")
    int releaseSeatAtomic(@Param("id") Long id);
}
