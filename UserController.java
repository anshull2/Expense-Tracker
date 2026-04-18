package com.expensetracker.controller;

import com.expensetracker.model.User;
import com.expensetracker.service.UserService;

/**
 * Controller layer for user operations.
 * Delegates to the service and returns results/errors to the view.
 */
public class UserController {

    private final UserService userService;
    private User currentUser;

    public UserController() {
        this.userService = new UserService();
    }

    // ── Auth ──────────────────────────────────────────────────────────────────

    /** @return null on success, error message on failure. */
    public String register(String username, String password, String email, String fullName) {
        try {
            userService.register(username, password, email, fullName);
            return null;
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    /** @return null on success, error message on failure. Sets currentUser on success. */
    public String login(String username, String password) {
        try {
            currentUser = userService.login(username, password);
            return null;
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    public void logout() {
        currentUser = null;
    }

    // ── Session ───────────────────────────────────────────────────────────────

    public boolean isLoggedIn()     { return currentUser != null; }
    public User    getCurrentUser() { return currentUser; }

    // ── Profile ───────────────────────────────────────────────────────────────

    public String updateProfile(String newUsername, String newEmail, String newFullName) {
        try {
            userService.updateProfile(currentUser.getId(), newUsername, newEmail, newFullName);
            currentUser = userService.getUserById(currentUser.getId()); // refresh
            return null;
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    public String changePassword(String current, String newPass) {
        try {
            userService.changePassword(currentUser.getId(), current, newPass);
            return null;
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    public String deleteAccount() {
        try {
            userService.deleteAccount(currentUser.getId());
            currentUser = null;
            return null;
        } catch (Exception e) {
            return e.getMessage();
        }
    }
}
