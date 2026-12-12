package com.schoolmanagement.dao;

import com.schoolmanagement.model.Student;
import com.schoolmanagement.model.enums.StudentStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDAO {

    // Fields
    private final Connection connection;


    // Constructor
    public StudentDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null.");
        }

        this.connection = connection;
    }


    // Insert Student
    public Integer insert(Student student) throws SQLException {

        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }

        String sql = """
                INSERT INTO students
                (user_id, date_of_birth, grade_level,
                 guardian_phone, student_status, enrolled_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, student.getUserId());
            ps.setDate(2, Date.valueOf(student.getDateOfBirth()));
            ps.setString(3, student.getGradeLevel());
            ps.setString(4, student.getGuardianPhone());
            ps.setString(5, student.getStudentStatus().name());
            ps.setDate(6, Date.valueOf(student.getEnrolledAt()));

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (!keys.next()) {
                    throw new SQLException(
                            "Failed to retrieve generated student ID.");
                }

                return keys.getInt(1);
            }
        }
    }


    // Find By ID
    public Optional<Student> findById(Integer studentId) throws SQLException {

        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException("Invalid student ID.");
        }

        String sql = """
                SELECT student_id, user_id, date_of_birth,
                       grade_level, guardian_phone,
                       student_status, enrolled_at
                FROM students
                WHERE student_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapStudent(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find By User ID
    public Optional<Student> findByUserId(Integer userId) throws SQLException {

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        String sql = """
                SELECT student_id, user_id, date_of_birth,
                       grade_level, guardian_phone,
                       student_status, enrolled_at
                FROM students
                WHERE user_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapStudent(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find All
    public List<Student> findAll() throws SQLException {

        List<Student> students = new ArrayList<>();

        String sql = """
                SELECT student_id, user_id, date_of_birth,
                       grade_level, guardian_phone,
                       student_status, enrolled_at
                FROM students
                ORDER BY student_id
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                students.add(mapStudent(rs));
            }
        }

        return students;
    }


    // Update Student
    public boolean update(Student student) throws SQLException {

        if (student == null || student.getStudentId() == null) {
            throw new IllegalArgumentException("Invalid student.");
        }

        String sql = """
                UPDATE students
                SET date_of_birth = ?, grade_level = ?,
                    guardian_phone = ?, student_status = ?
                WHERE student_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(student.getDateOfBirth()));
            ps.setString(2, student.getGradeLevel());
            ps.setString(3, student.getGuardianPhone());
            ps.setString(4, student.getStudentStatus().name());
            ps.setInt(5, student.getStudentId());

            return ps.executeUpdate() > 0;
        }
    }


    // Update Student Status
    public boolean updateStatus(Integer studentId, StudentStatus status) throws SQLException {

        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException("Invalid student ID.");
        }

        if (status == null) {
            throw new IllegalArgumentException("Student status cannot be null.");
        }

        String sql = """
                UPDATE students
                SET student_status = ?
                WHERE student_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setInt(2, studentId);

            return ps.executeUpdate() > 0;
        }
    }


    // Delete Student
    public boolean delete(Integer studentId) throws SQLException {

        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException("Invalid student ID.");
        }

        String sql = """
                DELETE FROM students
                WHERE student_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            return ps.executeUpdate() > 0;
        }
    }


    // ResultSet Mapping
    private Student mapStudent(ResultSet rs) throws SQLException {

        return new Student(
                rs.getInt("student_id"),
                rs.getInt("user_id"),
                rs.getDate("date_of_birth").toLocalDate(),
                rs.getString("grade_level"),
                rs.getString("guardian_phone"),
                StudentStatus.valueOf(rs.getString("student_status")),
                rs.getDate("enrolled_at").toLocalDate()
        );
    }
}