package com.schoolmanagement.service;

import com.schoolmanagement.dao.StudentDAO;
import com.schoolmanagement.model.Student;
import com.schoolmanagement.model.enums.StudentStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class StudentService {

    // Fields
    private final StudentDAO studentDAO;


    // Constructor
    public StudentService(Connection connection) {
        this.studentDAO = new StudentDAO(connection);
    }


    // Create Student Profile
    public Student createStudent(Student student) throws SQLException {

        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }

        if (studentDAO.findByUserId(student.getUserId()).isPresent()) {
            throw new IllegalStateException(
                    "A student profile already exists for user ID: "
                            + student.getUserId());
        }

        Integer generatedId = studentDAO.insert(student);

        return new Student(
                generatedId,
                student.getUserId(),
                student.getDateOfBirth(),
                student.getGradeLevel(),
                student.getGuardianPhone(),
                student.getStudentStatus(),
                student.getEnrolledAt()
        );
    }


    // Get By ID
    public Student getStudentById(Integer studentId) throws SQLException {

        return studentDAO.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Student not found with ID: " + studentId));
    }


    // Get By User ID
    public Optional<Student> findByUserId(Integer userId) throws SQLException {
        return studentDAO.findByUserId(userId);
    }


    // Get All Students
    public List<Student> getAllStudents() throws SQLException {
        return studentDAO.findAll();
    }


    // Filter & Sort via Stream API
    public List<Student> getStudentsByGradeLevel(String gradeLevel) throws SQLException {

        if (gradeLevel == null || gradeLevel.isBlank()) {
            throw new IllegalArgumentException("Grade level cannot be empty.");
        }

        String normalizedGrade = gradeLevel.trim();

        return studentDAO.findAll()
                .stream()
                .filter(student -> student.getGradeLevel()
                        .equalsIgnoreCase(normalizedGrade))
                .sorted(Comparator.comparing(Student::getStudentId))
                .collect(Collectors.toList());
    }

    public List<Student> getStudentsByStatus(StudentStatus status) throws SQLException {

        if (status == null) {
            throw new IllegalArgumentException("Student status cannot be null.");
        }

        return studentDAO.findAll()
                .stream()
                .filter(student -> student.getStudentStatus() == status)
                .sorted(Comparator.comparing(Student::getStudentId))
                .collect(Collectors.toList());
    }

    public List<Student> getActiveStudents() throws SQLException {

        return studentDAO.findAll()
                .stream()
                .filter(Student::isActive)
                .sorted(Comparator.comparing(Student::getGradeLevel)
                        .thenComparing(Student::getStudentId))
                .collect(Collectors.toList());
    }


    // Update Student
    public boolean updateStudent(Student student) throws SQLException {

        if (student == null || student.getStudentId() == null) {
            throw new IllegalArgumentException("Invalid student.");
        }

        getStudentById(student.getStudentId());
        return studentDAO.update(student);
    }


    // Change Student Status
    public boolean changeStudentStatus(Integer studentId,
                                       StudentStatus newStatus) throws SQLException {

        if (newStatus == null) {
            throw new IllegalArgumentException("Student status cannot be null.");
        }

        Student existingStudent = getStudentById(studentId);

        if (existingStudent.getStudentStatus() == newStatus) {
            return false;
        }

        return studentDAO.updateStatus(studentId, newStatus);
    }


    // Delete Student
    public boolean deleteStudent(Integer studentId) throws SQLException {

        getStudentById(studentId);
        return studentDAO.delete(studentId);
    }
}