package com.schoolmanagement.service;

import com.schoolmanagement.dao.TeacherSubjectDAO;
import com.schoolmanagement.model.TeacherSubject;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class TeacherSubjectService {

    // Fields
    private final TeacherSubjectDAO teacherSubjectDAO;


    // Constructor
    public TeacherSubjectService(Connection connection) {
        this.teacherSubjectDAO = new TeacherSubjectDAO(connection);
    }


    // Assign Teacher to Subject in Classroom
    public TeacherSubject assignTeacher(TeacherSubject assignment) throws SQLException {

        if (assignment == null) {
            throw new IllegalArgumentException(
                    "TeacherSubject assignment cannot be null.");
        }

        boolean alreadyExists = teacherSubjectDAO.exists(
                assignment.getTeacherId(),
                assignment.getSubjectId(),
                assignment.getClassroomId()
        );

        if (alreadyExists) {
            throw new IllegalStateException(
                    "This teacher is already assigned to this subject in this classroom.");
        }

        teacherSubjectDAO.insert(assignment);
        return assignment;
    }


    // Check if Assignment Exists
    public boolean isAssigned(Integer teacherId, Integer subjectId,
                              Integer classroomId) throws SQLException {
        return teacherSubjectDAO.exists(teacherId, subjectId, classroomId);
    }


    // Get Assignments By Classroom
    public List<TeacherSubject> getAssignmentsByClassroom(
            Integer classroomId) throws SQLException {
        return teacherSubjectDAO.findByClassroomId(classroomId);
    }


    // Get Assignments By Teacher
    public List<TeacherSubject> getAssignmentsByTeacher(
            Integer teacherId) throws SQLException {
        return teacherSubjectDAO.findByTeacherId(teacherId);
    }


    // Get Assignments By Subject
    public List<TeacherSubject> getAssignmentsBySubject(
            Integer subjectId) throws SQLException {
        return teacherSubjectDAO.findBySubjectId(subjectId);
    }


    // Get All Assignments
    public List<TeacherSubject> getAllAssignments() throws SQLException {
        return teacherSubjectDAO.findAll();
    }


    // Get Distinct Subject IDs Taught in a Classroom via Stream API
    public List<Integer> getSubjectIdsByClassroom(
            Integer classroomId) throws SQLException {

        return teacherSubjectDAO.findByClassroomId(classroomId)
                .stream()
                .map(TeacherSubject::getSubjectId)
                .distinct()
                .collect(Collectors.toList());
    }


    // Remove Specific Assignment
    public boolean removeAssignment(Integer teacherId, Integer subjectId,
                                    Integer classroomId) throws SQLException {

        if (!teacherSubjectDAO.exists(teacherId, subjectId, classroomId)) {
            throw new IllegalArgumentException(
                    "Teaching assignment does not exist.");
        }

        return teacherSubjectDAO.delete(teacherId, subjectId, classroomId);
    }


    // Clear All Assignments for a Classroom (Used by TeachingAssignmentWorkflow)
    public int clearClassroomAssignments(Integer classroomId) throws SQLException {
        return teacherSubjectDAO.deleteByClassroomId(classroomId);
    }
}