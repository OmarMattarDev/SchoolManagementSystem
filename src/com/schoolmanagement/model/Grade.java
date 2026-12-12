package com.schoolmanagement.model;

import com.schoolmanagement.model.enums.ExamType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Grade {

    // Fields
    private Integer gradeId;
    private Integer studentId;
    private Integer subjectId;
    private ExamType examType;
    private BigDecimal score;
    private String remarks;
    private LocalDateTime recordedAt;


    // Constructor for new grades
    public Grade(Integer studentId, Integer subjectId,
                 ExamType examType, BigDecimal score, String remarks) {

        setStudentId(studentId);
        setSubjectId(subjectId);
        setExamType(examType);
        setScore(score);
        setRemarks(remarks);

        this.recordedAt = LocalDateTime.now();
    }


    // Constructor for database mapping
    public Grade(Integer gradeId, Integer studentId,
                 Integer subjectId, ExamType examType,
                 BigDecimal score, String remarks,
                 LocalDateTime recordedAt) {

        if (gradeId == null || gradeId <= 0) {
            throw new IllegalArgumentException("Invalid grade ID.");
        }

        this.gradeId = gradeId;

        setStudentId(studentId);
        setSubjectId(subjectId);
        setExamType(examType);
        setScore(score);
        setRemarks(remarks);

        validateRecordedAt(recordedAt);
        this.recordedAt = recordedAt;
    }


    // Getters
    public Integer getGradeId() {
        return gradeId;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public Integer getSubjectId() {
        return subjectId;
    }

    public ExamType getExamType() {
        return examType;
    }

    public BigDecimal getScore() {
        return score;
    }

    public String getRemarks() {
        return remarks;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }


    // Setters
    public void setStudentId(Integer studentId) {
        validateId(studentId, "Student ID");
        this.studentId = studentId;
    }

    public void setSubjectId(Integer subjectId) {
        validateId(subjectId, "Subject ID");
        this.subjectId = subjectId;
    }

    public void setExamType(ExamType examType) {
        if (examType == null) {
            throw new IllegalArgumentException("Exam type cannot be null.");
        }

        this.examType = examType;
    }

    public void setScore(BigDecimal score) {
        validateScore(score);
        this.score = score;
    }

    public void setRemarks(String remarks) {

        if (remarks != null && remarks.trim().length() > 255) {
            throw new IllegalArgumentException(
                    "Remarks cannot exceed 255 characters.");
        }

        this.remarks = remarks == null || remarks.isBlank()
                ? null : remarks.trim();
    }


    // ID Validation
    private void validateId(Integer id, String fieldName) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid " + fieldName + ".");
        }
    }


    // Score Validation
    private void validateScore(BigDecimal score) {

        if (score == null || score.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Score cannot be negative or null.");
        }

        if (score.compareTo(new BigDecimal("999.99")) > 0
                || score.scale() > 2) {
            throw new IllegalArgumentException(
                    "Score must fit DECIMAL(5,2).");
        }
    }


    // Recording Date Validation
    private void validateRecordedAt(LocalDateTime recordedAt) {

        if (recordedAt == null || recordedAt.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Invalid recording date.");
        }
    }


    // Object Methods
    @Override
    public String toString() {
        return "Grade{" +
                "gradeId=" + gradeId +
                ", studentId=" + studentId +
                ", subjectId=" + subjectId +
                ", examType=" + examType +
                ", score=" + score +
                ", remarks='" + remarks + '\'' +
                ", recordedAt=" + recordedAt +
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

        Grade grade = (Grade) obj;

        return gradeId != null && gradeId.equals(grade.gradeId);
    }

    @Override
    public int hashCode() {
        return gradeId == null
                ? System.identityHashCode(this)
                : gradeId.hashCode();
    }
}