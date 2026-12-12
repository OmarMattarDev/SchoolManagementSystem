package com.schoolmanagement.service;

import com.schoolmanagement.dao.EnrollmentDAO;
import com.schoolmanagement.model.Enrollment;
import com.schoolmanagement.model.enums.EnrollmentStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class EnrollmentService {

    // Fields
    private final EnrollmentDAO enrollmentDAO;


    // Constructor
    public EnrollmentService(Connection connection) {
        this.enrollmentDAO = new EnrollmentDAO(connection);
    }


    // Create Enrollment (Single-Entity Validation)
    public Enrollment enrollStudent(Enrollment enrollment) throws SQLException {

        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment cannot be null.");
        }

        Optional<Enrollment> existing = enrollmentDAO.findByStudentAndClassroom(
                enrollment.getStudentId(), enrollment.getClassroomId());

        if (existing.isPresent()) {
            throw new IllegalStateException(
                    "Student ID " + enrollment.getStudentId()
                            + " already has an enrollment record in classroom ID "
                            + enrollment.getClassroomId() + ".");
        }

        Integer generatedId = enrollmentDAO.insert(enrollment);

        return new Enrollment(
                generatedId,
                enrollment.getStudentId(),
                enrollment.getClassroomId(),
                enrollment.getEnrollmentDate(),
                enrollment.getEnrollmentStatus()
        );
    }


    // Get By ID
    public Enrollment getEnrollmentById(Integer enrollmentId) throws SQLException {

        return enrollmentDAO.findById(enrollmentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Enrollment not found with ID: " + enrollmentId));
    }


    // Get By Student and Classroom
    public Optional<Enrollment> findByStudentAndClassroom(
            Integer studentId, Integer classroomId) throws SQLException {
        return enrollmentDAO.findByStudentAndClassroom(studentId, classroomId);
    }


    // Get Enrollments By Student
    public List<Enrollment> getEnrollmentsByStudent(
            Integer studentId) throws SQLException {
        return enrollmentDAO.findByStudentId(studentId);
    }


    // Get Enrollments By Classroom
    public List<Enrollment> getEnrollmentsByClassroom(
            Integer classroomId) throws SQLException {
        return enrollmentDAO.findByClassroomId(classroomId);
    }


    // Get Active Enrollments in Classroom via Stream API
    public List<Enrollment> getActiveEnrollmentsByClassroom(
            Integer classroomId) throws SQLException {

        return enrollmentDAO.findByClassroomId(classroomId)
                .stream()
                .filter(Enrollment::isActive)
                .collect(Collectors.toList());
    }


    // Count Active Enrollments in Classroom
    public int countActiveStudentsInClassroom(
            Integer classroomId) throws SQLException {
        return enrollmentDAO.countActiveByClassroomId(classroomId);
    }


    // Get All Enrollments
    public List<Enrollment> getAllEnrollments() throws SQLException {
        return enrollmentDAO.findAll();
    }


    // Change Enrollment Status
    public boolean changeEnrollmentStatus(Integer enrollmentId,
                                          EnrollmentStatus newStatus) throws SQLException {

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Enrollment status cannot be null.");
        }

        Enrollment existing = getEnrollmentById(enrollmentId);

        if (existing.getEnrollmentStatus() == newStatus) {
            return false;
        }

        return enrollmentDAO.updateStatus(enrollmentId, newStatus);
    }


    // Delete Enrollment
    public boolean deleteEnrollment(Integer enrollmentId) throws SQLException {

        getEnrollmentById(enrollmentId);
        return enrollmentDAO.delete(enrollmentId);
    }
}