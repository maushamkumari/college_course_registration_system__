package com.college.courseregistration.repository;

import com.college.courseregistration.entity.Course;
import com.college.courseregistration.entity.CoursePrerequisite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoursePrerequisiteRepository extends JpaRepository<CoursePrerequisite, Long> {
    List<CoursePrerequisite> findByCourse(Course course);
    List<CoursePrerequisite> findByCourseId(Long courseId);
    boolean existsByCourseAndPrerequisiteCourse(Course course, Course prerequisiteCourse);
    void deleteByCourseAndPrerequisiteCourse(Course course, Course prerequisiteCourse);
    void deleteByCourse(Course course);
    void deleteByPrerequisiteCourse(Course prerequisiteCourse);
}
