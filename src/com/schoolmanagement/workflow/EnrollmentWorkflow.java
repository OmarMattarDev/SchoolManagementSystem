package com.schoolmanagement.workflow;

import com.schoolmanagement.model.Classroom;
import com.schoolmanagement.model.Enrollment;
import com.schoolmanagement.model.Student;
import com.schoolmanagement.service.ClassroomService;
import com.schoolmanagement.service.EnrollmentService;
import com.schoolmanagement.service.StudentService;

import java.sql.Connection;
import java.sql.SQLException;

public class EnrollmentWorkflow {

    // Fields
    private final WorkflowTransaction transaction;
    private final StudentService studentService;
    private final ClassroomService classroomService;
    private final EnrollmentService enrollmentService;


    // Constructor
    public EnrollmentWorkflow(Connection connection) {
        this.transaction = new WorkflowTransaction(connection);
        this.studentService = new StudentService(connection);
        this.classroomService = new ClassroomService(connection);
        this.enrollmentService = new EnrollmentService(connection);
    }


    // Enroll Student into Classroom Atomically
    public Enrollment enrollStudentInClassroom(
            Integer studentId, Integer classroomId) throws SQLException {

        return transaction.execute(() -> {
            Student student = studentService.getStudentById(studentId);
            if (!student.isActive()) {
                throw new IllegalStateException(
                        "Cannot enroll student ID " + studentId
                                + " because student status is "
                                + student.getStudentStatus() + ".");
            }

            Classroom classroom = classroomService.getClassroomById(classroomId);
            if (!classroom.isActive()) {
                throw new IllegalStateException(
                        "Cannot enroll into classroom ID " + classroomId
                                + " because it is inactive.");
            }

            int currentActiveCount =
                    enrollmentService.countActiveStudentsInClassroom(classroomId);

            if (currentActiveCount >= classroom.getCapacity()) {
                throw new IllegalStateException(
                        "Classroom '" + classroom.getClassroomName()
                                + "' has reached its maximum capacity ("
                                + classroom.getCapacity() + ").");
            }

            Enrollment newEnrollment = new Enrollment(studentId, classroomId);
            return enrollmentService.enrollStudent(newEnrollment);
        });
    }
}