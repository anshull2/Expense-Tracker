package com.expensetracker.dao;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Data-access contract for Expense operations.
 */
public interface ExpenseDAO {

    void             create(Expense expense);
    Optional<Expense> findById(int id);

    /** All expenses for a user, most-recent first. */
    List<Expense>    findByUser(int userId);

    /** Expenses for a user within an inclusive date range. */
    List<Expense>    findByDateRange(int userId, LocalDate from, LocalDate to);

    /** Expenses for a user in a given category. */
    List<Expense>    findByCategory(int userId, Category category);

    /** Expenses for a user in a specific year-month (1-12). */
    List<Expense>    findByMonth(int userId, int year, int month);

    /** Expenses for a user in a specific year. */
    List<Expense>    findByYear(int userId, int year);

    /** Full-text search on title + description. */
    List<Expense>    search(int userId, String keyword);

    void             update(Expense expense);
    void             delete(int expenseId);

    /** Total spending per category for a user (all time). */
    Map<Category, BigDecimal> getCategoryTotals(int userId);

    /** Total spending per category for a specific month. */
    Map<Category, BigDecimal> getCategoryTotalsForMonth(int userId, int year, int month);

    /** Monthly totals for a given year (key = month 1-12). */
    Map<Integer, BigDecimal> getMonthlyTotals(int userId, int year);

    /** Grand total spending for a user. */
    BigDecimal getTotalSpending(int userId);

    /** Total spending for a user in a specific month. */
    BigDecimal getMonthlySpending(int userId, int year, int month);

    /** Number of expenses recorded for a user. */
    int countByUser(int userId);
}
