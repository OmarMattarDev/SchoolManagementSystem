USE SchoolManagementDB;

-- 1. Retrieve all active students with their user account details
SELECT s.student_id, u.username, u.first_name, u.last_name, u.email,
       s.grade_level, s.guardian_phone, s.student_status
FROM students s
JOIN users u ON s.user_id = u.user_id
WHERE s.student_status = 'ACTIVE'
ORDER BY u.first_name, u.last_name;

-- 2. Retrieve all active teachers with their specialization and salary
SELECT t.teacher_id, u.first_name, u.last_name, u.email,
       t.specialization, t.salary, t.hire_date
FROM teachers t
JOIN users u ON t.user_id = u.user_id
WHERE t.teacher_status = 'ACTIVE'
ORDER BY t.salary DESC;

-- 3. List subjects and assigned teachers per classroom
SELECT c.classroom_name, c.academic_year,
       sub.subject_code, sub.subject_name,
       CONCAT(u.first_name, ' ', u.last_name) AS teacher_name
FROM teacher_subjects ts
JOIN classrooms c ON ts.classroom_id = c.classroom_id
JOIN subjects sub ON ts.subject_id = sub.subject_id
JOIN teachers t ON ts.teacher_id = t.teacher_id
JOIN users u ON t.user_id = u.user_id
ORDER BY c.classroom_name, sub.subject_name;

-- 4. Count enrolled active students per classroom
SELECT c.classroom_id, c.classroom_name, c.academic_year, c.capacity,
       COUNT(e.enrollment_id) AS enrolled_students
FROM classrooms c
LEFT JOIN enrollments e
    ON c.classroom_id = e.classroom_id AND e.enrollment_status = 'ACTIVE'
GROUP BY c.classroom_id, c.classroom_name, c.academic_year, c.capacity;

-- 5. Calculate average grade per subject
SELECT sub.subject_code, sub.subject_name,
       ROUND(AVG(g.score), 2) AS average_score,
       COUNT(g.grade_id) AS total_records
FROM subjects sub
LEFT JOIN grades g ON sub.subject_id = g.subject_id
GROUP BY sub.subject_id, sub.subject_code, sub.subject_name
ORDER BY average_score DESC;

-- 6. Attendance summary per student
SELECT s.student_id, CONCAT(u.first_name, ' ', u.last_name) AS student_name,
       COUNT(a.attendance_id) AS total_days,
       SUM(CASE WHEN a.attendance_status = 'PRESENT' THEN 1 ELSE 0 END) AS present_days,
       SUM(CASE WHEN a.attendance_status = 'ABSENT' THEN 1 ELSE 0 END) AS absent_days
FROM students s
JOIN users u ON s.user_id = u.user_id
LEFT JOIN attendance a ON s.student_id = a.student_id
GROUP BY s.student_id, student_name;