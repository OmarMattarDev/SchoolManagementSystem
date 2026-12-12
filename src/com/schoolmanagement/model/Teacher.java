package com.schoolmanagement.model;

import com.schoolmanagement.model.enums.TeacherStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Teacher {

    // Fields
    private Integer teacherId;
    private Integer userId;
    private String specialization;
    private BigDecimal salary;
    private LocalDate hireDate;
    private TeacherStatus teacherStatus;


    // Constructor for new teachers
    public Teacher(Integer userId, String specialization,
                   BigDecimal salary, LocalDate hireDate) {

        setUserId(userId);
        setSpecialization(specialization);
        setSalary(salary);
        setHireDate(hireDate);

        this.teacherStatus = TeacherStatus.ACTIVE;
    }


    // Constructor for database mapping
    public Teacher(Integer teacherId, Integer userId,
                   String specialization, BigDecimal salary,
                   LocalDate hireDate, TeacherStatus teacherStatus) {

        if (teacherId == null || teacherId <= 0) {
            throw new IllegalArgumentException("Invalid teacher ID.");
        }

        this.teacherId = teacherId;

        setUserId(userId);
        setSpecialization(specialization);
        setSalary(salary);
        setHireDate(hireDate);
        setTeacherStatus(teacherStatus);
    }


    // Getters
    public Integer getTeacherId() {
        return teacherId;
    }

    public Integer getUserId() {
        return userId;
    }

    public String getSpecialization() {
        return specialization;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public TeacherStatus getTeacherStatus() {
        return teacherStatus;
    }


    // Setters
    public void setUserId(Integer userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        this.userId = userId;
    }

    public void setSpecialization(String specialization) {
        if (specialization == null || specialization.isBlank()
                || specialization.trim().length() > 100) {
            throw new IllegalArgumentException("Invalid specialization.");
        }

        this.specialization = specialization.trim();
    }

    public void setSalary(BigDecimal salary) {
        validateSalary(salary);
        this.salary = salary;
    }

    public void setHireDate(LocalDate hireDate) {
        if (hireDate == null || hireDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid hire date.");
        }

        this.hireDate = hireDate;
    }

    public void setTeacherStatus(TeacherStatus teacherStatus) {
        if (teacherStatus == null) {
            throw new IllegalArgumentException("Teacher status cannot be null.");
        }

        this.teacherStatus = teacherStatus;
    }


    // Salary Validation
    private void validateSalary(BigDecimal salary) {

        if (salary == null || salary.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Salary cannot be negative or null.");
        }

        if (salary.compareTo(new BigDecimal("99999999.99")) > 0
                || salary.scale() > 2) {
            throw new IllegalArgumentException(
                    "Salary must fit DECIMAL(10,2).");
        }
    }


    // Business Methods
    public boolean isActive() {
        return teacherStatus == TeacherStatus.ACTIVE;
    }


    // Object Methods
    @Override
    public String toString() {
        return "Teacher{" +
                "teacherId=" + teacherId +
                ", userId=" + userId +
                ", specialization='" + specialization + '\'' +
                ", salary=" + salary +
                ", hireDate=" + hireDate +
                ", teacherStatus=" + teacherStatus +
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

        Teacher teacher = (Teacher) obj;

        return teacherId != null && teacherId.equals(teacher.teacherId);
    }

    @Override
    public int hashCode() {
        return teacherId == null
                ? System.identityHashCode(this)
                : teacherId.hashCode();
    }
}