package com.expensetracker.model;

import java.time.LocalDateTime;

/**
 * Represents an application user.
 */
public class User {

    private int    id;
    private String username;
    private String passwordHash;   // BCrypt or SHA-256 hash stored here
    private String email;
    private String fullName;
    private LocalDateTime createdAt;

    // ── Constructors ──────────────────────────────────────────────────────────

    public User() {}

    public User(String username, String passwordHash, String email, String fullName) {
        this.username     = username;
        this.passwordHash = passwordHash;
        this.email        = email;
        this.fullName     = fullName;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public int    getId()            { return id; }
    public void   setId(int id)      { this.id = id; }

    public String getUsername()                    { return username; }
    public void   setUsername(String username)     { this.username = username; }

    public String getPasswordHash()                       { return passwordHash; }
    public void   setPasswordHash(String passwordHash)    { this.passwordHash = passwordHash; }

    public String getEmail()               { return email; }
    public void   setEmail(String email)   { this.email = email; }

    public String getFullName()                  { return fullName; }
    public void   setFullName(String fullName)   { this.fullName = fullName; }

    public LocalDateTime getCreatedAt()                      { return createdAt; }
    public void          setCreatedAt(LocalDateTime dt)      { this.createdAt = dt; }

    @Override
    public String toString() {
        return String.format("User{id=%d, username='%s', email='%s', fullName='%s'}",
                id, username, email, fullName);
    }
}
