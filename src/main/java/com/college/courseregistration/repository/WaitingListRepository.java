package com.college.courseregistration.repository;

import com.college.courseregistration.entity.Course;
import com.college.courseregistration.entity.Student;
import com.college.courseregistration.entity.WaitingListEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WaitingListRepository extends JpaRepository<WaitingListEntry, Long> {
    List<WaitingListEntry> findByCourseOrderByQueuePositionAsc(Course course);
    List<WaitingListEntry> findByCourseIdOrderByQueuePositionAsc(Long courseId);

    Optional<WaitingListEntry> findByCourseAndStudent(Course course, Student student);
    Optional<WaitingListEntry> findByCourseIdAndStudentId(Long courseId, Long studentId);

    boolean existsByCourseIdAndStudentId(Long courseId, Long studentId);

    @Query("SELECT COALESCE(MAX(w.queuePosition), 0) FROM WaitingListEntry w WHERE w.course.id = :courseId")
    int getMaxQueuePosition(@Param("courseId") Long courseId);

    void deleteByCourseAndStudent(Course course, Student student);
    void deleteByCourseIdAndStudentId(Long courseId, Long studentId);
}
