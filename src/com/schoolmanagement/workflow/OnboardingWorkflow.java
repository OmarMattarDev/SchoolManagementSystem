package com.schoolmanagement.workflow;

import com.schoolmanagement.model.Student;
import com.schoolmanagement.model.Teacher;
import com.schoolmanagement.model.User;
import com.schoolmanagement.model.enums.UserRole;
import com.schoolmanagement.service.StudentService;
import com.schoolmanagement.service.TeacherService;
import com.schoolmanagement.service.UserService;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

public class OnboardingWorkflow {

    // Fields
    private final WorkflowTransaction transaction;
    private final UserService userService;
    private final StudentService studentService;
    private final TeacherService teacherService;


    // Constructor
    public OnboardingWorkflow(Connection connection) {
        this.transaction = new WorkflowTransaction(connection);
        this.userService = new UserService(connection);
        this.studentService = new StudentService(connection);
        this.teacherService = new TeacherService(connection);
    }


    // Register User + Student Profile Atomically
    public Student registerStudentAccount(User user, LocalDate dateOfBirth,
                                          String gradeLevel,
                                          String guardianPhone) throws SQLException {

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }

        if (user.getRole() != UserRole.STUDENT) {
            throw new IllegalArgumentException(
                    "User role must be STUDENT to create a student profile.");
        }

        if (!user.isActive()) {
            throw new IllegalArgumentException(
                    "User account must be ACTIVE to create a profile.");
        }

        return transaction.execute(() -> {
            User createdUser = userService.registerUser(user);

            Student newStudent = new Student(
                    createdUser.getUserId(),
                    dateOfBirth,
                    gradeLevel,
                    guardianPhone
            );

            return studentService.createStudent(newStudent);
        });
    }


    // Register User + Teacher Profile Atomically
    public Teacher registerTeacherAccount(User user, String specialization,
                                          BigDecimal salary,
                                          LocalDate hireDate) throws SQLException {

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }

        if (user.getRole() != UserRole.TEACHER) {
            throw new IllegalArgumentException(
                    "User role must be TEACHER to create a teacher profile.");
        }

        if (!user.isActive()) {
            throw new IllegalArgumentException(
                    "User account must be ACTIVE to create a profile.");
        }

        return transaction.execute(() -> {
            User createdUser = userService.registerUser(user);

            Teacher newTeacher = new Teacher(
                    createdUser.getUserId(),
                    specialization,
                    salary,
                    hireDate
            );

            return teacherService.createTeacher(newTeacher);
        });
    }
}