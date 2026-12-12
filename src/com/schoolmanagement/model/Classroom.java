package com.schoolmanagement.model;

public class Classroom {

    // Fields
    private Integer classroomId;
    private String classroomName;
    private String academicYear;
    private int capacity;
    private boolean active;


    // Constructor for new classrooms
    public Classroom(String classroomName, String academicYear, int capacity) {

        setClassroomName(classroomName);
        setAcademicYear(academicYear);
        setCapacity(capacity);

        this.active = true;
    }


    // Constructor for database mapping
    public Classroom(Integer classroomId, String classroomName,
                     String academicYear, int capacity, boolean active) {

        if (classroomId == null || classroomId <= 0) {
            throw new IllegalArgumentException("Invalid classroom ID.");
        }

        this.classroomId = classroomId;

        setClassroomName(classroomName);
        setAcademicYear(academicYear);
        setCapacity(capacity);

        this.active = active;
    }


    // Getters
    public Integer getClassroomId() {
        return classroomId;
    }

    public String getClassroomName() {
        return classroomName;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isActive() {
        return active;
    }


    // Setters
    public void setClassroomName(String classroomName) {
        if (classroomName == null || classroomName.isBlank()
                || classroomName.trim().length() > 50) {
            throw new IllegalArgumentException("Invalid classroom name.");
        }

        this.classroomName = classroomName.trim();
    }

    public void setAcademicYear(String academicYear) {
        if (academicYear == null || academicYear.isBlank()
                || academicYear.trim().length() > 20) {
            throw new IllegalArgumentException("Invalid academic year.");
        }

        this.academicYear = academicYear.trim();
    }

    public void setCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Classroom capacity must be positive.");
        }

        this.capacity = capacity;
    }

    public void setActive(boolean active) {
        this.active = active;
    }


    // Object Methods
    @Override
    public String toString() {
        return "Classroom{" +
                "classroomId=" + classroomId +
                ", classroomName='" + classroomName + '\'' +
                ", academicYear='" + academicYear + '\'' +
                ", capacity=" + capacity +
                ", active=" + active +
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

        Classroom classroom = (Classroom) obj;

        return classroomId != null
                && classroomId.equals(classroom.classroomId);
    }

    @Override
    public int hashCode() {
        return classroomId == null
                ? System.identityHashCode(this)
                : classroomId.hashCode();
    }
}