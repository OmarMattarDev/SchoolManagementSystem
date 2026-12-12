package com.schoolmanagement.model;

import com.schoolmanagement.model.enums.AccountStatus;
import com.schoolmanagement.model.enums.UserRole;

import java.time.LocalDateTime;

public class User {

    // Fields
    private Integer userId;
    private String username;
    private String email;
    private String passwordHash;
    private String firstName;
    private String lastName;
    private UserRole role;
    private AccountStatus accountStatus;
    private LocalDateTime createdAt;


    // Constructor for new users
    public User(String username, String email, String passwordHash,
                String firstName, String lastName, UserRole role) {

        setUsername(username);
        setEmail(email);
        setPasswordHash(passwordHash);
        setFirstName(firstName);
        setLastName(lastName);
        setRole(role);

        this.accountStatus = AccountStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
    }


    // Constructor for database mapping
    public User(Integer userId, String username, String email,
                String passwordHash, String firstName, String lastName,
                UserRole role, AccountStatus accountStatus,
                LocalDateTime createdAt) {

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        this.userId = userId;

        setUsername(username);
        setEmail(email);
        setPasswordHash(passwordHash);
        setFirstName(firstName);
        setLastName(lastName);
        setRole(role);
        setAccountStatus(accountStatus);

        validateCreatedAt(createdAt);
        this.createdAt = createdAt;
    }


    // Getters
    public Integer getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public UserRole getRole() {
        return role;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }


    // Setters
    public void setUsername(String username) {
        validateUsername(username);
        this.username = username.trim();
    }

    public void setEmail(String email) {
        validateEmail(email);
        this.email = email.trim().toLowerCase();
    }

    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()
                || passwordHash.length() > 255) {
            throw new IllegalArgumentException("Invalid password hash.");
        }

        this.passwordHash = passwordHash.trim();
    }

    public void setFirstName(String firstName) {
        validateName(firstName, "First name");
        this.firstName = firstName.trim();
    }

    public void setLastName(String lastName) {
        validateName(lastName, "Last name");
        this.lastName = lastName.trim();
    }

    public void setRole(UserRole role) {
        if (role == null) {
            throw new IllegalArgumentException("User role cannot be null.");
        }

        this.role = role;
    }

    public void setAccountStatus(AccountStatus accountStatus) {
        if (accountStatus == null) {
            throw new IllegalArgumentException("Account status cannot be null.");
        }

        this.accountStatus = accountStatus;
    }


    // Username Validation
    private void validateUsername(String username) {

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }

        String trimmedUsername = username.trim();

        if (trimmedUsername.length() > 50 || trimmedUsername.contains(" ")) {
            throw new IllegalArgumentException(
                    "Username cannot exceed 50 characters or contain spaces.");
        }
    }


    // Name Validation
    private void validateName(String name, String fieldName) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }

        String trimmedName = name.trim();

        if (trimmedName.length() > 50) {
            throw new IllegalArgumentException(
                    fieldName + " cannot exceed 50 characters.");
        }
    }


    // Email Validation
    private void validateEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }

        String trimmedEmail = email.trim();

        int atIndex = trimmedEmail.indexOf("@");
        int lastAtIndex = trimmedEmail.lastIndexOf("@");
        int dotIndex = trimmedEmail.lastIndexOf(".");

        if (trimmedEmail.length() > 100
                || atIndex <= 0
                || atIndex != lastAtIndex
                || dotIndex <= atIndex + 1
                || dotIndex == trimmedEmail.length() - 1
                || trimmedEmail.contains(" ")
                || trimmedEmail.contains("..")
                || trimmedEmail.startsWith(".")
                || trimmedEmail.endsWith(".")) {

            throw new IllegalArgumentException("Invalid email address.");
        }
    }


    // Creation Date Validation
    private void validateCreatedAt(LocalDateTime createdAt) {

        if (createdAt == null || createdAt.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Invalid creation date.");
        }
    }


    // Business Methods
    public String getFullName() {
        return firstName + " " + lastName;
    }

    public boolean isActive() {
        return accountStatus == AccountStatus.ACTIVE;
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    public boolean isTeacher() {
        return role == UserRole.TEACHER;
    }

    public boolean isStudent() {
        return role == UserRole.STUDENT;
    }


    // Object Methods
    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", fullName='" + getFullName() + '\'' +
                ", role=" + role +
                ", accountStatus=" + accountStatus +
                ", createdAt=" + createdAt +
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

        User user = (User) obj;

        return userId != null && userId.equals(user.userId);
    }

    @Override
    public int hashCode() {
        return userId == null
                ? System.identityHashCode(this)
                : userId.hashCode();
    }
}