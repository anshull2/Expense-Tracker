package com.expensetracker.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages JDBC connections.
 * In production replace with a proper connection pool (HikariCP, c3p0, etc.)
 */
public class DatabaseConnection {

    private static DatabaseConnection instance;
    private final DatabaseConfig config;

    private DatabaseConnection() {
        config = DatabaseConfig.getInstance();
        try {
            Class.forName(config.getDriver());
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found. Add mysql-connector-java to your classpath.", e);
        }
    }

    public static DatabaseConnection getInstance() {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }

    /** Returns a new JDBC connection. Caller is responsible for closing it. */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(config.getUrl(), config.getUsername(), config.getPassword());
    }

    /** Silently close a connection. */
    public static void close(AutoCloseable... resources) {
        for (AutoCloseable r : resources) {
            if (r != null) {
                try { r.close(); } catch (Exception ignored) {}
            }
        }
    }
}
