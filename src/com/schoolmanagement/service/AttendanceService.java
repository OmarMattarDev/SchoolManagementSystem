package com.schoolmanagement.service;

import com.schoolmanagement.dao.AttendanceDAO;
import com.schoolmanagement.model.Attendance;
import com.schoolmanagement.model.enums.AttendanceStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AttendanceService {

    // Fields
    private final AttendanceDAO attendanceDAO;


    // Constructor
    public AttendanceService(Connection connection) {
        this.attendanceDAO = new AttendanceDAO(connection);
    }


    // Record Attendance
    public Attendance recordAttendance(Attendance attendance) throws SQLException {

        if (attendance == null) {
            throw new IllegalArgumentException("Attendance cannot be null.");
        }

        Optional<Attendance> duplicate =
                attendanceDAO.findByStudentClassroomAndDate(
                        attendance.getStudentId(),
                        attendance.getClassroomId(),
                        attendance.getAttendanceDate()
                );

        if (duplicate.isPresent()) {
            throw new IllegalStateException(
                    "Attendance already recorded for student ID "
                            + attendance.getStudentId()
                            + " in classroom ID " + attendance.getClassroomId()
                            + " on " + attendance.getAttendanceDate() + ".");
        }

        Integer generatedId = attendanceDAO.insert(attendance);

        return new Attendance(
                generatedId,
                attendance.getStudentId(),
                attendance.getClassroomId(),
                attendance.getAttendanceDate(),
                attendance.getAttendanceStatus(),
                attendance.getNotes()
        );
    }


    // Get By ID
    public Attendance getAttendanceById(Integer attendanceId) throws SQLException {

        return attendanceDAO.findById(attendanceId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Attendance record not found with ID: " + attendanceId));
    }


    // Get By Student
    public List<Attendance> getAttendanceByStudent(
            Integer studentId) throws SQLException {
        return attendanceDAO.findByStudentId(studentId);
    }


    // Get By Classroom and Date
    public List<Attendance> getAttendanceByClassroomAndDate(
            Integer classroomId, LocalDate date) throws SQLException {
        return attendanceDAO.findByClassroomAndDate(classroomId, date);
    }


    // Get All Attendance Records
    public List<Attendance> getAllAttendance() throws SQLException {
        return attendanceDAO.findAll();
    }


    // Filter Absences for a Student via Stream API
    public List<Attendance> getStudentAbsences(
            Integer studentId) throws SQLException {

        return attendanceDAO.findByStudentId(studentId)
                .stream()
                .filter(record -> record.getAttendanceStatus() == AttendanceStatus.ABSENT)
                .collect(Collectors.toList());
    }


    // Calculate Student Attendance Rate Percentage via Stream API
    public BigDecimal calculateStudentAttendanceRate(
            Integer studentId) throws SQLException {

        List<Attendance> records = attendanceDAO.findByStudentId(studentId);

        if (records.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        long attendedCount = records.stream()
                .filter(Attendance::isPresent)
                .count();

        return BigDecimal.valueOf(attendedCount * 100.0)
                .divide(BigDecimal.valueOf(records.size()), 2, RoundingMode.HALF_UP);
    }


    // Update Attendance
    public boolean updateAttendance(Attendance attendance) throws SQLException {

        if (attendance == null || attendance.getAttendanceId() == null) {
            throw new IllegalArgumentException("Invalid attendance record.");
        }

        getAttendanceById(attendance.getAttendanceId());
        return attendanceDAO.update(attendance);
    }


    // Delete Attendance
    public boolean deleteAttendance(Integer attendanceId) throws SQLException {

        getAttendanceById(attendanceId);
        return attendanceDAO.delete(attendanceId);
    }
}