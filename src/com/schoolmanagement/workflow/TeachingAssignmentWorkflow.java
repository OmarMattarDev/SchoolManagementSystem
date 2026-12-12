package com.schoolmanagement.workflow;

import com.schoolmanagement.model.Classroom;
import com.schoolmanagement.model.Subject;
import com.schoolmanagement.model.Teacher;
import com.schoolmanagement.model.TeacherSubject;
import com.schoolmanagement.service.ClassroomService;
import com.schoolmanagement.service.SubjectService;
import com.schoolmanagement.service.TeacherService;
import com.schoolmanagement.service.TeacherSubjectService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TeachingAssignmentWorkflow {

    // Fields
    private final WorkflowTransaction transaction;
    private final TeacherService teacherService;
    private final SubjectService subjectService;
    private final ClassroomService classroomService;
    private final TeacherSubjectService teacherSubjectService;


    // Constructor
    public TeachingAssignmentWorkflow(Connection connection) {
        this.transaction = new WorkflowTransaction(connection);
        this.teacherService = new TeacherService(connection);
        this.subjectService = new SubjectService(connection);
        this.classroomService = new ClassroomService(connection);
        this.teacherSubjectService = new TeacherSubjectService(connection);
    }


    // Assign Teacher to Subject in Classroom Atomically
    public TeacherSubject assignTeacherToSubjectInClassroom(
            Integer teacherId, Integer subjectId,
            Integer classroomId) throws SQLException {

        return transaction.execute(() -> {
            validateActiveEntities(teacherId, subjectId, classroomId);

            TeacherSubject assignment =
                    new TeacherSubject(teacherId, subjectId, classroomId);

            return teacherSubjectService.assignTeacher(assignment);
        });
    }


    // Atomically Replace All Teaching Assignments for a Classroom
    public List<TeacherSubject> replaceClassroomAssignments(
            Integer classroomId,
            List<TeacherSubject> newAssignments) throws SQLException {

        if (newAssignments == null) {
            throw new IllegalArgumentException(
                    "Assignments list cannot be null.");
        }

        return transaction.execute(() -> {
            Classroom classroom = classroomService.getClassroomById(classroomId);
            if (!classroom.isActive()) {
                throw new IllegalStateException(
                        "Cannot assign teachers to an inactive classroom.");
            }

            teacherSubjectService.clearClassroomAssignments(classroomId);

            List<TeacherSubject> createdAssignments = new ArrayList<>();

            for (TeacherSubject assignment : newAssignments) {
                if (assignment == null
                        || !classroomId.equals(assignment.getClassroomId())) {
                    throw new IllegalArgumentException(
                            "All assignments must belong to classroom ID: "
                                    + classroomId);
                }

                validateActiveEntities(
                        assignment.getTeacherId(),
                        assignment.getSubjectId(),
                        classroomId
                );

                createdAssignments.add(
                        teacherSubjectService.assignTeacher(assignment));
            }

            return createdAssignments;
        });
    }


    // Cross-Entity Active Status Validation
    private void validateActiveEntities(Integer teacherId, Integer subjectId,
                                        Integer classroomId) throws SQLException {

        Teacher teacher = teacherService.getTeacherById(teacherId);
        if (!teacher.isActive()) {
            throw new IllegalStateException(
                    "Teacher ID " + teacherId + " is not active (status: "
                            + teacher.getTeacherStatus() + ").");
        }

        Subject subject = subjectService.getSubjectById(subjectId);
        if (!subject.isActive()) {
            throw new IllegalStateException(
                    "Subject '" + subject.getSubjectCode() + "' is inactive.");
        }

        Classroom classroom = classroomService.getClassroomById(classroomId);
        if (!classroom.isActive()) {
            throw new IllegalStateException(
                    "Classroom '" + classroom.getClassroomName()
                            + "' is inactive.");
        }
    }
}