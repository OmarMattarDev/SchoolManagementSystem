package com.schoolmanagement.report;

import com.schoolmanagement.model.Grade;
import com.schoolmanagement.model.Subject;
import com.schoolmanagement.service.GradeService;
import com.schoolmanagement.service.SubjectService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AcademicPerformanceReport {

    // Fields
    private final GradeService gradeService;
    private final SubjectService subjectService;


    // Constructor
    public AcademicPerformanceReport(Connection connection) {
        this.gradeService = new GradeService(connection);
        this.subjectService = new SubjectService(connection);
    }


    // Overall Average Score Across All Grades
    public BigDecimal getOverallAverageScore() throws SQLException {

        List<Grade> grades = gradeService.getAllGrades();

        if (grades.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal total = grades.stream()
                .map(Grade::getScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total.divide(
                BigDecimal.valueOf(grades.size()), 2, RoundingMode.HALF_UP);
    }


    // Average Score Per Subject Name
    public Map<String, BigDecimal> getAverageScorePerSubject() throws SQLException {

        List<Subject> subjects = subjectService.getAllSubjects();
        List<Grade> grades = gradeService.getAllGrades();

        Map<Integer, List<Grade>> gradesBySubject = grades.stream()
                .collect(Collectors.groupingBy(Grade::getSubjectId));

        Map<String, BigDecimal> averages = new LinkedHashMap<>();

        for (Subject subject : subjects) {
            List<Grade> subjectGrades = gradesBySubject.getOrDefault(
                    subject.getSubjectId(), List.of());

            if (subjectGrades.isEmpty()) {
                averages.put(subject.getSubjectName(),
                        BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            } else {
                BigDecimal sum = subjectGrades.stream()
                        .map(Grade::getScore)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal avg = sum.divide(
                        BigDecimal.valueOf(subjectGrades.size()),
                        2,
                        RoundingMode.HALF_UP
                );
                averages.put(subject.getSubjectName(), avg);
            }
        }

        return averages;
    }


    // Pass Count (Score >= 50% of Subject Max Score)
    public long getPassingGradesCount() throws SQLException {

        Map<Integer, BigDecimal> maxScoreMap = getSubjectMaxScoreMap();

        return gradeService.getAllGrades()
                .stream()
                .filter(grade -> isPassingGrade(grade, maxScoreMap))
                .count();
    }


    // Fail Count (Score < 50% of Subject Max Score)
    public long getFailingGradesCount() throws SQLException {

        Map<Integer, BigDecimal> maxScoreMap = getSubjectMaxScoreMap();

        return gradeService.getAllGrades()
                .stream()
                .filter(grade -> !isPassingGrade(grade, maxScoreMap))
                .count();
    }


    // Top Scoring Student IDs Ranked by Overall Average
    public List<Map.Entry<Integer, BigDecimal>> getTopPerformingStudents(
            int limit) throws SQLException {

        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be positive.");
        }

        Map<Integer, List<Grade>> gradesByStudent = gradeService.getAllGrades()
                .stream()
                .collect(Collectors.groupingBy(Grade::getStudentId));

        return gradesByStudent.entrySet()
                .stream()
                .map(entry -> {
                    List<Grade> studentGrades = entry.getValue();
                    BigDecimal sum = studentGrades.stream()
                            .map(Grade::getScore)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal avg = sum.divide(
                            BigDecimal.valueOf(studentGrades.size()),
                            2,
                            RoundingMode.HALF_UP
                    );
                    return Map.entry(entry.getKey(), avg);
                })
                .sorted(Map.Entry.<Integer, BigDecimal>comparingByValue(
                        Comparator.reverseOrder()))
                .limit(limit)
                .collect(Collectors.toList());
    }


    // Helper: Map Subject ID to Max Score
    private Map<Integer, BigDecimal> getSubjectMaxScoreMap() throws SQLException {

        return subjectService.getAllSubjects()
                .stream()
                .collect(Collectors.toMap(
                        Subject::getSubjectId,
                        Subject::getMaxScore
                ));
    }


    // Helper: Check if Grade >= 50% of Subject Max Score
    private boolean isPassingGrade(Grade grade,
                                   Map<Integer, BigDecimal> maxScoreMap) {

        BigDecimal maxScore = maxScoreMap.get(grade.getSubjectId());
        if (maxScore == null) {
            return false;
        }

        BigDecimal passingThreshold = maxScore.multiply(new BigDecimal("0.50"));
        return grade.getScore().compareTo(passingThreshold) >= 0;
    }


    // Formatted Summary Report
    public String generateSummary(int topStudentsLimit) throws SQLException {

        StringBuilder report = new StringBuilder();
        report.append("=== ACADEMIC PERFORMANCE REPORT ===\n");
        report.append("Overall Average Score: ")
                .append(getOverallAverageScore()).append("\n");
        report.append("Passing Grades: ").append(getPassingGradesCount())
                .append(" | Failing Grades: ").append(getFailingGradesCount())
                .append("\n");
        report.append("Average Score Per Subject: ")
                .append(getAverageScorePerSubject()).append("\n");
        report.append("Top Performing Students (StudentID=Average): ")
                .append(getTopPerformingStudents(topStudentsLimit)).append("\n");

        return report.toString();
    }
}