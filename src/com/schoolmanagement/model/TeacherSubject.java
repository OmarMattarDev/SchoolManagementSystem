package com.schoolmanagement.model;

import java.util.Objects;

public class TeacherSubject {

    // Fields
    private Integer teacherId;
    private Integer subjectId;
    private Integer classroomId;


    // Constructor
    public TeacherSubject(Integer teacherId, Integer subjectId,
                          Integer classroomId) {

        setTeacherId(teacherId);
        setSubjectId(subjectId);
        setClassroomId(classroomId);
    }


    // Getters
    public Integer getTeacherId() {
        return teacherId;
    }

    public Integer getSubjectId() {
        return subjectId;
    }

    public Integer getClassroomId() {
        return classroomId;
    }


    // Setters
    public void setTeacherId(Integer teacherId) {
        validateId(teacherId, "Teacher ID");
        this.teacherId = teacherId;
    }

    public void setSubjectId(Integer subjectId) {
        validateId(subjectId, "Subject ID");
        this.subjectId = subjectId;
    }

    public void setClassroomId(Integer classroomId) {
        validateId(classroomId, "Classroom ID");
        this.classroomId = classroomId;
    }


    // ID Validation
    private void validateId(Integer id, String fieldName) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid " + fieldName + ".");
        }
    }


    // Object Methods
    @Override
    public String toString() {
        return "TeacherSubject{" +
                "teacherId=" + teacherId +
                ", subjectId=" + subjectId +
                ", classroomId=" + classroomId +
                '}';
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        TeacherSubject assignment = (TeacherSubject) obj;

        return Objects.equals(teacherId, assignment.teacherId)
                && Objects.equals(subjectId, assignment.subjectId)
                && Objects.equals(classroomId, assignment.classroomId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(teacherId, subjectId, classroomId);
    }
}