package com.expensetracker.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads database configuration from db.properties.
 */
public class DatabaseConfig {

    private static final String PROPERTIES_FILE = "db.properties";
    private static DatabaseConfig instance;
    private final Properties props = new Properties();

    private DatabaseConfig() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (is != null) {
                props.load(is);
            } else {
                // fallback defaults
                props.setProperty("db.url",      "jdbc:mysql://localhost:3306/expense_tracker?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true");
                props.setProperty("db.username", "root");
                props.setProperty("db.password", "root");
                props.setProperty("db.driver",   "com.mysql.cj.jdbc.Driver");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load database configuration", e);
        }
    }

    public static DatabaseConfig getInstance() {
        if (instance == null) instance = new DatabaseConfig();
        return instance;
    }

    public String getUrl()      { return props.getProperty("db.url"); }
    public String getUsername() { return props.getProperty("db.username"); }
    public String getPassword() { return props.getProperty("db.password"); }
    public String getDriver()   { return props.getProperty("db.driver"); }
}
