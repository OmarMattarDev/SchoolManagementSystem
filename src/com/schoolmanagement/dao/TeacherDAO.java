package com.schoolmanagement.dao;

import com.schoolmanagement.model.Teacher;
import com.schoolmanagement.model.enums.TeacherStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TeacherDAO {

    // Fields
    private final Connection connection;


    // Constructor
    public TeacherDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null.");
        }

        this.connection = connection;
    }


    // Insert Teacher
    public Integer insert(Teacher teacher) throws SQLException {

        if (teacher == null) {
            throw new IllegalArgumentException("Teacher cannot be null.");
        }

        String sql = """
                INSERT INTO teachers
                (user_id, specialization, salary,
                 hire_date, teacher_status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, teacher.getUserId());
            ps.setString(2, teacher.getSpecialization());
            ps.setBigDecimal(3, teacher.getSalary());
            ps.setDate(4, Date.valueOf(teacher.getHireDate()));
            ps.setString(5, teacher.getTeacherStatus().name());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (!keys.next()) {
                    throw new SQLException(
                            "Failed to retrieve generated teacher ID.");
                }

                return keys.getInt(1);
            }
        }
    }


    // Find By ID
    public Optional<Teacher> findById(Integer teacherId) throws SQLException {

        if (teacherId == null || teacherId <= 0) {
            throw new IllegalArgumentException("Invalid teacher ID.");
        }

        String sql = """
                SELECT teacher_id, user_id, specialization,
                       salary, hire_date, teacher_status
                FROM teachers
                WHERE teacher_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, teacherId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapTeacher(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find By User ID
    public Optional<Teacher> findByUserId(Integer userId) throws SQLException {

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        String sql = """
                SELECT teacher_id, user_id, specialization,
                       salary, hire_date, teacher_status
                FROM teachers
                WHERE user_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapTeacher(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find All
    public List<Teacher> findAll() throws SQLException {

        List<Teacher> teachers = new ArrayList<>();

        String sql = """
                SELECT teacher_id, user_id, specialization,
                       salary, hire_date, teacher_status
                FROM teachers
                ORDER BY teacher_id
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                teachers.add(mapTeacher(rs));
            }
        }

        return teachers;
    }


    // Update Teacher
    public boolean update(Teacher teacher) throws SQLException {

        if (teacher == null || teacher.getTeacherId() == null) {
            throw new IllegalArgumentException("Invalid teacher.");
        }

        String sql = """
                UPDATE teachers
                SET specialization = ?, salary = ?,
                    hire_date = ?, teacher_status = ?
                WHERE teacher_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, teacher.getSpecialization());
            ps.setBigDecimal(2, teacher.getSalary());
            ps.setDate(3, Date.valueOf(teacher.getHireDate()));
            ps.setString(4, teacher.getTeacherStatus().name());
            ps.setInt(5, teacher.getTeacherId());

            return ps.executeUpdate() > 0;
        }
    }


    // Update Teacher Status
    public boolean updateStatus(Integer teacherId, TeacherStatus status) throws SQLException {

        if (teacherId == null || teacherId <= 0) {
            throw new IllegalArgumentException("Invalid teacher ID.");
        }

        if (status == null) {
            throw new IllegalArgumentException("Teacher status cannot be null.");
        }

        String sql = """
                UPDATE teachers
                SET teacher_status = ?
                WHERE teacher_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setInt(2, teacherId);

            return ps.executeUpdate() > 0;
        }
    }


    // Delete Teacher
    public boolean delete(Integer teacherId) throws SQLException {

        if (teacherId == null || teacherId <= 0) {
            throw new IllegalArgumentException("Invalid teacher ID.");
        }

        String sql = """
                DELETE FROM teachers
                WHERE teacher_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, teacherId);

            return ps.executeUpdate() > 0;
        }
    }


    // ResultSet Mapping
    private Teacher mapTeacher(ResultSet rs) throws SQLException {

        return new Teacher(
                rs.getInt("teacher_id"),
                rs.getInt("user_id"),
                rs.getString("specialization"),
                rs.getBigDecimal("salary"),
                rs.getDate("hire_date").toLocalDate(),
                TeacherStatus.valueOf(rs.getString("teacher_status"))
        );
    }
}