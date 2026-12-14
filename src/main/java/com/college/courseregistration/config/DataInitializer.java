package com.college.courseregistration.config;

import com.college.courseregistration.dto.CourseCreateRequest;
import com.college.courseregistration.dto.StudentRegisterRequest;
import com.college.courseregistration.entity.Student;
import com.college.courseregistration.repository.CourseRepository;
import com.college.courseregistration.repository.StudentRepository;
import com.college.courseregistration.service.AuthService;
import com.college.courseregistration.service.CourseService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final CourseService courseService;
    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            CourseRepository courseRepository,
            StudentRepository studentRepository,
            CourseService courseService,
            AuthService authService,
            PasswordEncoder passwordEncoder) {
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
        this.courseService = courseService;
        this.authService = authService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (courseRepository.count() == 0) {
            seedCourses();
        }
        seedStudentsAndAdmin();
    }

    private void seedCourses() {
        LocalDateTime defaultDeadline = LocalDateTime.now().plusMonths(2);

        // Foundation courses (no prerequisites)
        courseService.createCourse(new CourseCreateRequest(
                "CS101",
                "Introduction to Computer Science",
                "Fundamental programming concepts, loops, methods, OOP paradigms, and problem solving in Java.",
                3,
                30,
                "Dr. Alan Turing",
                "Mon/Wed 09:00 AM - 10:30 AM",
                "Computer Science",
                "Foundation",
                "Unit 1: Primitive Types & Variables\nUnit 2: Control Flow & Loops\nUnit 3: Object-Oriented Principles\nUnit 4: Memory & Recursion",
                1,
                defaultDeadline,
                Collections.emptyList()
        ));

        courseService.createCourse(new CourseCreateRequest(
                "MATH101",
                "Calculus & Discrete Mathematics",
                "Limits, derivatives, propositional logic, mathematical induction, set theory, and graph basics.",
                4,
                35,
                "Dr. Ada Lovelace",
                "Tue/Thu 10:30 AM - 12:00 PM",
                "Mathematics",
                "Foundation",
                "Unit 1: Differential Calculus\nUnit 2: Integral Techniques\nUnit 3: Propositional Logic\nUnit 4: Combinatorics & Induction",
                1,
                defaultDeadline,
                Collections.emptyList()
        ));

        courseService.createCourse(new CourseCreateRequest(
                "ENG101",
                "Technical Communication & Writing",
                "Technical reports, peer reviews, technical presentations, and documentation standards for engineers.",
                2,
                40,
                "Prof. George Orwell",
                "Fri 02:00 PM - 04:00 PM",
                "Humanities",
                "Elective",
                "Unit 1: Clarity in Engineering Writing\nUnit 2: Whitepaper & Architecture Docs\nUnit 3: Public Speaking & Pitching",
                1,
                defaultDeadline,
                Collections.emptyList()
        ));

        // Intermediate course (requires CS101)
        courseService.createCourse(new CourseCreateRequest(
                "CS201",
                "Data Structures & Algorithms",
                "Abstract data types, dynamic arrays, linked lists, stacks, queues, trees, hashing, and graphs.",
                4,
                25,
                "Dr. Donald Knuth",
                "Mon/Wed/Fri 11:00 AM - 12:30 PM",
                "Computer Science",
                "Core",
                "Unit 1: Asymptotic Complexity & Dynamic Arrays\nUnit 2: Linked Lists & Queues\nUnit 3: Balanced Binary Search Trees\nUnit 4: Graph Traversals (DFS/BFS)",
                2,
                defaultDeadline,
                List.of("CS101")
        ));

        // Advanced courses
        courseService.createCourse(new CourseCreateRequest(
                "CS305",
                "Database Management Systems",
                "Relational model, SQL schema design, B-Trees, normalization, ACID transactions, and query plans.",
                3,
                25,
                "Dr. Edgar Codd",
                "Tue/Thu 01:00 PM - 02:30 PM",
                "Computer Science",
                "Core",
                "Unit 1: Relational Algebra & ER Modeling\nUnit 2: Advanced SQL & Indexing\nUnit 3: Normalization & Normal Forms\nUnit 4: Concurrency & Lock Protocols",
                3,
                defaultDeadline,
                List.of("CS201")
        ));

        courseService.createCourse(new CourseCreateRequest(
                "CS301",
                "Design & Analysis of Algorithms",
                "Advanced algorithm design: divide and conquer, greedy heuristics, dynamic programming, and NP-completeness.",
                4,
                20,
                "Dr. Robert Tarjan",
                "Mon/Wed 02:30 PM - 04:00 PM",
                "Computer Science",
                "Core",
                "Unit 1: Divide-and-Conquer & Master Theorem\nUnit 2: Greedy Strategies & Huffman Codes\nUnit 3: Dynamic Programming\nUnit 4: NP-Completeness & Reductions",
                3,
                defaultDeadline,
                List.of("CS201", "MATH101")
        ));

        // Limited capacity course (capacity 2) for waiting list demonstration
        courseService.createCourse(new CourseCreateRequest(
                "CS401",
                "Artificial Intelligence & Neural Networks",
                "Heuristic search, Markov decision processes, neural networks, backpropagation, and transformer attention.",
                4,
                2,
                "Dr. Geoffrey Hinton",
                "Tue/Thu 03:30 PM - 05:00 PM",
                "Artificial Intelligence",
                "Advanced",
                "Unit 1: Informed State-Space Search (A*)\nUnit 2: Reinforcement Learning & MDPs\nUnit 3: Deep Neural Architectures\nUnit 4: Attention & Modern LLMs",
                4,
                defaultDeadline,
                List.of("CS301")
        ));
    }

    private void seedStudentsAndAdmin() {
        // Seed Admin Account
        if (studentRepository.findByStudentId("ADMIN001").isEmpty()) {
            Student admin = new Student(
                    "ADMIN001",
                    "System Administrator",
                    "admin@college.edu",
                    passwordEncoder.encode("admin123"),
                    "Administration",
                    0,
                    "ADMIN"
            );
            studentRepository.save(admin);
        }

        // Seed Demo Students
        if (studentRepository.findByStudentId("STU1001").isEmpty()) {
            authService.registerStudent(new StudentRegisterRequest(
                    "STU1001", "Mausham Kumari", "mausham@college.edu", "password123", "Computer Science", 3
            ));
        }

        if (studentRepository.findByStudentId("STU1002").isEmpty()) {
            authService.registerStudent(new StudentRegisterRequest(
                    "STU1002", "Aarav Sharma", "aarav@college.edu", "password123", "Computer Science", 3
            ));
        }

        if (studentRepository.findByStudentId("STU1003").isEmpty()) {
            authService.registerStudent(new StudentRegisterRequest(
                    "STU1003", "Priya Patel", "priya@college.edu", "password123", "Information Technology", 3
            ));
        }
    }
}
