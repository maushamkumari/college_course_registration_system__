package com.college.courseregistration.service;

import com.college.courseregistration.entity.Notification;
import com.college.courseregistration.entity.Student;
import com.college.courseregistration.exception.ResourceNotFoundException;
import com.college.courseregistration.repository.NotificationRepository;
import com.college.courseregistration.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final StudentRepository studentRepository;

    public NotificationService(NotificationRepository notificationRepository, StudentRepository studentRepository) {
        this.notificationRepository = notificationRepository;
        this.studentRepository = studentRepository;
    }

    public Notification createNotification(Student student, String title, String message, String type) {
        Notification notification = new Notification(student, title, message, type);
        return notificationRepository.save(notification);
    }

    public List<Notification> getNotificationsForStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        return notificationRepository.findByStudentOrderByCreatedAtDesc(student);
    }

    public long getUnreadCount(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        return notificationRepository.countByStudentAndIsReadFalse(student);
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with ID: " + notificationId));
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
        List<Notification> unread = notificationRepository.findByStudentAndIsReadFalseOrderByCreatedAtDesc(student);
        for (Notification n : unread) {
            n.setRead(true);
        }
        notificationRepository.saveAll(unread);
    }
}
