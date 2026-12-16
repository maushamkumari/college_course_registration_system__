# CourseCraft — College Course Registration System

A full-stack College Course Registration System (**Midnight Academic Pro**) built with **Java / Spring Boot 4**, **Spring Data JPA / Hibernate**, **MySQL / H2**, and an interactive **HTML5 / CSS3 / JavaScript** frontend.

---

## Tech Stack

- **Frontend**: HTML5, CSS3 (`Midnight Academic Pro` dark theme in `src/main/resources/static/css/style.css`), Vanilla ES6+ JavaScript (`src/main/resources/static/js/api.js`)
- **Backend**: Java 17+, Spring Boot 4.1.1 (Web MVC, Spring Data JPA, Spring Security BCrypt, Bean Validation)
- **Database**: MySQL 8+ (via environment variables) or H2 In-Memory Database (default `h2` profile)
- **Build Tool**: Maven Wrapper (`mvnw` / `mvnw.cmd`)
- **Custom DSA Modules** (`src/main/java/com/college/courseregistration/dsa/`):
  - `CustomHashMap` — $O(1)$ course lookup by course code
  - `CustomLinkedList` — sequential student course list operations
  - `CustomQueue` — FIFO waiting list queue with automatic promotion on drops
  - `PrerequisiteGraph` — directed prerequisite graph validation (BFS/DFS & topological sort)

---

## Quick Start (Default H2 Mode)

1. Build and run tests:
   ```powershell
   .\mvnw.cmd package
   ```
2. Start the application:
   ```powershell
   java -jar target\course-registration-0.0.1-SNAPSHOT.jar
   ```
3. Open your browser at:
   - **Application**: `http://localhost:8080`
   - **H2 Console** (H2 profile only): `http://localhost:8080/h2-console`

---

## Running with MySQL

1. Copy `.env.example` values and set your MySQL environment variables in PowerShell:
   ```powershell
   $env:SPRING_PROFILES_ACTIVE = "mysql"
   $env:DB_URL = "jdbc:mysql://localhost:3306/college_registration_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "your_mysql_password"
   ```
2. Run the application:
   ```powershell
   java -jar target\course-registration-0.0.1-SNAPSHOT.jar
   ```

---

## Pre-Seeded Demo Accounts

| Role | Identifier | Password | Portal |
| :--- | :--- | :--- | :--- |
| **Student** (Mausham Kumari) | `STU1001` / `mausham@college.edu` | `password123` | `dashboard.html` |
| **Student** (Aarav Sharma) | `STU1002` / `aarav@college.edu` | `password123` | `dashboard.html` |
| **Student** (Priya Patel) | `STU1003` / `priya@college.edu` | `password123` | `dashboard.html` |
| **Administrator** | `ADMIN001` / `admin@college.edu` | `admin123` | `admin.html` |

---

## Key Pages

- `/` (`index.html`) — Public landing page & live course preview
- `/login.html` — Student Login, Admin Login & Student Registration
- `/dashboard.html` — Student Dashboard (stats, deadlines, activity, schedule preview)
- `/courses.html` — Course Catalogue & Registration Planner Workbench
- `/my-courses.html` — Enrolled Schedule & Waiting-List Standings
- `/timetable.html` — Monday–Saturday Weekly Timetable & Academic Calendar
- `/notifications.html` — Enrollment & Waitlist Notification Center
- `/profile.html` — Student Profile & Password Settings
- `/admin.html` — Administrator Operations Console

---

## Deploying Full-Stack with Docker (Render / Railway)

A multi-stage [`Dockerfile`](Dockerfile) is included so the Spring Boot backend and frontend (`src/main/resources/static/`) deploy together as a single service:

1. Push your repository to GitHub.
2. On **Render** (or **Railway**), create a **New Web Service** connected to your GitHub repo and select **Docker** as the runtime.
3. Optional environment variables:
   - `SPRING_PROFILES_ACTIVE=h2` (default, runs immediately with pre-seeded demo data)
   - Or `SPRING_PROFILES_ACTIVE=mysql`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` for an external MySQL database.
