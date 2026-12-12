package com.schoolmanagement.report;

import com.schoolmanagement.model.Classroom;
import com.schoolmanagement.model.Enrollment;
import com.schoolmanagement.model.Student;
import com.schoolmanagement.model.enums.StudentStatus;
import com.schoolmanagement.service.ClassroomService;
import com.schoolmanagement.service.EnrollmentService;
import com.schoolmanagement.service.StudentService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StudentEnrollmentReport {

    // Fields
    private final StudentService studentService;
    private final ClassroomService classroomService;
    private final EnrollmentService enrollmentService;


    // Constructor
    public StudentEnrollmentReport(Connection connection) {
        this.studentService = new StudentService(connection);
        this.classroomService = new ClassroomService(connection);
        this.enrollmentService = new EnrollmentService(connection);
    }


    // Total Students Count
    public int getTotalStudentsCount() throws SQLException {
        return studentService.getAllStudents().size();
    }


    // Student Counts Grouped By Status
    public Map<StudentStatus, Long> getStudentCountsByStatus() throws SQLException {

        Map<StudentStatus, Long> counts = studentService.getAllStudents()
                .stream()
                .collect(Collectors.groupingBy(
                        Student::getStudentStatus,
                        () -> new EnumMap<>(StudentStatus.class),
                        Collectors.counting()
                ));

        for (StudentStatus status : StudentStatus.values()) {
            counts.putIfAbsent(status, 0L);
        }

        return counts;
    }


    // Active Enrollments Count Per Classroom Name
    public Map<String, Long> getActiveEnrollmentsPerClassroom() throws SQLException {

        List<Classroom> classrooms = classroomService.getAllClassrooms();
        List<Enrollment> allEnrollments = enrollmentService.getAllEnrollments();

        Map<Integer, Long> activeCountById = allEnrollments.stream()
                .filter(Enrollment::isActive)
                .collect(Collectors.groupingBy(
                        Enrollment::getClassroomId,
                        Collectors.counting()
                ));

        Map<String, Long> result = new LinkedHashMap<>();

        for (Classroom classroom : classrooms) {
            String label = classroom.getClassroomName()
                    + " (" + classroom.getAcademicYear() + ")";
            long count = activeCountById.getOrDefault(
                    classroom.getClassroomId(), 0L);
            result.put(label, count);
        }

        return result;
    }


    // Classroom Occupancy Rate (%) Per Classroom
    public Map<String, BigDecimal> getClassroomOccupancyRates() throws SQLException {

        List<Classroom> classrooms = classroomService.getAllClassrooms();
        List<Enrollment> allEnrollments = enrollmentService.getAllEnrollments();

        Map<Integer, Long> activeCountById = allEnrollments.stream()
                .filter(Enrollment::isActive)
                .collect(Collectors.groupingBy(
                        Enrollment::getClassroomId,
                        Collectors.counting()
                ));

        Map<String, BigDecimal> occupancyRates = new LinkedHashMap<>();

        for (Classroom classroom : classrooms) {
            String label = classroom.getClassroomName()
                    + " (" + classroom.getAcademicYear() + ")";
            long enrolled = activeCountById.getOrDefault(
                    classroom.getClassroomId(), 0L);

            BigDecimal rate = BigDecimal.valueOf(enrolled * 100.0)
                    .divide(BigDecimal.valueOf(classroom.getCapacity()),
                            2, RoundingMode.HALF_UP);

            occupancyRates.put(label, rate);
        }

        return occupancyRates;
    }


    // Formatted Summary Report
    public String generateSummary() throws SQLException {

        Map<StudentStatus, Long> statusCounts = getStudentCountsByStatus();
        Map<String, Long> enrollmentsPerClass = getActiveEnrollmentsPerClassroom();
        Map<String, BigDecimal> occupancyRates = getClassroomOccupancyRates();

        StringBuilder report = new StringBuilder();
        report.append("=== STUDENT & ENROLLMENT REPORT ===\n");
        report.append("Total Students: ").append(getTotalStudentsCount()).append("\n");
        report.append("Students by Status: ").append(statusCounts).append("\n");
        report.append("Classroom Occupancy:\n");

        for (Map.Entry<String, Long> entry : enrollmentsPerClass.entrySet()) {
            String classroomLabel = entry.getKey();
            long count = entry.getValue();
            BigDecimal rate = occupancyRates.get(classroomLabel);

            report.append("  - ").append(classroomLabel)
                    .append(": ").append(count).append(" active students (")
                    .append(rate).append("% full)\n");
        }

        return report.toString();
    }
}