package com.schoolmanagement.service;

import com.schoolmanagement.dao.GradeDAO;
import com.schoolmanagement.model.Grade;
import com.schoolmanagement.model.enums.ExamType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class GradeService {

    // Fields
    private final GradeDAO gradeDAO;


    // Constructor
    public GradeService(Connection connection) {
        this.gradeDAO = new GradeDAO(connection);
    }


    // Record Grade (Validates against Subject maxScore passed in)
    public Grade recordGrade(Grade grade, BigDecimal subjectMaxScore) throws SQLException {

        if (grade == null) {
            throw new IllegalArgumentException("Grade cannot be null.");
        }

        validateScoreAgainstMax(grade.getScore(), subjectMaxScore);

        Optional<Grade> duplicate = gradeDAO.findByStudentSubjectAndExam(
                grade.getStudentId(),
                grade.getSubjectId(),
                grade.getExamType()
        );

        if (duplicate.isPresent()) {
            throw new IllegalStateException(
                    "Grade already recorded for student ID " + grade.getStudentId()
                            + ", subject ID " + grade.getSubjectId()
                            + ", exam type " + grade.getExamType() + ".");
        }

        Integer generatedId = gradeDAO.insert(grade);

        return new Grade(
                generatedId,
                grade.getStudentId(),
                grade.getSubjectId(),
                grade.getExamType(),
                grade.getScore(),
                grade.getRemarks(),
                grade.getRecordedAt()
        );
    }


    // Get By ID
    public Grade getGradeById(Integer gradeId) throws SQLException {

        return gradeDAO.findById(gradeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Grade not found with ID: " + gradeId));
    }


    // Get Grades By Student
    public List<Grade> getGradesByStudent(Integer studentId) throws SQLException {
        return gradeDAO.findByStudentId(studentId);
    }


    // Get Grades By Subject
    public List<Grade> getGradesBySubject(Integer subjectId) throws SQLException {
        return gradeDAO.findBySubjectId(subjectId);
    }


    // Get All Grades
    public List<Grade> getAllGrades() throws SQLException {
        return gradeDAO.findAll();
    }


    // Calculate Student Average Score via Stream API
    public BigDecimal calculateStudentAverage(Integer studentId) throws SQLException {

        List<Grade> grades = gradeDAO.findByStudentId(studentId);

        if (grades.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal total = grades.stream()
                .map(Grade::getScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total.divide(
                BigDecimal.valueOf(grades.size()), 2, RoundingMode.HALF_UP);
    }


    // Calculate Subject Average Score via Stream API
    public BigDecimal calculateSubjectAverage(Integer subjectId) throws SQLException {

        List<Grade> grades = gradeDAO.findBySubjectId(subjectId);

        if (grades.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal total = grades.stream()
                .map(Grade::getScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total.divide(
                BigDecimal.valueOf(grades.size()), 2, RoundingMode.HALF_UP);
    }


    // Get Top Performing Student IDs in a Subject via Stream API
    public List<Integer> getTopStudentIdsBySubject(
            Integer subjectId, int limit) throws SQLException {

        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be positive.");
        }

        Map<Integer, Double> studentAverages = gradeDAO.findBySubjectId(subjectId)
                .stream()
                .collect(Collectors.groupingBy(
                        Grade::getStudentId,
                        Collectors.averagingDouble(g -> g.getScore().doubleValue())
                ));

        return studentAverages.entrySet()
                .stream()
                .sorted(Map.Entry.<Integer, Double>comparingByValue(
                        Comparator.reverseOrder()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }


    // Update Grade
    public boolean updateGrade(Grade grade, BigDecimal subjectMaxScore) throws SQLException {

        if (grade == null || grade.getGradeId() == null) {
            throw new IllegalArgumentException("Invalid grade.");
        }

        validateScoreAgainstMax(grade.getScore(), subjectMaxScore);
        getGradeById(grade.getGradeId());

        return gradeDAO.update(grade);
    }


    // Delete Grade
    public boolean deleteGrade(Integer gradeId) throws SQLException {

        getGradeById(gradeId);
        return gradeDAO.delete(gradeId);
    }


    // Max Score Validation
    private void validateScoreAgainstMax(BigDecimal score, BigDecimal maxScore) {

        if (maxScore == null || maxScore.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Subject max score must be positive.");
        }

        if (score.compareTo(maxScore) > 0) {
            throw new IllegalArgumentException(
                    "Score (" + score + ") cannot exceed subject maximum score ("
                            + maxScore + ").");
        }
    }
}