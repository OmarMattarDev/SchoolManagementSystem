package com.schoolmanagement.model;

import com.schoolmanagement.model.enums.StudentStatus;

import java.time.LocalDate;
import java.time.Period;

public class Student {

    // Fields
    private Integer studentId;
    private Integer userId;
    private LocalDate dateOfBirth;
    private String gradeLevel;
    private String guardianPhone;
    private StudentStatus studentStatus;
    private LocalDate enrolledAt;


    // Constructor for new students
    public Student(Integer userId, LocalDate dateOfBirth,
                   String gradeLevel, String guardianPhone) {

        setUserId(userId);
        setDateOfBirth(dateOfBirth);
        setGradeLevel(gradeLevel);
        setGuardianPhone(guardianPhone);

        this.studentStatus = StudentStatus.ACTIVE;
        this.enrolledAt = LocalDate.now();
    }


    // Constructor for database mapping
    public Student(Integer studentId, Integer userId,
                   LocalDate dateOfBirth, String gradeLevel,
                   String guardianPhone, StudentStatus studentStatus,
                   LocalDate enrolledAt) {

        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException("Invalid student ID.");
        }

        this.studentId = studentId;

        setUserId(userId);
        setDateOfBirth(dateOfBirth);
        setGradeLevel(gradeLevel);
        setGuardianPhone(guardianPhone);
        setStudentStatus(studentStatus);

        validateEnrolledAt(enrolledAt);
        this.enrolledAt = enrolledAt;
    }


    // Getters
    public Integer getStudentId() {
        return studentId;
    }

    public Integer getUserId() {
        return userId;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getGradeLevel() {
        return gradeLevel;
    }

    public String getGuardianPhone() {
        return guardianPhone;
    }

    public StudentStatus getStudentStatus() {
        return studentStatus;
    }

    public LocalDate getEnrolledAt() {
        return enrolledAt;
    }


    // Setters
    public void setUserId(Integer userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        this.userId = userId;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        if (dateOfBirth == null || !dateOfBirth.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid date of birth.");
        }

        this.dateOfBirth = dateOfBirth;
    }

    public void setGradeLevel(String gradeLevel) {
        if (gradeLevel == null || gradeLevel.isBlank()
                || gradeLevel.trim().length() > 30) {
            throw new IllegalArgumentException("Invalid grade level.");
        }

        this.gradeLevel = gradeLevel.trim();
    }

    public void setGuardianPhone(String guardianPhone) {
        validatePhone(guardianPhone);
        this.guardianPhone = guardianPhone.trim();
    }

    public void setStudentStatus(StudentStatus studentStatus) {
        if (studentStatus == null) {
            throw new IllegalArgumentException("Student status cannot be null.");
        }

        this.studentStatus = studentStatus;
    }


    // Phone Validation
    private void validatePhone(String phone) {

        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Guardian phone cannot be empty.");
        }

        String trimmedPhone = phone.trim();

        if (trimmedPhone.length() > 20) {
            throw new IllegalArgumentException(
                    "Guardian phone cannot exceed 20 characters.");
        }

        int digitCount = 0;

        for (int i = 0; i < trimmedPhone.length(); i++) {

            char character = trimmedPhone.charAt(i);

            if (Character.isDigit(character)) {
                digitCount++;
            } else if (character != '+' && character != '-'
                    && character != ' ' && character != '('
                    && character != ')') {

                throw new IllegalArgumentException(
                        "Guardian phone contains invalid characters.");
            }
        }

        if (digitCount < 7 || digitCount > 15) {
            throw new IllegalArgumentException(
                    "Guardian phone must contain between 7 and 15 digits.");
        }
    }


    // Enrollment Date Validation
    private void validateEnrolledAt(LocalDate enrolledAt) {

        if (enrolledAt == null || enrolledAt.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid enrollment date.");
        }
    }


    // Business Methods
    public boolean isActive() {
        return studentStatus == StudentStatus.ACTIVE;
    }

    public int getAge() {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }


    // Object Methods
    @Override
    public String toString() {
        return "Student{" +
                "studentId=" + studentId +
                ", userId=" + userId +
                ", dateOfBirth=" + dateOfBirth +
                ", gradeLevel='" + gradeLevel + '\'' +
                ", guardianPhone='" + guardianPhone + '\'' +
                ", studentStatus=" + studentStatus +
                ", enrolledAt=" + enrolledAt +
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

        Student student = (Student) obj;

        return studentId != null && studentId.equals(student.studentId);
    }

    @Override
    public int hashCode() {
        return studentId == null
                ? System.identityHashCode(this)
                : studentId.hashCode();
    }
}