package com.schoolmanagement.dao;

import com.schoolmanagement.model.Subject;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class SubjectDAO {

    // Fields
    private final Connection connection;


    // Constructor
    public SubjectDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null.");
        }

        this.connection = connection;
    }


    // Insert Subject
    public Integer insert(Subject subject) throws SQLException {

        if (subject == null) {
            throw new IllegalArgumentException("Subject cannot be null.");
        }

        String sql = """
                INSERT INTO subjects
                (subject_code, subject_name, max_score,
                 description, is_active)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, subject.getSubjectCode());
            ps.setString(2, subject.getSubjectName());
            ps.setBigDecimal(3, subject.getMaxScore());

            if (subject.getDescription() == null) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, subject.getDescription());
            }

            ps.setBoolean(5, subject.isActive());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (!keys.next()) {
                    throw new SQLException(
                            "Failed to retrieve generated subject ID.");
                }

                return keys.getInt(1);
            }
        }
    }


    // Find By ID
    public Optional<Subject> findById(Integer subjectId) throws SQLException {

        if (subjectId == null || subjectId <= 0) {
            throw new IllegalArgumentException("Invalid subject ID.");
        }

        String sql = """
                SELECT subject_id, subject_code, subject_name,
                       max_score, description, is_active
                FROM subjects
                WHERE subject_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, subjectId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapSubject(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find By Subject Code
    public Optional<Subject> findByCode(String subjectCode) throws SQLException {

        if (subjectCode == null || subjectCode.isBlank()) {
            throw new IllegalArgumentException("Subject code cannot be empty.");
        }

        String sql = """
                SELECT subject_id, subject_code, subject_name,
                       max_score, description, is_active
                FROM subjects
                WHERE subject_code = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, subjectCode.trim().toUpperCase(Locale.ROOT));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapSubject(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find By Subject Name
    public Optional<Subject> findByName(String subjectName) throws SQLException {

        if (subjectName == null || subjectName.isBlank()) {
            throw new IllegalArgumentException("Subject name cannot be empty.");
        }

        String sql = """
                SELECT subject_id, subject_code, subject_name,
                       max_score, description, is_active
                FROM subjects
                WHERE subject_name = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, subjectName.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapSubject(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find All
    public List<Subject> findAll() throws SQLException {

        List<Subject> subjects = new ArrayList<>();

        String sql = """
                SELECT subject_id, subject_code, subject_name,
                       max_score, description, is_active
                FROM subjects
                ORDER BY subject_id
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                subjects.add(mapSubject(rs));
            }
        }

        return subjects;
    }


    // Update Subject
    public boolean update(Subject subject) throws SQLException {

        if (subject == null || subject.getSubjectId() == null) {
            throw new IllegalArgumentException("Invalid subject.");
        }

        String sql = """
                UPDATE subjects
                SET subject_code = ?, subject_name = ?,
                    max_score = ?, description = ?, is_active = ?
                WHERE subject_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, subject.getSubjectCode());
            ps.setString(2, subject.getSubjectName());
            ps.setBigDecimal(3, subject.getMaxScore());

            if (subject.getDescription() == null) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, subject.getDescription());
            }

            ps.setBoolean(5, subject.isActive());
            ps.setInt(6, subject.getSubjectId());

            return ps.executeUpdate() > 0;
        }
    }


    // Update Active Status
    public boolean updateActiveStatus(Integer subjectId, boolean active) throws SQLException {

        if (subjectId == null || subjectId <= 0) {
            throw new IllegalArgumentException("Invalid subject ID.");
        }

        String sql = """
                UPDATE subjects
                SET is_active = ?
                WHERE subject_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setBoolean(1, active);
            ps.setInt(2, subjectId);

            return ps.executeUpdate() > 0;
        }
    }


    // Delete Subject
    public boolean delete(Integer subjectId) throws SQLException {

        if (subjectId == null || subjectId <= 0) {
            throw new IllegalArgumentException("Invalid subject ID.");
        }

        String sql = """
                DELETE FROM subjects
                WHERE subject_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, subjectId);

            return ps.executeUpdate() > 0;
        }
    }


    // ResultSet Mapping
    private Subject mapSubject(ResultSet rs) throws SQLException {

        return new Subject(
                rs.getInt("subject_id"),
                rs.getString("subject_code"),
                rs.getString("subject_name"),
                rs.getBigDecimal("max_score"),
                rs.getString("description"),
                rs.getBoolean("is_active")
        );
    }
}