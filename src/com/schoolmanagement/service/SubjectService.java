package com.schoolmanagement.service;

import com.schoolmanagement.dao.SubjectDAO;
import com.schoolmanagement.model.Subject;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class SubjectService {

    // Fields
    private final SubjectDAO subjectDAO;


    // Constructor
    public SubjectService(Connection connection) {
        this.subjectDAO = new SubjectDAO(connection);
    }


    // Create Subject
    public Subject createSubject(Subject subject) throws SQLException {

        if (subject == null) {
            throw new IllegalArgumentException("Subject cannot be null.");
        }

        if (subjectDAO.findByCode(subject.getSubjectCode()).isPresent()) {
            throw new IllegalStateException(
                    "Subject code '" + subject.getSubjectCode()
                            + "' already exists.");
        }

        if (subjectDAO.findByName(subject.getSubjectName()).isPresent()) {
            throw new IllegalStateException(
                    "Subject name '" + subject.getSubjectName()
                            + "' already exists.");
        }

        Integer generatedId = subjectDAO.insert(subject);

        return new Subject(
                generatedId,
                subject.getSubjectCode(),
                subject.getSubjectName(),
                subject.getMaxScore(),
                subject.getDescription(),
                subject.isActive()
        );
    }


    // Get By ID
    public Subject getSubjectById(Integer subjectId) throws SQLException {

        return subjectDAO.findById(subjectId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Subject not found with ID: " + subjectId));
    }


    // Get By Code
    public Optional<Subject> findByCode(String subjectCode) throws SQLException {
        return subjectDAO.findByCode(subjectCode);
    }


    // Get All Subjects
    public List<Subject> getAllSubjects() throws SQLException {
        return subjectDAO.findAll();
    }


    // Get Active Subjects via Stream API
    public List<Subject> getActiveSubjects() throws SQLException {

        return subjectDAO.findAll()
                .stream()
                .filter(Subject::isActive)
                .sorted(Comparator.comparing(Subject::getSubjectCode))
                .collect(Collectors.toList());
    }


    // Update Subject
    public boolean updateSubject(Subject subject) throws SQLException {

        if (subject == null || subject.getSubjectId() == null) {
            throw new IllegalArgumentException("Invalid subject.");
        }

        Subject existingSubject = getSubjectById(subject.getSubjectId());

        Optional<Subject> subjectWithSameCode =
                subjectDAO.findByCode(subject.getSubjectCode());
        if (subjectWithSameCode.isPresent()
                && !subjectWithSameCode.get().getSubjectId().equals(existingSubject.getSubjectId())) {
            throw new IllegalStateException(
                    "Subject code '" + subject.getSubjectCode()
                            + "' already exists.");
        }

        Optional<Subject> subjectWithSameName =
                subjectDAO.findByName(subject.getSubjectName());
        if (subjectWithSameName.isPresent()
                && !subjectWithSameName.get().getSubjectId().equals(existingSubject.getSubjectId())) {
            throw new IllegalStateException(
                    "Subject name '" + subject.getSubjectName()
                            + "' already exists.");
        }

        return subjectDAO.update(subject);
    }


    // Activate / Deactivate Subject
    public boolean setSubjectActiveStatus(Integer subjectId,
                                          boolean active) throws SQLException {

        Subject existingSubject = getSubjectById(subjectId);

        if (existingSubject.isActive() == active) {
            return false;
        }

        return subjectDAO.updateActiveStatus(subjectId, active);
    }


    // Delete Subject
    public boolean deleteSubject(Integer subjectId) throws SQLException {

        getSubjectById(subjectId);
        return subjectDAO.delete(subjectId);
    }
}