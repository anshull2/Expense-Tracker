package com.expensetracker.service;

import com.expensetracker.dao.UserDAO;
import com.expensetracker.dao.UserDAOImpl;
import com.expensetracker.model.User;
import com.expensetracker.util.PasswordUtil;
import com.expensetracker.util.ValidationUtil;

import java.util.Optional;

/**
 * Business-logic layer for user registration and authentication.
 */
public class UserService {

    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAOImpl();
    }

    /** Package-private for testing. */
    UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    // ── Registration ──────────────────────────────────────────────────────────

    /**
     * Register a new user.
     *
     * @return The created user with generated id.
     * @throws IllegalArgumentException if validation fails or credentials already exist.
     */
    public User register(String username, String plainPassword, String email, String fullName) {
        // Validate inputs
        if (!ValidationUtil.isValidUsername(username))
            throw new IllegalArgumentException(
                    "Username must be at least 3 characters and contain only letters, numbers, or underscores.");

        if (!ValidationUtil.isValidPassword(plainPassword))
            throw new IllegalArgumentException("Password must be at least 6 characters.");

        if (!ValidationUtil.isValidEmail(email))
            throw new IllegalArgumentException("Invalid email address.");

        if (!ValidationUtil.isNotBlank(fullName))
            throw new IllegalArgumentException("Full name is required.");

        if (userDAO.usernameExists(username))
            throw new IllegalArgumentException("Username '" + username + "' is already taken.");

        if (userDAO.emailExists(email))
            throw new IllegalArgumentException("An account with this email already exists.");

        String hash = PasswordUtil.hash(plainPassword);
        User user = new User(username.trim(), hash, email.trim().toLowerCase(), fullName.trim());
        userDAO.create(user);
        return user;
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    /**
     * Authenticate a user by username and password.
     *
     * @return The authenticated User.
     * @throws IllegalArgumentException if credentials are invalid.
     */
    public User login(String username, String plainPassword) {
        Optional<User> opt = userDAO.findByUsername(username);
        if (opt.isEmpty())
            throw new IllegalArgumentException("Invalid username or password.");

        User user = opt.get();
        if (!PasswordUtil.verify(plainPassword, user.getPasswordHash()))
            throw new IllegalArgumentException("Invalid username or password.");

        return user;
    }

    // ── Profile management ────────────────────────────────────────────────────

    public User getUserById(int id) {
        return userDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
    }

    public void updateProfile(int userId, String newUsername, String newEmail, String newFullName) {
        User user = getUserById(userId);

        if (!user.getUsername().equalsIgnoreCase(newUsername) && userDAO.usernameExists(newUsername))
            throw new IllegalArgumentException("Username '" + newUsername + "' is already taken.");

        if (!user.getEmail().equalsIgnoreCase(newEmail) && userDAO.emailExists(newEmail))
            throw new IllegalArgumentException("Email already in use.");

        user.setUsername(newUsername.trim());
        user.setEmail(newEmail.trim().toLowerCase());
        user.setFullName(newFullName.trim());
        userDAO.update(user);
    }

    public void changePassword(int userId, String currentPassword, String newPassword) {
        User user = getUserById(userId);
        if (!PasswordUtil.verify(currentPassword, user.getPasswordHash()))
            throw new IllegalArgumentException("Current password is incorrect.");
        if (!ValidationUtil.isValidPassword(newPassword))
            throw new IllegalArgumentException("New password must be at least 6 characters.");
        userDAO.updatePassword(userId, PasswordUtil.hash(newPassword));
    }

    public void deleteAccount(int userId) {
        userDAO.delete(userId);
    }
}
