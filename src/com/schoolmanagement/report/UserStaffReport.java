package com.schoolmanagement.report;

import com.schoolmanagement.model.Teacher;
import com.schoolmanagement.model.User;
import com.schoolmanagement.model.enums.AccountStatus;
import com.schoolmanagement.model.enums.UserRole;
import com.schoolmanagement.service.TeacherService;
import com.schoolmanagement.service.UserService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class UserStaffReport {

    // Fields
    private final UserService userService;
    private final TeacherService teacherService;


    // Constructor
    public UserStaffReport(Connection connection) {
        this.userService = new UserService(connection);
        this.teacherService = new TeacherService(connection);
    }


    // Total Users Count
    public int getTotalUsersCount() throws SQLException {
        return userService.getAllUsers().size();
    }


    // User Counts Grouped By Role
    public Map<UserRole, Long> getUserCountsByRole() throws SQLException {

        Map<UserRole, Long> counts = userService.getAllUsers()
                .stream()
                .collect(Collectors.groupingBy(
                        User::getRole,
                        () -> new EnumMap<>(UserRole.class),
                        Collectors.counting()
                ));

        for (UserRole role : UserRole.values()) {
            counts.putIfAbsent(role, 0L);
        }

        return counts;
    }


    // User Counts Grouped By Account Status
    public Map<AccountStatus, Long> getUserCountsByStatus() throws SQLException {

        Map<AccountStatus, Long> counts = userService.getAllUsers()
                .stream()
                .collect(Collectors.groupingBy(
                        User::getAccountStatus,
                        () -> new EnumMap<>(AccountStatus.class),
                        Collectors.counting()
                ));

        for (AccountStatus status : AccountStatus.values()) {
            counts.putIfAbsent(status, 0L);
        }

        return counts;
    }


    // Active Teachers Count
    public long getActiveTeachersCount() throws SQLException {

        return teacherService.getAllTeachers()
                .stream()
                .filter(Teacher::isActive)
                .count();
    }


    // Average Salary of Active Teachers
    public BigDecimal getAverageActiveTeacherSalary() throws SQLException {

        List<Teacher> activeTeachers = teacherService.getAllTeachers()
                .stream()
                .filter(Teacher::isActive)
                .collect(Collectors.toList());

        if (activeTeachers.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal totalSalary = activeTeachers.stream()
                .map(Teacher::getSalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totalSalary.divide(
                BigDecimal.valueOf(activeTeachers.size()),
                2,
                RoundingMode.HALF_UP
        );
    }


    // Formatted Summary Report
    public String generateSummary() throws SQLException {

        Map<UserRole, Long> roleCounts = getUserCountsByRole();
        Map<AccountStatus, Long> statusCounts = getUserCountsByStatus();

        StringBuilder report = new StringBuilder();
        report.append("=== USER & STAFF REPORT ===\n");
        report.append("Total Users: ").append(getTotalUsersCount()).append("\n");
        report.append("Users by Role: ").append(roleCounts).append("\n");
        report.append("Users by Status: ").append(statusCounts).append("\n");
        report.append("Active Teachers: ").append(getActiveTeachersCount()).append("\n");
        report.append("Average Active Teacher Salary: $")
                .append(getAverageActiveTeacherSalary()).append("\n");

        return report.toString();
    }
}