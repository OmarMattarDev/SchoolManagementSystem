package com.schoolmanagement.service;

import com.schoolmanagement.dao.UserDAO;
import com.schoolmanagement.model.User;
import com.schoolmanagement.model.enums.AccountStatus;
import com.schoolmanagement.model.enums.UserRole;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

public class UserService {

    // Fields
    private final UserDAO userDAO;


    // Constructor
    public UserService(Connection connection) {
        this.userDAO = new UserDAO(connection);
    }


    // Register User
    public User registerUser(User user) throws SQLException {

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }

        if (userDAO.findByUsername(user.getUsername()).isPresent()) {
            throw new IllegalStateException(
                    "Username '" + user.getUsername() + "' is already taken.");
        }

        if (userDAO.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalStateException(
                    "Email '" + user.getEmail() + "' is already registered.");
        }

        Integer generatedId = userDAO.insert(user);

        return new User(
                generatedId,
                user.getUsername(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole(),
                user.getAccountStatus(),
                user.getCreatedAt()
        );
    }


    // Get By ID
    public User getUserById(Integer userId) throws SQLException {

        return userDAO.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found with ID: " + userId));
    }


    // Get By Username
    public Optional<User> findByUsername(String username) throws SQLException {
        return userDAO.findByUsername(username);
    }


    // Get By Email
    public Optional<User> findByEmail(String email) throws SQLException {
        return userDAO.findByEmail(email);
    }


    // Get All Users
    public List<User> getAllUsers() throws SQLException {
        return userDAO.findAll();
    }


    // Filter & Sort via Stream API
    public List<User> getUsersByRole(UserRole role) throws SQLException {

        if (role == null) {
            throw new IllegalArgumentException("User role cannot be null.");
        }

        return userDAO.findAll()
                .stream()
                .filter(user -> user.getRole() == role)
                .sorted(Comparator.comparing(
                        user -> user.getUsername().toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
    }

    public List<User> getUsersByStatus(AccountStatus status) throws SQLException {

        if (status == null) {
            throw new IllegalArgumentException("Account status cannot be null.");
        }

        return userDAO.findAll()
                .stream()
                .filter(user -> user.getAccountStatus() == status)
                .sorted(Comparator.comparing(
                        user -> user.getUsername().toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
    }

    public List<User> getAllUsersSortedByUsername() throws SQLException {

        return userDAO.findAll()
                .stream()
                .sorted(Comparator.comparing(
                        user -> user.getUsername().toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
    }


    // Update User
    public boolean updateUser(User user) throws SQLException {

        if (user == null || user.getUserId() == null) {
            throw new IllegalArgumentException("Invalid user.");
        }

        User existingUser = getUserById(user.getUserId());

        Optional<User> userWithSameUsername =
                userDAO.findByUsername(user.getUsername());
        if (userWithSameUsername.isPresent()
                && !userWithSameUsername.get().getUserId().equals(existingUser.getUserId())) {
            throw new IllegalStateException(
                    "Username '" + user.getUsername() + "' is already taken.");
        }

        Optional<User> userWithSameEmail =
                userDAO.findByEmail(user.getEmail());
        if (userWithSameEmail.isPresent()
                && !userWithSameEmail.get().getUserId().equals(existingUser.getUserId())) {
            throw new IllegalStateException(
                    "Email '" + user.getEmail() + "' is already registered.");
        }

        return userDAO.update(user);
    }


    // Change Account Status
    public boolean changeAccountStatus(Integer userId,
                                       AccountStatus newStatus) throws SQLException {

        if (newStatus == null) {
            throw new IllegalArgumentException("Account status cannot be null.");
        }

        User existingUser = getUserById(userId);

        if (existingUser.getAccountStatus() == newStatus) {
            return false;
        }

        return userDAO.updateStatus(userId, newStatus);
    }


    // Delete User
    public boolean deleteUser(Integer userId) throws SQLException {

        getUserById(userId);
        return userDAO.delete(userId);
    }
}