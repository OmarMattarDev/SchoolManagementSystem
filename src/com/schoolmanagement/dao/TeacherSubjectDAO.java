package com.schoolmanagement.dao;

import com.schoolmanagement.model.TeacherSubject;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeacherSubjectDAO {

    // Fields
    private final Connection connection;


    // Constructor
    public TeacherSubjectDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null.");
        }

        this.connection = connection;
    }


    // Assign Teacher to Subject in Classroom
    public boolean insert(TeacherSubject assignment) throws SQLException {

        if (assignment == null) {
            throw new IllegalArgumentException(
                    "TeacherSubject assignment cannot be null.");
        }

        String sql = """
                INSERT INTO teacher_subjects
                (teacher_id, subject_id, classroom_id)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, assignment.getTeacherId());
            ps.setInt(2, assignment.getSubjectId());
            ps.setInt(3, assignment.getClassroomId());

            return ps.executeUpdate() > 0;
        }
    }


    // Check if Assignment Exists
    public boolean exists(Integer teacherId, Integer subjectId,
                          Integer classroomId) throws SQLException {

        validateId(teacherId, "Teacher ID");
        validateId(subjectId, "Subject ID");
        validateId(classroomId, "Classroom ID");

        String sql = """
                SELECT 1
                FROM teacher_subjects
                WHERE teacher_id = ?
                  AND subject_id = ?
                  AND classroom_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, teacherId);
            ps.setInt(2, subjectId);
            ps.setInt(3, classroomId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }


    // Find By Classroom ID
    public List<TeacherSubject> findByClassroomId(Integer classroomId) throws SQLException {

        validateId(classroomId, "Classroom ID");

        List<TeacherSubject> assignments = new ArrayList<>();

        String sql = """
                SELECT teacher_id, subject_id, classroom_id
                FROM teacher_subjects
                WHERE classroom_id = ?
                ORDER BY subject_id, teacher_id
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, classroomId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    assignments.add(mapTeacherSubject(rs));
                }
            }
        }

        return assignments;
    }


    // Find By Teacher ID
    public List<TeacherSubject> findByTeacherId(Integer teacherId) throws SQLException {

        validateId(teacherId, "Teacher ID");

        List<TeacherSubject> assignments = new ArrayList<>();

        String sql = """
                SELECT teacher_id, subject_id, classroom_id
                FROM teacher_subjects
                WHERE teacher_id = ?
                ORDER BY classroom_id, subject_id
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, teacherId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    assignments.add(mapTeacherSubject(rs));
                }
            }
        }

        return assignments;
    }


    // Find By Subject ID
    public List<TeacherSubject> findBySubjectId(Integer subjectId) throws SQLException {

        validateId(subjectId, "Subject ID");

        List<TeacherSubject> assignments = new ArrayList<>();

        String sql = """
                SELECT teacher_id, subject_id, classroom_id
                FROM teacher_subjects
                WHERE subject_id = ?
                ORDER BY classroom_id, teacher_id
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, subjectId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    assignments.add(mapTeacherSubject(rs));
                }
            }
        }

        return assignments;
    }


    // Find All
    public List<TeacherSubject> findAll() throws SQLException {

        List<TeacherSubject> assignments = new ArrayList<>();

        String sql = """
                SELECT teacher_id, subject_id, classroom_id
                FROM teacher_subjects
                ORDER BY classroom_id, subject_id, teacher_id
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                assignments.add(mapTeacherSubject(rs));
            }
        }

        return assignments;
    }


    // Delete Specific Assignment
    public boolean delete(Integer teacherId, Integer subjectId,
                          Integer classroomId) throws SQLException {

        validateId(teacherId, "Teacher ID");
        validateId(subjectId, "Subject ID");
        validateId(classroomId, "Classroom ID");

        String sql = """
                DELETE FROM teacher_subjects
                WHERE teacher_id = ?
                  AND subject_id = ?
                  AND classroom_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, teacherId);
            ps.setInt(2, subjectId);
            ps.setInt(3, classroomId);

            return ps.executeUpdate() > 0;
        }
    }


    // Delete All Assignments for a Classroom (Useful for TeachingAssignmentWorkflow)
    public int deleteByClassroomId(Integer classroomId) throws SQLException {

        validateId(classroomId, "Classroom ID");

        String sql = """
                DELETE FROM teacher_subjects
                WHERE classroom_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, classroomId);

            return ps.executeUpdate();
        }
    }


    // ID Validation
    private void validateId(Integer id, String fieldName) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid " + fieldName + ".");
        }
    }


    // ResultSet Mapping
    private TeacherSubject mapTeacherSubject(ResultSet rs) throws SQLException {

        return new TeacherSubject(
                rs.getInt("teacher_id"),
                rs.getInt("subject_id"),
                rs.getInt("classroom_id")
        );
    }
}