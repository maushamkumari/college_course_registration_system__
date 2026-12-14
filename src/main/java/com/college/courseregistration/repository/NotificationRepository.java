package com.college.courseregistration.repository;

import com.college.courseregistration.entity.Notification;
import com.college.courseregistration.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByStudentOrderByCreatedAtDesc(Student student);

    List<Notification> findByStudentAndIsReadFalseOrderByCreatedAtDesc(Student student);

    long countByStudentAndIsReadFalse(Student student);
}
