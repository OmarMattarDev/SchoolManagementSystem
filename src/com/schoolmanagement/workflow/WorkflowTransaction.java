package com.schoolmanagement.workflow;

import java.sql.Connection;
import java.sql.SQLException;

public class WorkflowTransaction {

    // Functional Interface for Transactional Operations
    @FunctionalInterface
    public interface TransactionalAction<T> {
        T execute() throws SQLException;
    }


    // Fields
    private final Connection connection;


    // Constructor
    public WorkflowTransaction(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null.");
        }

        this.connection = connection;
    }


    // Execute Action Atomically
    public <T> T execute(TransactionalAction<T> action) throws SQLException {

        if (action == null) {
            throw new IllegalArgumentException(
                    "Transactional action cannot be null.");
        }

        boolean previousAutoCommit = connection.getAutoCommit();

        try {
            connection.setAutoCommit(false);

            T result = action.execute();

            connection.commit();
            return result;

        } catch (Exception ex) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                ex.addSuppressed(rollbackEx);
            }

            if (ex instanceof SQLException sqlEx) {
                throw sqlEx;
            }
            if (ex instanceof RuntimeException runtimeEx) {
                throw runtimeEx;
            }
            throw new SQLException("Workflow transaction failed.", ex);

        } finally {
            connection.setAutoCommit(previousAutoCommit);
        }
    }
}