package com.expensetracker.view;

import com.expensetracker.controller.UserController;
import com.expensetracker.util.ConsoleFormatter;

import java.util.Scanner;

/**
 * Handles the authentication flow (register / login).
 */
public class AuthView {

    private final Scanner        scanner;
    private final UserController userController;

    public AuthView(Scanner scanner, UserController userController) {
        this.scanner        = scanner;
        this.userController = userController;
    }

    /** Show the welcome menu; returns once the user is logged in. */
    public void show() {
        while (!userController.isLoggedIn()) {
            ConsoleFormatter.printHeader("💰 Smart Expense Tracker");
            System.out.println("  1. Login");
            System.out.println("  2. Register");
            System.out.println("  0. Exit");
            ConsoleFormatter.printLine('-');
            System.out.print("Choose: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> showLogin();
                case "2" -> showRegister();
                case "0" -> {
                    ConsoleFormatter.printInfo("Goodbye!");
                    System.exit(0);
                }
                default  -> ConsoleFormatter.printError("Invalid option.");
            }
        }
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    private void showLogin() {
        ConsoleFormatter.printHeader("Login");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        String error = userController.login(username, password);
        if (error != null) {
            ConsoleFormatter.printError(error);
        } else {
            ConsoleFormatter.printSuccess(
                "Welcome back, " + userController.getCurrentUser().getFullName() + "!");
        }
    }

    // ── Register ──────────────────────────────────────────────────────────────

    private void showRegister() {
        ConsoleFormatter.printHeader("Create Account");

        System.out.print("Full Name   : ");
        String fullName = scanner.nextLine().trim();

        System.out.print("Username    : ");
        String username = scanner.nextLine().trim();

        System.out.print("Email       : ");
        String email = scanner.nextLine().trim();

        System.out.print("Password    : ");
        String password = scanner.nextLine().trim();

        System.out.print("Confirm Pwd : ");
        String confirm = scanner.nextLine().trim();

        if (!password.equals(confirm)) {
            ConsoleFormatter.printError("Passwords do not match.");
            return;
        }

        String error = userController.register(username, password, email, fullName);
        if (error != null) {
            ConsoleFormatter.printError(error);
        } else {
            ConsoleFormatter.printSuccess("Account created! Please login.");
        }
    }
}
