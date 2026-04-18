package com.expensetracker.dao;

import com.expensetracker.model.User;
import java.util.Optional;

/**
 * Data-access contract for User operations.
 */
public interface UserDAO {

    /** Persist a new user; sets the generated id on the object. */
    void create(User user);

    /** Find by primary key. */
    Optional<User> findById(int id);

    /** Find by username (case-insensitive). */
    Optional<User> findByUsername(String username);

    /** Find by email address. */
    Optional<User> findByEmail(String email);

    /** Update profile fields (username, email, fullName). */
    void update(User user);

    /** Change the stored password hash. */
    void updatePassword(int userId, String newPasswordHash);

    /** Remove a user and cascade-delete their expenses. */
    void delete(int userId);

    /** Returns true when the username is already taken. */
    boolean usernameExists(String username);

    /** Returns true when the email is already registered. */
    boolean emailExists(String email);
}
