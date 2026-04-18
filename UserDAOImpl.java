package com.expensetracker.dao;

import com.expensetracker.config.DatabaseConnection;
import com.expensetracker.model.User;

import java.sql.*;
import java.util.Optional;

/**
 * MySQL/JDBC implementation of {@link UserDAO}.
 */
public class UserDAOImpl implements UserDAO {

    private final DatabaseConnection db = DatabaseConnection.getInstance();

    // ── SQL constants ─────────────────────────────────────────────────────────

    private static final String INSERT =
            "INSERT INTO users (username, password_hash, email, full_name) VALUES (?,?,?,?)";
    private static final String SELECT_BY_ID =
            "SELECT * FROM users WHERE id = ?";
    private static final String SELECT_BY_USERNAME =
            "SELECT * FROM users WHERE LOWER(username) = LOWER(?)";
    private static final String SELECT_BY_EMAIL =
            "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";
    private static final String UPDATE_PROFILE =
            "UPDATE users SET username=?, email=?, full_name=? WHERE id=?";
    private static final String UPDATE_PASSWORD =
            "UPDATE users SET password_hash=? WHERE id=?";
    private static final String DELETE =
            "DELETE FROM users WHERE id=?";
    private static final String EXISTS_USERNAME =
            "SELECT COUNT(*) FROM users WHERE LOWER(username)=LOWER(?)";
    private static final String EXISTS_EMAIL =
            "SELECT COUNT(*) FROM users WHERE LOWER(email)=LOWER(?)";

    // ── Public API ────────────────────────────────────────────────────────────

    @Override
    public void create(User user) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getFullName());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) user.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create user: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> findById(int id) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by id", e);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_USERNAME)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by username", e);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_EMAIL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by email", e);
        }
    }

    @Override
    public void update(User user) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_PROFILE)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getFullName());
            ps.setInt(4, user.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update user", e);
        }
    }

    @Override
    public void updatePassword(int userId, String newPasswordHash) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_PASSWORD)) {
            ps.setString(1, newPasswordHash);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update password", e);
        }
    }

    @Override
    public void delete(int userId) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete user", e);
        }
    }

    @Override
    public boolean usernameExists(String username) {
        return countExists(EXISTS_USERNAME, username);
    }

    @Override
    public boolean emailExists(String email) {
        return countExists(EXISTS_EMAIL, email);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private boolean countExists(String sql, String param) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed existence check", e);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setEmail(rs.getString("email"));
        u.setFullName(rs.getString("full_name"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) u.setCreatedAt(ts.toLocalDateTime());
        return u;
    }
}
