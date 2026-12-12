package com.schoolmanagement.model;

import com.schoolmanagement.model.enums.AttendanceStatus;

import java.time.LocalDate;

public class Attendance {

    // Fields
    private Integer attendanceId;
    private Integer studentId;
    private Integer classroomId;
    private LocalDate attendanceDate;
    private AttendanceStatus attendanceStatus;
    private String notes;


    // Constructor for new attendance records
    public Attendance(Integer studentId, Integer classroomId,
                      LocalDate attendanceDate,
                      AttendanceStatus attendanceStatus, String notes) {

        setStudentId(studentId);
        setClassroomId(classroomId);
        setAttendanceDate(attendanceDate);
        setAttendanceStatus(attendanceStatus);
        setNotes(notes);
    }


    // Constructor for database mapping
    public Attendance(Integer attendanceId, Integer studentId,
                      Integer classroomId, LocalDate attendanceDate,
                      AttendanceStatus attendanceStatus, String notes) {

        if (attendanceId == null || attendanceId <= 0) {
            throw new IllegalArgumentException("Invalid attendance ID.");
        }

        this.attendanceId = attendanceId;

        setStudentId(studentId);
        setClassroomId(classroomId);
        setAttendanceDate(attendanceDate);
        setAttendanceStatus(attendanceStatus);
        setNotes(notes);
    }


    // Getters
    public Integer getAttendanceId() {
        return attendanceId;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public Integer getClassroomId() {
        return classroomId;
    }

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public AttendanceStatus getAttendanceStatus() {
        return attendanceStatus;
    }

    public String getNotes() {
        return notes;
    }


    // Setters
    public void setStudentId(Integer studentId) {
        validateId(studentId, "Student ID");
        this.studentId = studentId;
    }

    public void setClassroomId(Integer classroomId) {
        validateId(classroomId, "Classroom ID");
        this.classroomId = classroomId;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        if (attendanceDate == null
                || attendanceDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid attendance date.");
        }

        this.attendanceDate = attendanceDate;
    }

    public void setAttendanceStatus(AttendanceStatus attendanceStatus) {
        if (attendanceStatus == null) {
            throw new IllegalArgumentException(
                    "Attendance status cannot be null.");
        }

        this.attendanceStatus = attendanceStatus;
    }

    public void setNotes(String notes) {

        if (notes != null && notes.trim().length() > 255) {
            throw new IllegalArgumentException(
                    "Notes cannot exceed 255 characters.");
        }

        this.notes = notes == null || notes.isBlank()
                ? null : notes.trim();
    }


    // ID Validation
    private void validateId(Integer id, String fieldName) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid " + fieldName + ".");
        }
    }


    // Business Methods
    public boolean isPresent() {
        return attendanceStatus == AttendanceStatus.PRESENT
                || attendanceStatus == AttendanceStatus.LATE;
    }


    // Object Methods
    @Override
    public String toString() {
        return "Attendance{" +
                "attendanceId=" + attendanceId +
                ", studentId=" + studentId +
                ", classroomId=" + classroomId +
                ", attendanceDate=" + attendanceDate +
                ", attendanceStatus=" + attendanceStatus +
                ", notes='" + notes + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Attendance attendance = (Attendance) obj;

        return attendanceId != null
                && attendanceId.equals(attendance.attendanceId);
    }

    @Override
    public int hashCode() {
        return attendanceId == null
                ? System.identityHashCode(this)
                : attendanceId.hashCode();
    }
}