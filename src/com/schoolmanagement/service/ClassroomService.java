package com.schoolmanagement.service;

import com.schoolmanagement.dao.ClassroomDAO;
import com.schoolmanagement.model.Classroom;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ClassroomService {

    // Fields
    private final ClassroomDAO classroomDAO;


    // Constructor
    public ClassroomService(Connection connection) {
        this.classroomDAO = new ClassroomDAO(connection);
    }


    // Create Classroom
    public Classroom createClassroom(Classroom classroom) throws SQLException {

        if (classroom == null) {
            throw new IllegalArgumentException("Classroom cannot be null.");
        }

        Optional<Classroom> duplicate = classroomDAO.findByNameAndYear(
                classroom.getClassroomName(), classroom.getAcademicYear());

        if (duplicate.isPresent()) {
            throw new IllegalStateException(
                    "Classroom '" + classroom.getClassroomName()
                            + "' already exists for academic year '"
                            + classroom.getAcademicYear() + "'.");
        }

        Integer generatedId = classroomDAO.insert(classroom);

        return new Classroom(
                generatedId,
                classroom.getClassroomName(),
                classroom.getAcademicYear(),
                classroom.getCapacity(),
                classroom.isActive()
        );
    }


    // Get By ID
    public Classroom getClassroomById(Integer classroomId) throws SQLException {

        return classroomDAO.findById(classroomId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Classroom not found with ID: " + classroomId));
    }


    // Get All Classrooms
    public List<Classroom> getAllClassrooms() throws SQLException {
        return classroomDAO.findAll();
    }


    // Filter & Sort via Stream API
    public List<Classroom> getActiveClassrooms() throws SQLException {

        return classroomDAO.findAll()
                .stream()
                .filter(Classroom::isActive)
                .sorted(Comparator.comparing(Classroom::getAcademicYear)
                        .thenComparing(Classroom::getClassroomName))
                .collect(Collectors.toList());
    }

    public List<Classroom> getClassroomsByAcademicYear(
            String academicYear) throws SQLException {

        if (academicYear == null || academicYear.isBlank()) {
            throw new IllegalArgumentException("Academic year cannot be empty.");
        }

        String normalizedYear = academicYear.trim();

        return classroomDAO.findAll()
                .stream()
                .filter(classroom -> classroom.getAcademicYear()
                        .equalsIgnoreCase(normalizedYear))
                .sorted(Comparator.comparing(Classroom::getClassroomName))
                .collect(Collectors.toList());
    }


    // Update Classroom
    public boolean updateClassroom(Classroom classroom) throws SQLException {

        if (classroom == null || classroom.getClassroomId() == null) {
            throw new IllegalArgumentException("Invalid classroom.");
        }

        Classroom existingClassroom = getClassroomById(classroom.getClassroomId());

        Optional<Classroom> duplicate = classroomDAO.findByNameAndYear(
                classroom.getClassroomName(), classroom.getAcademicYear());

        if (duplicate.isPresent()
                && !duplicate.get().getClassroomId().equals(existingClassroom.getClassroomId())) {
            throw new IllegalStateException(
                    "Classroom '" + classroom.getClassroomName()
                            + "' already exists for academic year '"
                            + classroom.getAcademicYear() + "'.");
        }

        return classroomDAO.update(classroom);
    }


    // Activate / Deactivate Classroom
    public boolean setClassroomActiveStatus(Integer classroomId,
                                            boolean active) throws SQLException {

        Classroom existingClassroom = getClassroomById(classroomId);

        if (existingClassroom.isActive() == active) {
            return false;
        }

        return classroomDAO.updateActiveStatus(classroomId, active);
    }


    // Delete Classroom
    public boolean deleteClassroom(Integer classroomId) throws SQLException {

        getClassroomById(classroomId);
        return classroomDAO.delete(classroomId);
    }
}