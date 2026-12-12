package com.schoolmanagement.dao;

import com.schoolmanagement.model.Enrollment;
import com.schoolmanagement.model.enums.EnrollmentStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EnrollmentDAO {

    // Fields
    private final Connection connection;


    // Constructor
    public EnrollmentDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null.");
        }

        this.connection = connection;
    }


    // Insert Enrollment
    public Integer insert(Enrollment enrollment) throws SQLException {

        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment cannot be null.");
        }

        String sql = """
                INSERT INTO enrollments
                (student_id, classroom_id,
                 enrollment_date, enrollment_status)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, enrollment.getStudentId());
            ps.setInt(2, enrollment.getClassroomId());
            ps.setDate(3, Date.valueOf(enrollment.getEnrollmentDate()));
            ps.setString(4, enrollment.getEnrollmentStatus().name());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (!keys.next()) {
                    throw new SQLException(
                            "Failed to retrieve generated enrollment ID.");
                }

                return keys.getInt(1);
            }
        }
    }


    // Find By ID
    public Optional<Enrollment> findById(Integer enrollmentId) throws SQLException {

        validateId(enrollmentId, "Enrollment ID");

        String sql = """
                SELECT enrollment_id, student_id, classroom_id,
                       enrollment_date, enrollment_status
                FROM enrollments
                WHERE enrollment_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, enrollmentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapEnrollment(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find By Student ID and Classroom ID
    public Optional<Enrollment> findByStudentAndClassroom(
            Integer studentId, Integer classroomId) throws SQLException {

        validateId(studentId, "Student ID");
        validateId(classroomId, "Classroom ID");

        String sql = """
                SELECT enrollment_id, student_id, classroom_id,
                       enrollment_date, enrollment_status
                FROM enrollments
                WHERE student_id = ? AND classroom_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, classroomId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapEnrollment(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find By Student ID
    public List<Enrollment> findByStudentId(Integer studentId) throws SQLException {

        validateId(studentId, "Student ID");

        List<Enrollment> enrollments = new ArrayList<>();

        String sql = """
                SELECT enrollment_id, student_id, classroom_id,
                       enrollment_date, enrollment_status
                FROM enrollments
                WHERE student_id = ?
                ORDER BY enrollment_date DESC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    enrollments.add(mapEnrollment(rs));
                }
            }
        }

        return enrollments;
    }


    // Find By Classroom ID
    public List<Enrollment> findByClassroomId(Integer classroomId) throws SQLException {

        validateId(classroomId, "Classroom ID");

        List<Enrollment> enrollments = new ArrayList<>();

        String sql = """
                SELECT enrollment_id, student_id, classroom_id,
                       enrollment_date, enrollment_status
                FROM enrollments
                WHERE classroom_id = ?
                ORDER BY enrollment_id
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, classroomId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    enrollments.add(mapEnrollment(rs));
                }
            }
        }

        return enrollments;
    }


    // Count Active Enrollments in Classroom
    public int countActiveByClassroomId(Integer classroomId) throws SQLException {

        validateId(classroomId, "Classroom ID");

        String sql = """
                SELECT COUNT(*)
                FROM enrollments
                WHERE classroom_id = ?
                  AND enrollment_status = 'ACTIVE'
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, classroomId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }


    // Find All
    public List<Enrollment> findAll() throws SQLException {

        List<Enrollment> enrollments = new ArrayList<>();

        String sql = """
                SELECT enrollment_id, student_id, classroom_id,
                       enrollment_date, enrollment_status
                FROM enrollments
                ORDER BY enrollment_id
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                enrollments.add(mapEnrollment(rs));
            }
        }

        return enrollments;
    }


    // Update Enrollment Status
    public boolean updateStatus(Integer enrollmentId,
                                EnrollmentStatus status) throws SQLException {

        validateId(enrollmentId, "Enrollment ID");

        if (status == null) {
            throw new IllegalArgumentException(
                    "Enrollment status cannot be null.");
        }

        String sql = """
                UPDATE enrollments
                SET enrollment_status = ?
                WHERE enrollment_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setInt(2, enrollmentId);

            return ps.executeUpdate() > 0;
        }
    }


    // Delete Enrollment
    public boolean delete(Integer enrollmentId) throws SQLException {

        validateId(enrollmentId, "Enrollment ID");

        String sql = """
                DELETE FROM enrollments
                WHERE enrollment_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, enrollmentId);

            return ps.executeUpdate() > 0;
        }
    }


    // ID Validation
    private void validateId(Integer id, String fieldName) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid " + fieldName + ".");
        }
    }


    // ResultSet Mapping
    private Enrollment mapEnrollment(ResultSet rs) throws SQLException {

        return new Enrollment(
                rs.getInt("enrollment_id"),
                rs.getInt("student_id"),
                rs.getInt("classroom_id"),
                rs.getDate("enrollment_date").toLocalDate(),
                EnrollmentStatus.valueOf(rs.getString("enrollment_status"))
        );
    }
}