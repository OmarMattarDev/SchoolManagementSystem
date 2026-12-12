USE SchoolManagementDB;

-- 1. Users Table
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    role ENUM('ADMIN', 'TEACHER', 'STUDENT') NOT NULL,
    account_status ENUM('ACTIVE', 'SUSPENDED', 'CLOSED') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Students Table
CREATE TABLE students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    date_of_birth DATE NOT NULL,
    grade_level VARCHAR(30) NOT NULL,
    guardian_phone VARCHAR(20) NOT NULL,
    student_status ENUM('ACTIVE', 'GRADUATED', 'SUSPENDED', 'WITHDRAWN') NOT NULL DEFAULT 'ACTIVE',
    enrolled_at DATE NOT NULL DEFAULT (CURRENT_DATE),
    CONSTRAINT fk_students_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- 3. Teachers Table
CREATE TABLE teachers (
    teacher_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    specialization VARCHAR(100) NOT NULL,
    salary DECIMAL(10, 2) NOT NULL,
    hire_date DATE NOT NULL,
    teacher_status ENUM('ACTIVE', 'ON_LEAVE', 'RESIGNED') NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT chk_teacher_salary CHECK (salary >= 0),
    CONSTRAINT fk_teachers_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- 4. Subjects Table
CREATE TABLE subjects (
    subject_id INT AUTO_INCREMENT PRIMARY KEY,
    subject_code VARCHAR(20) NOT NULL UNIQUE,
    subject_name VARCHAR(100) NOT NULL UNIQUE,
    max_score DECIMAL(5, 2) NOT NULL DEFAULT 100.00,
    description VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_subject_max_score CHECK (max_score > 0)
);

-- 5. Classrooms Table
CREATE TABLE classrooms (
    classroom_id INT AUTO_INCREMENT PRIMARY KEY,
    classroom_name VARCHAR(50) NOT NULL,
    academic_year VARCHAR(20) NOT NULL,
    capacity INT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_classroom_capacity CHECK (capacity > 0),
    CONSTRAINT uq_classroom_year UNIQUE (classroom_name, academic_year)
);

-- 6. Teacher Subjects (Many-to-Many: Teacher + Subject + Classroom)
CREATE TABLE teacher_subjects (
    teacher_id INT NOT NULL,
    subject_id INT NOT NULL,
    classroom_id INT NOT NULL,
    PRIMARY KEY (teacher_id, subject_id, classroom_id),
    CONSTRAINT fk_ts_teacher
        FOREIGN KEY (teacher_id) REFERENCES teachers(teacher_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_ts_subject
        FOREIGN KEY (subject_id) REFERENCES subjects(subject_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_ts_classroom
        FOREIGN KEY (classroom_id) REFERENCES classrooms(classroom_id)
        ON DELETE CASCADE
);

-- 7. Enrollments Table (Student enrollment in a Classroom)
CREATE TABLE enrollments (
    enrollment_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    classroom_id INT NOT NULL,
    enrollment_date DATE NOT NULL DEFAULT (CURRENT_DATE),
    enrollment_status ENUM('ACTIVE', 'COMPLETED', 'DROPPED') NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uq_student_classroom UNIQUE (student_id, classroom_id),
    CONSTRAINT fk_enrollments_student
        FOREIGN KEY (student_id) REFERENCES students(student_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_enrollments_classroom
        FOREIGN KEY (classroom_id) REFERENCES classrooms(classroom_id)
        ON DELETE CASCADE
);

-- 8. Grades Table
CREATE TABLE grades (
    grade_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    subject_id INT NOT NULL,
    exam_type ENUM('MIDTERM', 'FINAL', 'ASSIGNMENT', 'QUIZ') NOT NULL,
    score DECIMAL(5, 2) NOT NULL,
    remarks VARCHAR(255),
    recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_grade_score CHECK (score >= 0),
    CONSTRAINT uq_student_subject_exam UNIQUE (student_id, subject_id, exam_type),
    CONSTRAINT fk_grades_student
        FOREIGN KEY (student_id) REFERENCES students(student_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_grades_subject
        FOREIGN KEY (subject_id) REFERENCES subjects(subject_id)
        ON DELETE CASCADE
);

-- 9. Attendance Table
CREATE TABLE attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    classroom_id INT NOT NULL,
    attendance_date DATE NOT NULL,
    attendance_status ENUM('PRESENT', 'ABSENT', 'LATE', 'EXCUSED') NOT NULL,
    notes VARCHAR(255),
    CONSTRAINT uq_student_classroom_date UNIQUE (student_id, classroom_id, attendance_date),
    CONSTRAINT fk_attendance_student
        FOREIGN KEY (student_id) REFERENCES students(student_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_attendance_classroom
        FOREIGN KEY (classroom_id) REFERENCES classrooms(classroom_id)
        ON DELETE CASCADE
);