package com.schoolmanagement.dao;

import com.schoolmanagement.model.User;
import com.schoolmanagement.model.enums.AccountStatus;
import com.schoolmanagement.model.enums.UserRole;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAO {

    // Fields
    private final Connection connection;


    // Constructor
    public UserDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null.");
        }

        this.connection = connection;
    }


    // Insert User
    public Integer insert(User user) throws SQLException {

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }

        String sql = """
                INSERT INTO users
                (username, email, password_hash, first_name,
                 last_name, role, account_status, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getFirstName());
            ps.setString(5, user.getLastName());
            ps.setString(6, user.getRole().name());
            ps.setString(7, user.getAccountStatus().name());
            ps.setTimestamp(8, Timestamp.valueOf(user.getCreatedAt()));

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (!keys.next()) {
                    throw new SQLException(
                            "Failed to retrieve generated user ID.");
                }

                return keys.getInt(1);
            }
        }
    }


    // Find By ID
    public Optional<User> findById(Integer userId) throws SQLException {

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        String sql = """
                SELECT user_id, username, email, password_hash,
                       first_name, last_name, role,
                       account_status, created_at
                FROM users
                WHERE user_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapUser(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find By Username
    public Optional<User> findByUsername(String username) throws SQLException {

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }

        String sql = """
                SELECT user_id, username, email, password_hash,
                       first_name, last_name, role,
                       account_status, created_at
                FROM users
                WHERE username = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapUser(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find By Email
    public Optional<User> findByEmail(String email) throws SQLException {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }

        String sql = """
                SELECT user_id, username, email, password_hash,
                       first_name, last_name, role,
                       account_status, created_at
                FROM users
                WHERE email = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email.trim().toLowerCase());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapUser(rs));
                }
            }
        }

        return Optional.empty();
    }


    // Find All
    public List<User> findAll() throws SQLException {

        List<User> users = new ArrayList<>();

        String sql = """
                SELECT user_id, username, email, password_hash,
                       first_name, last_name, role,
                       account_status, created_at
                FROM users
                ORDER BY user_id
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapUser(rs));
            }
        }

        return users;
    }


    // Update User
    public boolean update(User user) throws SQLException {

        if (user == null || user.getUserId() == null) {
            throw new IllegalArgumentException("Invalid user.");
        }

        String sql = """
                UPDATE users
                SET username = ?, email = ?, password_hash = ?,
                    first_name = ?, last_name = ?, role = ?,
                    account_status = ?
                WHERE user_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getFirstName());
            ps.setString(5, user.getLastName());
            ps.setString(6, user.getRole().name());
            ps.setString(7, user.getAccountStatus().name());
            ps.setInt(8, user.getUserId());

            return ps.executeUpdate() > 0;
        }
    }


    // Update Account Status
    public boolean updateStatus(Integer userId, AccountStatus status) throws SQLException {

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (status == null) {
            throw new IllegalArgumentException("Account status cannot be null.");
        }

        String sql = """
                UPDATE users
                SET account_status = ?
                WHERE user_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        }
    }


    // Delete User
    public boolean delete(Integer userId) throws SQLException {

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        String sql = """
                DELETE FROM users
                WHERE user_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, userId);

            return ps.executeUpdate() > 0;
        }
    }


    // ResultSet Mapping
    private User mapUser(ResultSet rs) throws SQLException {

        return new User(
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("password_hash"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                UserRole.valueOf(rs.getString("role")),
                AccountStatus.valueOf(rs.getString("account_status")),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}