package com.expensetracker.dao;

import com.expensetracker.config.DatabaseConnection;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/**
 * MySQL/JDBC implementation of {@link ExpenseDAO}.
 */
public class ExpenseDAOImpl implements ExpenseDAO {

    private final DatabaseConnection db = DatabaseConnection.getInstance();

    // ── SQL ───────────────────────────────────────────────────────────────────

    private static final String INSERT =
            "INSERT INTO expenses (user_id,title,amount,category,expense_date,description,payment_method) " +
            "VALUES (?,?,?,?,?,?,?)";
    private static final String SELECT_BY_ID =
            "SELECT * FROM expenses WHERE id=?";
    private static final String SELECT_BY_USER =
            "SELECT * FROM expenses WHERE user_id=? ORDER BY expense_date DESC, id DESC";
    private static final String SELECT_DATE_RANGE =
            "SELECT * FROM expenses WHERE user_id=? AND expense_date BETWEEN ? AND ? ORDER BY expense_date DESC";
    private static final String SELECT_BY_CATEGORY =
            "SELECT * FROM expenses WHERE user_id=? AND category=? ORDER BY expense_date DESC";
    private static final String SELECT_BY_MONTH =
            "SELECT * FROM expenses WHERE user_id=? AND YEAR(expense_date)=? AND MONTH(expense_date)=? " +
            "ORDER BY expense_date DESC";
    private static final String SELECT_BY_YEAR =
            "SELECT * FROM expenses WHERE user_id=? AND YEAR(expense_date)=? ORDER BY expense_date DESC";
    private static final String SEARCH =
            "SELECT * FROM expenses WHERE user_id=? AND (title LIKE ? OR description LIKE ?) ORDER BY expense_date DESC";
    private static final String UPDATE =
            "UPDATE expenses SET title=?,amount=?,category=?,expense_date=?,description=?,payment_method=? WHERE id=?";
    private static final String DELETE =
            "DELETE FROM expenses WHERE id=?";
    private static final String CAT_TOTALS =
            "SELECT category, SUM(amount) FROM expenses WHERE user_id=? GROUP BY category";
    private static final String CAT_TOTALS_MONTH =
            "SELECT category, SUM(amount) FROM expenses WHERE user_id=? AND YEAR(expense_date)=? AND MONTH(expense_date)=? GROUP BY category";
    private static final String MONTHLY_TOTALS =
            "SELECT MONTH(expense_date) AS m, SUM(amount) FROM expenses WHERE user_id=? AND YEAR(expense_date)=? GROUP BY m ORDER BY m";
    private static final String TOTAL_SPENDING =
            "SELECT COALESCE(SUM(amount),0) FROM expenses WHERE user_id=?";
    private static final String MONTHLY_SPENDING =
            "SELECT COALESCE(SUM(amount),0) FROM expenses WHERE user_id=? AND YEAR(expense_date)=? AND MONTH(expense_date)=?";
    private static final String COUNT_BY_USER =
            "SELECT COUNT(*) FROM expenses WHERE user_id=?";

    // ── CRUD ──────────────────────────────────────────────────────────────────

    @Override
    public void create(Expense e) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getUserId());
            ps.setString(2, e.getTitle());
            ps.setBigDecimal(3, e.getAmount());
            ps.setString(4, e.getCategory().name());
            ps.setDate(5, Date.valueOf(e.getExpenseDate()));
            ps.setString(6, e.getDescription());
            ps.setString(7, e.getPaymentMethod());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) e.setId(keys.getInt(1));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to create expense", ex);
        }
    }

    @Override
    public Optional<Expense> findById(int id) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find expense", e);
        }
    }

    @Override
    public List<Expense> findByUser(int userId) {
        return queryList(SELECT_BY_USER, ps -> ps.setInt(1, userId));
    }

    @Override
    public List<Expense> findByDateRange(int userId, LocalDate from, LocalDate to) {
        return queryList(SELECT_DATE_RANGE, ps -> {
            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(from));
            ps.setDate(3, Date.valueOf(to));
        });
    }

    @Override
    public List<Expense> findByCategory(int userId, Category category) {
        return queryList(SELECT_BY_CATEGORY, ps -> {
            ps.setInt(1, userId);
            ps.setString(2, category.name());
        });
    }

    @Override
    public List<Expense> findByMonth(int userId, int year, int month) {
        return queryList(SELECT_BY_MONTH, ps -> {
            ps.setInt(1, userId);
            ps.setInt(2, year);
            ps.setInt(3, month);
        });
    }

    @Override
    public List<Expense> findByYear(int userId, int year) {
        return queryList(SELECT_BY_YEAR, ps -> {
            ps.setInt(1, userId);
            ps.setInt(2, year);
        });
    }

    @Override
    public List<Expense> search(int userId, String keyword) {
        String like = "%" + keyword + "%";
        return queryList(SEARCH, ps -> {
            ps.setInt(1, userId);
            ps.setString(2, like);
            ps.setString(3, like);
        });
    }

    @Override
    public void update(Expense e) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, e.getTitle());
            ps.setBigDecimal(2, e.getAmount());
            ps.setString(3, e.getCategory().name());
            ps.setDate(4, Date.valueOf(e.getExpenseDate()));
            ps.setString(5, e.getDescription());
            ps.setString(6, e.getPaymentMethod());
            ps.setInt(7, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to update expense", ex);
        }
    }

    @Override
    public void delete(int expenseId) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, expenseId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete expense", e);
        }
    }

    // ── Analytics ─────────────────────────────────────────────────────────────

    @Override
    public Map<Category, BigDecimal> getCategoryTotals(int userId) {
        Map<Category, BigDecimal> map = new LinkedHashMap<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(CAT_TOTALS)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    map.put(Category.fromString(rs.getString(1)), rs.getBigDecimal(2));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get category totals", e);
        }
        return map;
    }

    @Override
    public Map<Category, BigDecimal> getCategoryTotalsForMonth(int userId, int year, int month) {
        Map<Category, BigDecimal> map = new LinkedHashMap<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(CAT_TOTALS_MONTH)) {
            ps.setInt(1, userId); ps.setInt(2, year); ps.setInt(3, month);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    map.put(Category.fromString(rs.getString(1)), rs.getBigDecimal(2));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get monthly category totals", e);
        }
        return map;
    }

    @Override
    public Map<Integer, BigDecimal> getMonthlyTotals(int userId, int year) {
        Map<Integer, BigDecimal> map = new LinkedHashMap<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(MONTHLY_TOTALS)) {
            ps.setInt(1, userId); ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getInt(1), rs.getBigDecimal(2));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get monthly totals", e);
        }
        return map;
    }

    @Override
    public BigDecimal getTotalSpending(int userId) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(TOTAL_SPENDING)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get total spending", e);
        }
    }

    @Override
    public BigDecimal getMonthlySpending(int userId, int year, int month) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(MONTHLY_SPENDING)) {
            ps.setInt(1, userId); ps.setInt(2, year); ps.setInt(3, month);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get monthly spending", e);
        }
    }

    @Override
    public int countByUser(int userId) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_BY_USER)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to count expenses", e);
        }
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    @FunctionalInterface
    interface PSetter { void set(PreparedStatement ps) throws SQLException; }

    private List<Expense> queryList(String sql, PSetter setter) {
        List<Expense> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.set(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Query failed: " + sql, e);
        }
        return list;
    }

    private Expense mapRow(ResultSet rs) throws SQLException {
        Expense e = new Expense();
        e.setId(rs.getInt("id"));
        e.setUserId(rs.getInt("user_id"));
        e.setTitle(rs.getString("title"));
        e.setAmount(rs.getBigDecimal("amount"));
        e.setCategory(Category.fromString(rs.getString("category")));
        e.setExpenseDate(rs.getDate("expense_date").toLocalDate());
        e.setDescription(rs.getString("description"));
        e.setPaymentMethod(rs.getString("payment_method"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) e.setCreatedAt(ca.toLocalDateTime());
        Timestamp ua = rs.getTimestamp("updated_at");
        if (ua != null) e.setUpdatedAt(ua.toLocalDateTime());
        return e;
    }
}
