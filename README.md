# 🏫 School Management System

A Java-based School Management System built using **Object-Oriented Programming (OOP), Java Collections, Lambda Expressions, Stream API, MySQL, and JDBC**.

The project simulates the core backend operations of a school management platform, including user and role management, student and teacher profiles, classroom and subject scheduling, enrollments, grade tracking, attendance recording, and transactional multi-step workflows.

---

## ✨ Features

### 👤 User Management
- Register and manage system accounts with strict input validation.
- Retrieve users by ID, username, or email.
- Manage account statuses: `ACTIVE`, `SUSPENDED`, and `CLOSED`.
- Manage user roles: `ADMIN`, `TEACHER`, and `STUDENT`.
- Filter and sort users by role, status, and username.

### 🎓 Student Management
- Create and manage student profiles linked to user accounts.
- Track grade level, date of birth, guardian contact phone, and enrollment date.
- Manage student statuses: `ACTIVE`, `GRADUATED`, `SUSPENDED`, and `WITHDRAWN`.
- Filter and sort students by grade level and status.

### 👨‍🏫 Teacher Management
- Create and manage teacher profiles linked to user accounts.
- Track specialization, salary (`BigDecimal`), and hire date.
- Manage teacher statuses: `ACTIVE`, `ON_LEAVE`, and `RESIGNED`.
- Filter and sort teachers by specialization and salary.

### 📚 Subject & Classroom Management
- Create, update, activate/deactivate, and delete academic subjects with unique subject codes and maximum scores.
- Create and manage classrooms by name, academic year, and maximum capacity.
- Assign teachers to teach specific subjects in specific classrooms (`teacher_subjects`).

### 📝 Enrollment Management
- Enroll active students into active classrooms while enforcing classroom capacity limits and preventing duplicate enrollments.
- Manage enrollment statuses: `ACTIVE`, `COMPLETED`, and `DROPPED`.
- Retrieve students by classroom and classrooms by student.

### 🎯 Grade Management
- Record, update, and delete student grades by subject and exam type (`MIDTERM`, `FINAL`, `ASSIGNMENT`, `QUIZ`).
- Validate scores against subject maximum limits (`0` to `maxScore`).
- Calculate student averages, subject averages, and identify top-performing students.

### 📅 Attendance Management
- Record and update daily student attendance per classroom (`PRESENT`, `ABSENT`, `LATE`, `EXCUSED`).
- Prevent duplicate attendance entries for the same student, classroom, and date.
- Calculate student attendance rates and filter absences.

### 🔄 Transactional Workflows
- **Onboarding Workflow:** Register a `User` account and create the linked `Student` or `Teacher` profile in a single atomic transaction.
- **Enrollment Workflow:** Verify active student status, active classroom status, and available seat capacity before enrolling a student atomically.
- **Teaching Assignment Workflow:** Assign or atomically replace subject-teacher assignments for a classroom with automatic rollback on failure.

### 📊 Reports
- **User & Staff Report:** Total users, counts by role and account status, active teachers count, and average teacher salary.
- **Student & Enrollment Report:** Total students by status, active enrollments per classroom, and classroom occupancy rates.
- **Academic Performance Report:** Overall and per-subject average scores, pass/fail counts, and top-scoring student rankings.
- **Attendance Report:** Total attendance records, counts by status (`PRESENT`, `ABSENT`, `LATE`, `EXCUSED`), and overall attendance rate percentage.

---

## 🧱 Project Architecture

The project follows a clean layered architecture to separate responsibilities, isolate database logic, and keep business rules maintainable.

| Package | Responsibility |
|---|---|
| `application` | Application entry point and end-to-end execution demo |
| `config` | Database connection setup and external property loading |
| `model` | Encapsulated domain entities, validation rules, and enums |
| `dao` | Data Access Objects executing parameterized JDBC queries |
| `service` | Single-entity business rules, validations, and service transactions |
| `workflow` | Multi-service coordination and atomic cross-table transactions |
| `report` | Analytical summaries and aggregated statistics |

### 📁 Project Structure

~~~text
SchoolManagementSystem/
│
├── SchoolManagementDB/
│   ├── database_setup.sql
│   ├── tables.sql
│   ├── basic_queries.sql
│   └── indexes.sql
│
├── src/
│   ├── config/
│   │   └── database.properties.example
│   │
│   └── com/
│       └── schoolmanagement/
│           ├── application/
│           │   └── Main.java
│           │
│           ├── config/
│           │   └── DatabaseConnection.java
│           │
│           ├── model/
│           │   ├── enums/
│           │   │   ├── AccountStatus.java
│           │   │   ├── AttendanceStatus.java
│           │   │   ├── EnrollmentStatus.java
│           │   │   ├── ExamType.java
│           │   │   ├── StudentStatus.java
│           │   │   ├── TeacherStatus.java
│           │   │   └── UserRole.java
│           │   ├── Attendance.java
│           │   ├── Classroom.java
│           │   ├── Enrollment.java
│           │   ├── Grade.java
│           │   ├── Student.java
│           │   ├── Subject.java
│           │   ├── Teacher.java
│           │   ├── TeacherSubject.java
│           │   └── User.java
│           │
│           ├── dao/
│           │   ├── AttendanceDAO.java
│           │   ├── ClassroomDAO.java
│           │   ├── EnrollmentDAO.java
│           │   ├── GradeDAO.java
│           │   ├── StudentDAO.java
│           │   ├── SubjectDAO.java
│           │   ├── TeacherDAO.java
│           │   ├── TeacherSubjectDAO.java
│           │   └── UserDAO.java
│           │
│           ├── service/
│           │   ├── AttendanceService.java
│           │   ├── ClassroomService.java
│           │   ├── EnrollmentService.java
│           │   ├── GradeService.java
│           │   ├── StudentService.java
│           │   ├── SubjectService.java
│           │   ├── TeacherService.java
│           │   ├── TeacherSubjectService.java
│           │   └── UserService.java
│           │
│           ├── workflow/
│           │   ├── EnrollmentWorkflow.java
│           │   ├── OnboardingWorkflow.java
│           │   ├── TeachingAssignmentWorkflow.java
│           │   └── WorkflowTransaction.java
│           │
│           └── report/
│               ├── AcademicPerformanceReport.java
│               ├── AttendanceReport.java
│               ├── StudentEnrollmentReport.java
│               └── UserStaffReport.java
│
├── .gitignore
└── README.md
~~~

---

## 🗄️ Database Design

The project uses **MySQL** with a database named `SchoolManagementDB`.

It contains 9 relational tables:

| Table | Description |
|---|---|
| `users` | Stores login credentials, personal info, roles, and account statuses |
| `students` | Stores student-specific academic and guardian details |
| `teachers` | Stores teacher specialization, salary, and employment status |
| `subjects` | Stores academic subjects, unique codes, and maximum scores |
| `classrooms` | Stores classroom sections, academic years, and seat capacities |
| `teacher_subjects` | Junction table linking teachers, subjects, and classrooms |
| `enrollments` | Tracks student enrollments in classrooms |
| `grades` | Stores student exam and assignment scores per subject |
| `attendance` | Tracks daily student attendance records per classroom |

The SQL scripts are located in the `SchoolManagementDB` directory.

---

## 🛠️ Technologies Used

- **Java** – Core programming language (`java.time`, `BigDecimal`, functional interfaces).
- **Object-Oriented Programming (OOP)** – Encapsulation, defensive domain validation, and separation of concerns.
- **Java Collections Framework** – Managing and structuring domain objects.
- **Lambda Expressions & Stream API** – Filtering, sorting, grouping, and aggregating data.
- **MySQL** – Relational database management system.
- **JDBC** – Connecting Java applications to MySQL with manual transaction control (`commit` / `rollback`).
- **PreparedStatement** – Executing safe, parameterized SQL queries.
- **Git & GitHub** – Version control and branch-based refactoring workflow.
- **IntelliJ IDEA** – Development environment.

---

## ⚙️ Setup and Installation

### 1. Clone the Repository

~~~bash
git clone -b jdbc-rebuild https://github.com/OmarMattarDev/SchoolManagementSystem.git
~~~

### 2. Create the Database

Open MySQL and execute the SQL scripts in this order:

1. `database_setup.sql`
2. `tables.sql`
3. `indexes.sql`

The `basic_queries.sql` file contains example SQL queries for reference.

### 3. Configure Database Connection

Inside `src/config/`, create a local file named:

~~~text
database.properties
~~~

Add your own database credentials:

~~~properties
db.url=jdbc:mysql://localhost:3306/SchoolManagementDB
db.username=YOUR_USERNAME
db.password=YOUR_PASSWORD
~~~

The repository includes `database.properties.example` as a configuration template.

**Important:** Never commit your actual database credentials to GitHub (`.gitignore` excludes `database.properties`).

### 4. Add MySQL Connector/J

Download **MySQL Connector/J** and add the JAR file to the project libraries in IntelliJ IDEA.

### 5. Run the Application

Open the project in IntelliJ IDEA and run:

~~~text
com.schoolmanagement.application.Main
~~~

The `Main` class executes a comprehensive demonstration of the application's workflows, services, and reports using sample data.

> ⚠️ The demo inserts records with predefined unique values. Run it against a fresh, empty database. Running it again without cleaning the sample data may cause duplicate-entry errors.

---

## 📚 What This Project Demonstrates

This project applies backend Java engineering principles in a practical application connected to a relational database:

- Designing and organizing a clean, multi-layered Java application (`model`, `dao`, `service`, `workflow`, `report`).
- Enforcing defensive programming and domain invariants inside model entities.
- Working with Java Collections, Lambda Expressions, and Stream API pipelines.
- Designing normalized relational database schemas with foreign keys, constraints, and indexes.
- Implementing full CRUD operations using JDBC, `PreparedStatement`, and `ResultSet`.
- Managing atomic multi-step database transactions with commit and rollback handling.
- Securing sensitive database configuration using externalized `.properties` files.

---

## 👨‍💻 Author

**Omar Mattar**

Java Backend Development Learner