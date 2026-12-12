package com.schoolmanagement.report;

import com.schoolmanagement.model.Attendance;
import com.schoolmanagement.model.enums.AttendanceStatus;
import com.schoolmanagement.service.AttendanceService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AttendanceReport {

    // Fields
    private final AttendanceService attendanceService;


    // Constructor
    public AttendanceReport(Connection connection) {
        this.attendanceService = new AttendanceService(connection);
    }


    // Total Attendance Records Count
    public int getTotalAttendanceRecords() throws SQLException {
        return attendanceService.getAllAttendance().size();
    }


    // Attendance Counts Grouped By Status
    public Map<AttendanceStatus, Long> getAttendanceCountsByStatus() throws SQLException {

        Map<AttendanceStatus, Long> counts = attendanceService.getAllAttendance()
                .stream()
                .collect(Collectors.groupingBy(
                        Attendance::getAttendanceStatus,
                        () -> new EnumMap<>(AttendanceStatus.class),
                        Collectors.counting()
                ));

        for (AttendanceStatus status : AttendanceStatus.values()) {
            counts.putIfAbsent(status, 0L);
        }

        return counts;
    }


    // Overall Attendance Rate Percentage (%)
    public BigDecimal getOverallAttendanceRate() throws SQLException {

        List<Attendance> records = attendanceService.getAllAttendance();

        if (records.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        long attendedCount = records.stream()
                .filter(Attendance::isPresent)
                .count();

        return BigDecimal.valueOf(attendedCount * 100.0)
                .divide(BigDecimal.valueOf(records.size()),
                        2, RoundingMode.HALF_UP);
    }


    // Formatted Summary Report
    public String generateSummary() throws SQLException {

        Map<AttendanceStatus, Long> statusCounts = getAttendanceCountsByStatus();

        StringBuilder report = new StringBuilder();
        report.append("=== ATTENDANCE REPORT ===\n");
        report.append("Total Records: ").append(getTotalAttendanceRecords()).append("\n");
        report.append("Counts by Status: ").append(statusCounts).append("\n");
        report.append("Overall Attendance Rate: ")
                .append(getOverallAttendanceRate()).append("%\n");

        return report.toString();
    }
}