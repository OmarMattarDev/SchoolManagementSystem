package com.schoolmanagement.dao;

import com.schoolmanagement.model.Attendance;
import com.schoolmanagement.model.enums.AttendanceStatus;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AttendanceDAO {

    // Fields
    private final Connection connection;


    // Constructor
    public AttendanceDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null.");
        }

        this.connection = connection;
    }


    // Insert Attendance
    public Integer insert(Attendance attendance) throws SQLException {

        if (attendance == null) {
            throw new IllegalArgumentException("Attendance cannot be null.");
        }

        String sql = """
                INSERT INTO attendance
                (student_id, classroom_id, attendance_date,
                 attendance_status, notes)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, attendance.getStudentId());
            ps.setInt(2, attendance.getClassroomId());
            ps.setDate(3, Date.valueOf(attendance.getAttendanceDate()));
            ps.setString(4, attendance.getAttendanceStatus().name());

            if (attendance.getNotes() == null) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, attendance.getNotes());
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (!keys.next()) {
                    throw new SQLException(
                            "Failed to retrieve generated attendance ID.");
                }

                return keys.getInt(1);
            }
        }
    }


    // Find By ID
    public Optional<Attendance> findById(Integer attendanceId) throws SQLException {

        validateId(attendanceId, "Attendance ID");

        String sql = """
                SELECT attendance_id, student_id, classroom_id,
                       attendance_date, attendance_status, notes
                FROM attendance
                WHERE attendance_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, attendanceId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapAttendance(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find By Student, Classroom, and Date
    public Optional<Attendance> findByStudentClassroomAndDate(
            Integer studentId, Integer classroomId,
            LocalDate date) throws SQLException {

        validateId(studentId, "Student ID");
        validateId(classroomId, "Classroom ID");

        if (date == null) {
            throw new IllegalArgumentException(
                    "Attendance date cannot be null.");
        }

        String sql = """
                SELECT attendance_id, student_id, classroom_id,
                       attendance_date, attendance_status, notes
                FROM attendance
                WHERE student_id = ?
                  AND classroom_id = ?
                  AND attendance_date = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, classroomId);
            ps.setDate(3, Date.valueOf(date));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapAttendance(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find By Student ID
    public List<Attendance> findByStudentId(Integer studentId) throws SQLException {

        validateId(studentId, "Student ID");

        List<Attendance> records = new ArrayList<>();

        String sql = """
                SELECT attendance_id, student_id, classroom_id,
                       attendance_date, attendance_status, notes
                FROM attendance
                WHERE student_id = ?
                ORDER BY attendance_date DESC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    records.add(mapAttendance(rs));
                }
            }
        }

        return records;
    }


    // Find By Classroom ID and Date
    public List<Attendance> findByClassroomAndDate(
            Integer classroomId, LocalDate date) throws SQLException {

        validateId(classroomId, "Classroom ID");

        if (date == null) {
            throw new IllegalArgumentException(
                    "Attendance date cannot be null.");
        }

        List<Attendance> records = new ArrayList<>();

        String sql = """
                SELECT attendance_id, student_id, classroom_id,
                       attendance_date, attendance_status, notes
                FROM attendance
                WHERE classroom_id = ?
                  AND attendance_date = ?
                ORDER BY student_id
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, classroomId);
            ps.setDate(2, Date.valueOf(date));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    records.add(mapAttendance(rs));
                }
            }
        }

        return records;
    }


    // Find All
    public List<Attendance> findAll() throws SQLException {

        List<Attendance> records = new ArrayList<>();

        String sql = """
                SELECT attendance_id, student_id, classroom_id,
                       attendance_date, attendance_status, notes
                FROM attendance
                ORDER BY attendance_date DESC, attendance_id
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                records.add(mapAttendance(rs));
            }
        }

        return records;
    }


    // Update Attendance
    public boolean update(Attendance attendance) throws SQLException {

        if (attendance == null || attendance.getAttendanceId() == null) {
            throw new IllegalArgumentException("Invalid attendance record.");
        }

        String sql = """
                UPDATE attendance
                SET attendance_status = ?, notes = ?
                WHERE attendance_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, attendance.getAttendanceStatus().name());

            if (attendance.getNotes() == null) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, attendance.getNotes());
            }

            ps.setInt(3, attendance.getAttendanceId());

            return ps.executeUpdate() > 0;
        }
    }


    // Delete Attendance
    public boolean delete(Integer attendanceId) throws SQLException {

        validateId(attendanceId, "Attendance ID");

        String sql = """
                DELETE FROM attendance
                WHERE attendance_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, attendanceId);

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
    private Attendance mapAttendance(ResultSet rs) throws SQLException {

        return new Attendance(
                rs.getInt("attendance_id"),
                rs.getInt("student_id"),
                rs.getInt("classroom_id"),
                rs.getDate("attendance_date").toLocalDate(),
                AttendanceStatus.valueOf(rs.getString("attendance_status")),
                rs.getString("notes")
        );
    }
}