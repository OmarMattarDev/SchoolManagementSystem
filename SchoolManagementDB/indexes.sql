USE SchoolManagementDB;

-- Users Indexes
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_status ON users(account_status);

-- Students Indexes
CREATE INDEX idx_students_grade_level ON students(grade_level);
CREATE INDEX idx_students_status ON students(student_status);

-- Teachers Indexes
CREATE INDEX idx_teachers_specialization ON teachers(specialization);
CREATE INDEX idx_teachers_status ON teachers(teacher_status);

-- Classrooms Indexes
CREATE INDEX idx_classrooms_academic_year ON classrooms(academic_year);

-- Enrollments Indexes
CREATE INDEX idx_enrollments_classroom ON enrollments(classroom_id);
CREATE INDEX idx_enrollments_status ON enrollments(enrollment_status);

-- Grades Indexes
CREATE INDEX idx_grades_student ON grades(student_id);
CREATE INDEX idx_grades_subject ON grades(subject_id);

-- Attendance Indexes
CREATE INDEX idx_attendance_date ON attendance(attendance_date);
CREATE INDEX idx_attendance_classroom_date ON attendance(classroom_id, attendance_date);