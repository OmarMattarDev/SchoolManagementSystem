package com.schoolmanagement.model;

import java.math.BigDecimal;
import java.util.Locale;

public class Subject {

    // Fields
    private Integer subjectId;
    private String subjectCode;
    private String subjectName;
    private BigDecimal maxScore;
    private String description;
    private boolean active;


    // Constructor for new subjects
    public Subject(String subjectCode, String subjectName,
                   BigDecimal maxScore, String description) {

        setSubjectCode(subjectCode);
        setSubjectName(subjectName);
        setMaxScore(maxScore);
        setDescription(description);

        this.active = true;
    }


    // Constructor for database mapping
    public Subject(Integer subjectId, String subjectCode,
                   String subjectName, BigDecimal maxScore,
                   String description, boolean active) {

        if (subjectId == null || subjectId <= 0) {
            throw new IllegalArgumentException("Invalid subject ID.");
        }

        this.subjectId = subjectId;

        setSubjectCode(subjectCode);
        setSubjectName(subjectName);
        setMaxScore(maxScore);
        setDescription(description);

        this.active = active;
    }


    // Getters
    public Integer getSubjectId() {
        return subjectId;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return active;
    }


    // Setters
    public void setSubjectCode(String subjectCode) {
        if (subjectCode == null || subjectCode.isBlank()
                || subjectCode.trim().length() > 20) {
            throw new IllegalArgumentException("Invalid subject code.");
        }

        this.subjectCode = subjectCode.trim().toUpperCase(Locale.ROOT);
    }

    public void setSubjectName(String subjectName) {
        if (subjectName == null || subjectName.isBlank()
                || subjectName.trim().length() > 100) {
            throw new IllegalArgumentException("Invalid subject name.");
        }

        this.subjectName = subjectName.trim();
    }

    public void setMaxScore(BigDecimal maxScore) {
        validateMaxScore(maxScore);
        this.maxScore = maxScore;
    }

    public void setDescription(String description) {

        if (description != null && description.trim().length() > 255) {
            throw new IllegalArgumentException(
                    "Description cannot exceed 255 characters.");
        }

        this.description = description == null || description.isBlank()
                ? null : description.trim();
    }

    public void setActive(boolean active) {
        this.active = active;
    }


    // Maximum Score Validation
    private void validateMaxScore(BigDecimal maxScore) {

        if (maxScore == null || maxScore.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Maximum score must be positive.");
        }

        if (maxScore.compareTo(new BigDecimal("999.99")) > 0
                || maxScore.scale() > 2) {
            throw new IllegalArgumentException(
                    "Maximum score must fit DECIMAL(5,2).");
        }
    }


    // Object Methods
    @Override
    public String toString() {
        return "Subject{" +
                "subjectId=" + subjectId +
                ", subjectCode='" + subjectCode + '\'' +
                ", subjectName='" + subjectName + '\'' +
                ", maxScore=" + maxScore +
                ", description='" + description + '\'' +
                ", active=" + active +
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

        Subject subject = (Subject) obj;

        return subjectId != null && subjectId.equals(subject.subjectId);
    }

    @Override
    public int hashCode() {
        return subjectId == null
                ? System.identityHashCode(this)
                : subjectId.hashCode();
    }
}