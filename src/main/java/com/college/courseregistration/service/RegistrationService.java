package com.college.courseregistration.service;

import com.college.courseregistration.dsa.CustomLinkedList;
import com.college.courseregistration.dsa.CustomQueue;
import com.college.courseregistration.dsa.PrerequisiteGraph;
import com.college.courseregistration.dto.RegistrationResponse;
import com.college.courseregistration.entity.Course;
import com.college.courseregistration.entity.Registration;
import com.college.courseregistration.entity.Student;
import com.college.courseregistration.entity.WaitingListEntry;
import com.college.courseregistration.enums.RegistrationStatus;
import com.college.courseregistration.exception.DuplicateRegistrationException;
import com.college.courseregistration.exception.PrerequisiteNotMetException;
import com.college.courseregistration.exception.ResourceNotFoundException;
import com.college.courseregistration.repository.CourseRepository;
import com.college.courseregistration.repository.RegistrationRepository;
import com.college.courseregistration.repository.StudentRepository;
import com.college.courseregistration.repository.WaitingListRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final WaitingListRepository waitingListRepository;
    private final CourseService courseService;
    private final NotificationService notificationService;

    public RegistrationService(
            RegistrationRepository registrationRepository,
            CourseRepository courseRepository,
            StudentRepository studentRepository,
            WaitingListRepository waitingListRepository,
            CourseService courseService,
            NotificationService notificationService) {
        this.registrationRepository = registrationRepository;
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
        this.waitingListRepository = waitingListRepository;
        this.courseService = courseService;
        this.notificationService = notificationService;
    }

    /**
     * Concurrency-safe course registration with:
     * 1. Duplicate registration prevention
     * 2. Prerequisite verification using PrerequisiteGraph (BFS/DFS)
     * 3. Atomic database seat allocation
     * 4. FIFO Waiting list queueing using CustomQueue when course is full
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public RegistrationResponse registerCourse(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + courseId));

        // 1. Prevent Duplicate Registrations
        Optional<Registration> existingReg = registrationRepository.findByStudentAndCourse(student, course);
        if (existingReg.isPresent()) {
            RegistrationStatus status = existingReg.get().getStatus();
            if (status == RegistrationStatus.ENROLLED) {
                throw new DuplicateRegistrationException("Student is already enrolled in " + course.getCourseCode());
            }
            if (status == RegistrationStatus.WAITLISTED) {
                throw new DuplicateRegistrationException("Student is already on the waiting list for " + course.getCourseCode());
            }
        }

        // 2. Prerequisite Check using PrerequisiteGraph
        PrerequisiteGraph graph = courseService.getPrerequisiteGraph();
        List<Registration> studentHistory = registrationRepository.findByStudentId(studentId);
        Set<String> completedOrEnrolledCodes = new HashSet<>();
        for (Registration reg : studentHistory) {
            if (reg.getStatus() == RegistrationStatus.ENROLLED || reg.getStatus() == RegistrationStatus.COMPLETED) {
                completedOrEnrolledCodes.add(reg.getCourse().getCourseCode());
            }
        }

        if (!graph.arePrerequisitesMet(course.getCourseCode(), completedOrEnrolledCodes)) {
            Set<String> missing = graph.getMissingPrerequisites(course.getCourseCode(), completedOrEnrolledCodes);
            throw new PrerequisiteNotMetException(
                    "Prerequisite requirement not met for " + course.getCourseCode() + ". Missing: " + missing,
                    missing
            );
        }

        // 3. Concurrency-Safe Seat Allocation
        int allocated = courseRepository.allocateSeatAtomic(course.getId());

        if (allocated > 0) {
            // Seat was secured atomically!
            Registration reg = existingReg.orElseGet(() -> new Registration(student, course, RegistrationStatus.ENROLLED));
            reg.setStatus(RegistrationStatus.ENROLLED);
            reg.setRegisteredAt(LocalDateTime.now());
            Registration saved = registrationRepository.save(reg);

            courseService.refreshCaches();

            notificationService.createNotification(
                    student,
                    "Enrolled in " + course.getCourseCode(),
                    "You have successfully enrolled in " + course.getCourseCode() + " - " + course.getTitle() + " (" + course.getCredits() + " credits).",
                    "ENROLLMENT"
            );

            return new RegistrationResponse(
                    saved.getId(),
                    student.getId(),
                    student.getStudentId(),
                    course.getId(),
                    course.getCourseCode(),
                    course.getTitle(),
                    RegistrationStatus.ENROLLED,
                    null,
                    saved.getRegisteredAt(),
                    "Successfully enrolled in course " + course.getCourseCode()
            );
        } else {
            // Course is at capacity -> Place in FIFO Waiting List (DSA Component 3)
            int nextPosition = waitingListRepository.getMaxQueuePosition(course.getId()) + 1;

            WaitingListEntry waitEntry = waitingListRepository.findByCourseAndStudent(course, student)
                    .orElseGet(() -> new WaitingListEntry(course, student, nextPosition));
            waitEntry.setQueuePosition(nextPosition);
            waitingListRepository.save(waitEntry);

            Registration reg = existingReg.orElseGet(() -> new Registration(student, course, RegistrationStatus.WAITLISTED));
            reg.setStatus(RegistrationStatus.WAITLISTED);
            reg.setRegisteredAt(LocalDateTime.now());
            Registration saved = registrationRepository.save(reg);

            notificationService.createNotification(
                    student,
                    "Waitlisted for " + course.getCourseCode(),
                    "Course " + course.getCourseCode() + " is full. You have been placed in the waiting list at position #" + nextPosition + ".",
                    "WAITLIST"
            );

            return new RegistrationResponse(
                    saved.getId(),
                    student.getId(),
                    student.getStudentId(),
                    course.getId(),
                    course.getCourseCode(),
                    course.getTitle(),
                    RegistrationStatus.WAITLISTED,
                    nextPosition,
                    saved.getRegisteredAt(),
                    "Course is full. You have been added to the waiting list at position #" + nextPosition
            );
        }
    }

    /**
     * Cancels an enrolled or waitlisted course registration.
     * When an enrolled student cancels:
     * - Head of the FIFO Waiting List is automatically dequeued and promoted to ENROLLED.
     * - If no one is waiting, the seat is released back to the course.
     */
    @Transactional
    public RegistrationResponse cancelRegistration(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + courseId));

        Registration registration = registrationRepository.findByStudentAndCourse(student, course)
                .orElseThrow(() -> new ResourceNotFoundException("No active registration found for " + course.getCourseCode()));

        RegistrationStatus originalStatus = registration.getStatus();
        if (originalStatus == RegistrationStatus.CANCELLED) {
            throw new IllegalArgumentException("Registration is already cancelled");
        }

        registration.setStatus(RegistrationStatus.CANCELLED);
        registrationRepository.save(registration);

        if (originalStatus == RegistrationStatus.ENROLLED) {
            // Check FIFO Waiting List using CustomQueue (DSA Component 3)
            List<WaitingListEntry> waitlist = waitingListRepository.findByCourseIdOrderByQueuePositionAsc(course.getId());
            CustomQueue<WaitingListEntry> queue = new CustomQueue<>();
            for (WaitingListEntry entry : waitlist) {
                queue.enqueue(entry);
            }

            if (!queue.isEmpty()) {
                // Dequeue the first student in line and promote them!
                WaitingListEntry nextStudentEntry = queue.dequeue();
                Student promotedStudent = nextStudentEntry.getStudent();

                Registration nextReg = registrationRepository.findByStudentAndCourse(promotedStudent, course)
                        .orElse(null);
                if (nextReg != null) {
                    nextReg.setStatus(RegistrationStatus.ENROLLED);
                    registrationRepository.save(nextReg);
                    notificationService.createNotification(
                            promotedStudent,
                            "Waitlist Promoted: " + course.getCourseCode(),
                            "A seat opened up and you were automatically promoted to ENROLLED in " + course.getCourseCode() + " - " + course.getTitle() + "!",
                            "ENROLLMENT"
                    );
                }

                waitingListRepository.delete(nextStudentEntry);

                // Shift remaining queue positions
                int newPos = 1;
                while (!queue.isEmpty()) {
                    WaitingListEntry remaining = queue.dequeue();
                    remaining.setQueuePosition(newPos++);
                    waitingListRepository.save(remaining);
                }
            } else {
                // No students in waiting list -> release the seat
                courseRepository.releaseSeatAtomic(course.getId());
            }
        } else if (originalStatus == RegistrationStatus.WAITLISTED) {
            // Remove from waiting list and re-order remaining
            waitingListRepository.findByCourseAndStudent(course, student).ifPresent(entry -> {
                int removedPos = entry.getQueuePosition();
                waitingListRepository.delete(entry);

                List<WaitingListEntry> remaining = waitingListRepository.findByCourseIdOrderByQueuePositionAsc(course.getId());
                for (WaitingListEntry r : remaining) {
                    if (r.getQueuePosition() > removedPos) {
                        r.setQueuePosition(r.getQueuePosition() - 1);
                        waitingListRepository.save(r);
                    }
                }
            });
        }

        courseService.refreshCaches();

        notificationService.createNotification(
                student,
                "Registration Dropped: " + course.getCourseCode(),
                "You have dropped your registration for " + course.getCourseCode() + " - " + course.getTitle() + ".",
                "DROP"
        );

        return new RegistrationResponse(
                registration.getId(),
                student.getId(),
                student.getStudentId(),
                course.getId(),
                course.getCourseCode(),
                course.getTitle(),
                RegistrationStatus.CANCELLED,
                null,
                registration.getRegisteredAt(),
                "Successfully cancelled registration for " + course.getCourseCode()
        );
    }

    /**
     * Retrieves all registrations for a student.
     * Uses CustomLinkedList (DSA Component 2) for dynamic list manipulation and sequential ordering.
     */
    @Transactional(readOnly = true)
    public List<RegistrationResponse> getStudentRegistrations(Long studentId) {
        List<Registration> regs = registrationRepository.findByStudentId(studentId);

        // DSA Component 2: Populate CustomLinkedList for student course list
        CustomLinkedList<RegistrationResponse> courseList = new CustomLinkedList<>();

        for (Registration r : regs) {
            Integer queuePos = null;
            if (r.getStatus() == RegistrationStatus.WAITLISTED) {
                queuePos = waitingListRepository.findByCourseAndStudent(r.getCourse(), r.getStudent())
                        .map(WaitingListEntry::getQueuePosition)
                        .orElse(null);
            }

            courseList.add(new RegistrationResponse(
                    r.getId(),
                    r.getStudent().getId(),
                    r.getStudent().getStudentId(),
                    r.getCourse().getId(),
                    r.getCourse().getCourseCode(),
                    r.getCourse().getTitle(),
                    r.getStatus(),
                    queuePos,
                    r.getRegisteredAt(),
                    r.getStatus() == RegistrationStatus.ENROLLED ? "Enrolled" :
                            (r.getStatus() == RegistrationStatus.WAITLISTED ? "Waitlisted #" + queuePos : "Cancelled")
            ));
        }

        return courseList.toList();
    }
}
