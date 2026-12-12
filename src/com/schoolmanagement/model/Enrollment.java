package com.schoolmanagement.model;

import com.schoolmanagement.model.enums.EnrollmentStatus;

import java.time.LocalDate;

public class Enrollment {

    // Fields
    private Integer enrollmentId;
    private Integer studentId;
    private Integer classroomId;
    private LocalDate enrollmentDate;
    private EnrollmentStatus enrollmentStatus;


    // Constructor for new enrollments
    public Enrollment(Integer studentId, Integer classroomId) {

        setStudentId(studentId);
        setClassroomId(classroomId);

        this.enrollmentDate = LocalDate.now();
        this.enrollmentStatus = EnrollmentStatus.ACTIVE;
    }


    // Constructor for database mapping
    public Enrollment(Integer enrollmentId, Integer studentId,
                      Integer classroomId, LocalDate enrollmentDate,
                      EnrollmentStatus enrollmentStatus) {

        if (enrollmentId == null || enrollmentId <= 0) {
            throw new IllegalArgumentException("Invalid enrollment ID.");
        }

        this.enrollmentId = enrollmentId;

        setStudentId(studentId);
        setClassroomId(classroomId);
        setEnrollmentDate(enrollmentDate);
        setEnrollmentStatus(enrollmentStatus);
    }


    // Getters
    public Integer getEnrollmentId() {
        return enrollmentId;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public Integer getClassroomId() {
        return classroomId;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public EnrollmentStatus getEnrollmentStatus() {
        return enrollmentStatus;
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

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        validateEnrollmentDate(enrollmentDate);
        this.enrollmentDate = enrollmentDate;
    }

    public void setEnrollmentStatus(EnrollmentStatus enrollmentStatus) {
        if (enrollmentStatus == null) {
            throw new IllegalArgumentException(
                    "Enrollment status cannot be null.");
        }

        this.enrollmentStatus = enrollmentStatus;
    }


    // ID Validation
    private void validateId(Integer id, String fieldName) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid " + fieldName + ".");
        }
    }


    // Enrollment Date Validation
    private void validateEnrollmentDate(LocalDate enrollmentDate) {

        if (enrollmentDate == null
                || enrollmentDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid enrollment date.");
        }
    }


    // Business Methods
    public boolean isActive() {
        return enrollmentStatus == EnrollmentStatus.ACTIVE;
    }


    // Object Methods
    @Override
    public String toString() {
        return "Enrollment{" +
                "enrollmentId=" + enrollmentId +
                ", studentId=" + studentId +
                ", classroomId=" + classroomId +
                ", enrollmentDate=" + enrollmentDate +
                ", enrollmentStatus=" + enrollmentStatus +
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

        Enrollment enrollment = (Enrollment) obj;

        return enrollmentId != null
                && enrollmentId.equals(enrollment.enrollmentId);
    }

    @Override
    public int hashCode() {
        return enrollmentId == null
                ? System.identityHashCode(this)
                : enrollmentId.hashCode();
    }
}