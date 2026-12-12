package com.schoolmanagement.dao;

import com.schoolmanagement.model.Grade;
import com.schoolmanagement.model.enums.ExamType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GradeDAO {

    // Fields
    private final Connection connection;


    // Constructor
    public GradeDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null.");
        }

        this.connection = connection;
    }


    // Insert Grade
    public Integer insert(Grade grade) throws SQLException {

        if (grade == null) {
            throw new IllegalArgumentException("Grade cannot be null.");
        }

        String sql = """
                INSERT INTO grades
                (student_id, subject_id, exam_type,
                 score, remarks, recorded_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, grade.getStudentId());
            ps.setInt(2, grade.getSubjectId());
            ps.setString(3, grade.getExamType().name());
            ps.setBigDecimal(4, grade.getScore());

            if (grade.getRemarks() == null) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, grade.getRemarks());
            }

            ps.setTimestamp(6, Timestamp.valueOf(grade.getRecordedAt()));

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (!keys.next()) {
                    throw new SQLException(
                            "Failed to retrieve generated grade ID.");
                }

                return keys.getInt(1);
            }
        }
    }


    // Find By ID
    public Optional<Grade> findById(Integer gradeId) throws SQLException {

        validateId(gradeId, "Grade ID");

        String sql = """
                SELECT grade_id, student_id, subject_id,
                       exam_type, score, remarks, recorded_at
                FROM grades
                WHERE grade_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, gradeId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapGrade(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find By Student, Subject, and Exam Type
    public Optional<Grade> findByStudentSubjectAndExam(
            Integer studentId, Integer subjectId,
            ExamType examType) throws SQLException {

        validateId(studentId, "Student ID");
        validateId(subjectId, "Subject ID");

        if (examType == null) {
            throw new IllegalArgumentException("Exam type cannot be null.");
        }

        String sql = """
                SELECT grade_id, student_id, subject_id,
                       exam_type, score, remarks, recorded_at
                FROM grades
                WHERE student_id = ?
                  AND subject_id = ?
                  AND exam_type = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            ps.setString(3, examType.name());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapGrade(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find By Student ID
    public List<Grade> findByStudentId(Integer studentId) throws SQLException {

        validateId(studentId, "Student ID");

        List<Grade> grades = new ArrayList<>();

        String sql = """
                SELECT grade_id, student_id, subject_id,
                       exam_type, score, remarks, recorded_at
                FROM grades
                WHERE student_id = ?
                ORDER BY subject_id, exam_type
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    grades.add(mapGrade(rs));
                }
            }
        }

        return grades;
    }


    // Find By Subject ID
    public List<Grade> findBySubjectId(Integer subjectId) throws SQLException {

        validateId(subjectId, "Subject ID");

        List<Grade> grades = new ArrayList<>();

        String sql = """
                SELECT grade_id, student_id, subject_id,
                       exam_type, score, remarks, recorded_at
                FROM grades
                WHERE subject_id = ?
                ORDER BY student_id, exam_type
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, subjectId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    grades.add(mapGrade(rs));
                }
            }
        }

        return grades;
    }


    // Find All
    public List<Grade> findAll() throws SQLException {

        List<Grade> grades = new ArrayList<>();

        String sql = """
                SELECT grade_id, student_id, subject_id,
                       exam_type, score, remarks, recorded_at
                FROM grades
                ORDER BY grade_id
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                grades.add(mapGrade(rs));
            }
        }

        return grades;
    }


    // Update Grade
    public boolean update(Grade grade) throws SQLException {

        if (grade == null || grade.getGradeId() == null) {
            throw new IllegalArgumentException("Invalid grade.");
        }

        String sql = """
                UPDATE grades
                SET score = ?, remarks = ?
                WHERE grade_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setBigDecimal(1, grade.getScore());

            if (grade.getRemarks() == null) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, grade.getRemarks());
            }

            ps.setInt(3, grade.getGradeId());

            return ps.executeUpdate() > 0;
        }
    }


    // Delete Grade
    public boolean delete(Integer gradeId) throws SQLException {

        validateId(gradeId, "Grade ID");

        String sql = """
                DELETE FROM grades
                WHERE grade_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, gradeId);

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
    private Grade mapGrade(ResultSet rs) throws SQLException {

        return new Grade(
                rs.getInt("grade_id"),
                rs.getInt("student_id"),
                rs.getInt("subject_id"),
                ExamType.valueOf(rs.getString("exam_type")),
                rs.getBigDecimal("score"),
                rs.getString("remarks"),
                rs.getTimestamp("recorded_at").toLocalDateTime()
        );
    }
}