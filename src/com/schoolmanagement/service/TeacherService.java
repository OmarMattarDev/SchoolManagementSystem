package com.schoolmanagement.service;

import com.schoolmanagement.dao.TeacherDAO;
import com.schoolmanagement.model.Teacher;
import com.schoolmanagement.model.enums.TeacherStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TeacherService {

    // Fields
    private final TeacherDAO teacherDAO;


    // Constructor
    public TeacherService(Connection connection) {
        this.teacherDAO = new TeacherDAO(connection);
    }


    // Create Teacher Profile
    public Teacher createTeacher(Teacher teacher) throws SQLException {

        if (teacher == null) {
            throw new IllegalArgumentException("Teacher cannot be null.");
        }

        if (teacherDAO.findByUserId(teacher.getUserId()).isPresent()) {
            throw new IllegalStateException(
                    "A teacher profile already exists for user ID: "
                            + teacher.getUserId());
        }

        Integer generatedId = teacherDAO.insert(teacher);

        return new Teacher(
                generatedId,
                teacher.getUserId(),
                teacher.getSpecialization(),
                teacher.getSalary(),
                teacher.getHireDate(),
                teacher.getTeacherStatus()
        );
    }


    // Get By ID
    public Teacher getTeacherById(Integer teacherId) throws SQLException {

        return teacherDAO.findById(teacherId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Teacher not found with ID: " + teacherId));
    }


    // Get By User ID
    public Optional<Teacher> findByUserId(Integer userId) throws SQLException {
        return teacherDAO.findByUserId(userId);
    }


    // Get All Teachers
    public List<Teacher> getAllTeachers() throws SQLException {
        return teacherDAO.findAll();
    }


    // Filter & Sort via Stream API
    public List<Teacher> getTeachersBySpecialization(
            String specialization) throws SQLException {

        if (specialization == null || specialization.isBlank()) {
            throw new IllegalArgumentException("Specialization cannot be empty.");
        }

        String normalizedSpec = specialization.trim();

        return teacherDAO.findAll()
                .stream()
                .filter(teacher -> teacher.getSpecialization()
                        .equalsIgnoreCase(normalizedSpec))
                .sorted(Comparator.comparing(Teacher::getSalary).reversed())
                .collect(Collectors.toList());
    }

    public List<Teacher> getTeachersByStatus(TeacherStatus status) throws SQLException {

        if (status == null) {
            throw new IllegalArgumentException("Teacher status cannot be null.");
        }

        return teacherDAO.findAll()
                .stream()
                .filter(teacher -> teacher.getTeacherStatus() == status)
                .sorted(Comparator.comparing(Teacher::getTeacherId))
                .collect(Collectors.toList());
    }

    public List<Teacher> getTeachersSortedBySalaryDesc() throws SQLException {

        return teacherDAO.findAll()
                .stream()
                .sorted(Comparator.comparing(Teacher::getSalary).reversed())
                .collect(Collectors.toList());
    }


    // Update Teacher
    public boolean updateTeacher(Teacher teacher) throws SQLException {

        if (teacher == null || teacher.getTeacherId() == null) {
            throw new IllegalArgumentException("Invalid teacher.");
        }

        getTeacherById(teacher.getTeacherId());
        return teacherDAO.update(teacher);
    }


    // Change Teacher Status
    public boolean changeTeacherStatus(Integer teacherId,
                                       TeacherStatus newStatus) throws SQLException {

        if (newStatus == null) {
            throw new IllegalArgumentException("Teacher status cannot be null.");
        }

        Teacher existingTeacher = getTeacherById(teacherId);

        if (existingTeacher.getTeacherStatus() == newStatus) {
            return false;
        }

        return teacherDAO.updateStatus(teacherId, newStatus);
    }


    // Delete Teacher
    public boolean deleteTeacher(Integer teacherId) throws SQLException {

        getTeacherById(teacherId);
        return teacherDAO.delete(teacherId);
    }
}