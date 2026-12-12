package com.schoolmanagement.dao;

import com.schoolmanagement.model.Classroom;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClassroomDAO {

    // Fields
    private final Connection connection;


    // Constructor
    public ClassroomDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null.");
        }

        this.connection = connection;
    }


    // Insert Classroom
    public Integer insert(Classroom classroom) throws SQLException {

        if (classroom == null) {
            throw new IllegalArgumentException("Classroom cannot be null.");
        }

        String sql = """
                INSERT INTO classrooms
                (classroom_name, academic_year, capacity, is_active)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, classroom.getClassroomName());
            ps.setString(2, classroom.getAcademicYear());
            ps.setInt(3, classroom.getCapacity());
            ps.setBoolean(4, classroom.isActive());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (!keys.next()) {
                    throw new SQLException(
                            "Failed to retrieve generated classroom ID.");
                }

                return keys.getInt(1);
            }
        }
    }


    // Find By ID
    public Optional<Classroom> findById(Integer classroomId) throws SQLException {

        if (classroomId == null || classroomId <= 0) {
            throw new IllegalArgumentException("Invalid classroom ID.");
        }

        String sql = """
                SELECT classroom_id, classroom_name,
                       academic_year, capacity, is_active
                FROM classrooms
                WHERE classroom_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, classroomId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapClassroom(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find By Name and Academic Year
    public Optional<Classroom> findByNameAndYear(String classroomName, String academicYear) throws SQLException {

        if (classroomName == null || classroomName.isBlank()) {
            throw new IllegalArgumentException("Classroom name cannot be empty.");
        }

        if (academicYear == null || academicYear.isBlank()) {
            throw new IllegalArgumentException("Academic year cannot be empty.");
        }

        String sql = """
                SELECT classroom_id, classroom_name,
                       academic_year, capacity, is_active
                FROM classrooms
                WHERE classroom_name = ? AND academic_year = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, classroomName.trim());
            ps.setString(2, academicYear.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapClassroom(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find All
    public List<Classroom> findAll() throws SQLException {

        List<Classroom> classrooms = new ArrayList<>();

        String sql = """
                SELECT classroom_id, classroom_name,
                       academic_year, capacity, is_active
                FROM classrooms
                ORDER BY classroom_id
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                classrooms.add(mapClassroom(rs));
            }
        }

        return classrooms;
    }


    // Update Classroom
    public boolean update(Classroom classroom) throws SQLException {

        if (classroom == null || classroom.getClassroomId() == null) {
            throw new IllegalArgumentException("Invalid classroom.");
        }

        String sql = """
                UPDATE classrooms
                SET classroom_name = ?, academic_year = ?,
                    capacity = ?, is_active = ?
                WHERE classroom_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, classroom.getClassroomName());
            ps.setString(2, classroom.getAcademicYear());
            ps.setInt(3, classroom.getCapacity());
            ps.setBoolean(4, classroom.isActive());
            ps.setInt(5, classroom.getClassroomId());

            return ps.executeUpdate() > 0;
        }
    }


    // Update Active Status
    public boolean updateActiveStatus(Integer classroomId, boolean active) throws SQLException {

        if (classroomId == null || classroomId <= 0) {
            throw new IllegalArgumentException("Invalid classroom ID.");
        }

        String sql = """
                UPDATE classrooms
                SET is_active = ?
                WHERE classroom_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setBoolean(1, active);
            ps.setInt(2, classroomId);

            return ps.executeUpdate() > 0;
        }
    }


    // Delete Classroom
    public boolean delete(Integer classroomId) throws SQLException {

        if (classroomId == null || classroomId <= 0) {
            throw new IllegalArgumentException("Invalid classroom ID.");
        }

        String sql = """
                DELETE FROM classrooms
                WHERE classroom_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, classroomId);

            return ps.executeUpdate() > 0;
        }
    }


    // ResultSet Mapping
    private Classroom mapClassroom(ResultSet rs) throws SQLException {

        return new Classroom(
                rs.getInt("classroom_id"),
                rs.getString("classroom_name"),
                rs.getString("academic_year"),
                rs.getInt("capacity"),
                rs.getBoolean("is_active")
        );
    }
}