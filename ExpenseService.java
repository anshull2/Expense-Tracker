package com.expensetracker.service;

import com.expensetracker.dao.ExpenseDAO;
import com.expensetracker.dao.ExpenseDAOImpl;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.ExpenseSummary;
import com.expensetracker.util.ValidationUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Business-logic layer for expense operations and analytics.
 */
public class ExpenseService {

    private final ExpenseDAO expenseDAO;

    public ExpenseService() {
        this.expenseDAO = new ExpenseDAOImpl();
    }

    ExpenseService(ExpenseDAO expenseDAO) {
        this.expenseDAO = expenseDAO;
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    public Expense addExpense(int userId, String title, BigDecimal amount,
                              Category category, LocalDate date,
                              String description, String paymentMethod) {
        validateExpenseInputs(title, amount, category, date);

        Expense e = new Expense(userId, title.trim(), amount, category,
                                date, description, paymentMethod);
        expenseDAO.create(e);
        return e;
    }

    public Expense getExpenseById(int expenseId) {
        return expenseDAO.findById(expenseId)
                .orElseThrow(() -> new IllegalArgumentException("Expense not found: " + expenseId));
    }

    public List<Expense> getAllExpenses(int userId) {
        return expenseDAO.findByUser(userId);
    }

    public List<Expense> getExpensesByDateRange(int userId, LocalDate from, LocalDate to) {
        if (from.isAfter(to))
            throw new IllegalArgumentException("'From' date must be before 'To' date.");
        return expenseDAO.findByDateRange(userId, from, to);
    }

    public List<Expense> getExpensesByCategory(int userId, Category category) {
        return expenseDAO.findByCategory(userId, category);
    }

    public List<Expense> getExpensesByMonth(int userId, int year, int month) {
        validateYearMonth(year, month);
        return expenseDAO.findByMonth(userId, year, month);
    }

    public List<Expense> getExpensesByYear(int userId, int year) {
        return expenseDAO.findByYear(userId, year);
    }

    public List<Expense> searchExpenses(int userId, String keyword) {
        if (!ValidationUtil.isNotBlank(keyword))
            throw new IllegalArgumentException("Search keyword cannot be blank.");
        return expenseDAO.search(userId, keyword.trim());
    }

    public void updateExpense(int userId, int expenseId, String title, BigDecimal amount,
                              Category category, LocalDate date,
                              String description, String paymentMethod) {
        Expense existing = getExpenseById(expenseId);
        if (existing.getUserId() != userId)
            throw new SecurityException("Access denied: expense does not belong to this user.");
        validateExpenseInputs(title, amount, category, date);

        existing.setTitle(title.trim());
        existing.setAmount(amount);
        existing.setCategory(category);
        existing.setExpenseDate(date);
        existing.setDescription(description);
        existing.setPaymentMethod(paymentMethod);
        expenseDAO.update(existing);
    }

    public void deleteExpense(int userId, int expenseId) {
        Expense existing = getExpenseById(expenseId);
        if (existing.getUserId() != userId)
            throw new SecurityException("Access denied: expense does not belong to this user.");
        expenseDAO.delete(expenseId);
    }

    // ── Analytics ─────────────────────────────────────────────────────────────

    public Map<Category, BigDecimal> getCategoryBreakdown(int userId) {
        return expenseDAO.getCategoryTotals(userId);
    }

    public Map<Category, BigDecimal> getCategoryBreakdownForMonth(int userId, int year, int month) {
        validateYearMonth(year, month);
        return expenseDAO.getCategoryTotalsForMonth(userId, year, month);
    }

    public Map<Integer, BigDecimal> getMonthlyTotals(int userId, int year) {
        return expenseDAO.getMonthlyTotals(userId, year);
    }

    public BigDecimal getTotalSpending(int userId) {
        return expenseDAO.getTotalSpending(userId);
    }

    public BigDecimal getMonthlySpending(int userId, int year, int month) {
        validateYearMonth(year, month);
        return expenseDAO.getMonthlySpending(userId, year, month);
    }

    public int getExpenseCount(int userId) {
        return expenseDAO.countByUser(userId);
    }

    /**
     * Build a full monthly summary with category breakdown for a given month.
     */
    public ExpenseSummary getMonthlySummary(int userId, int year, int month) {
        validateYearMonth(year, month);
        ExpenseSummary summary = new ExpenseSummary(year, month);
        List<Expense> expenses = expenseDAO.findByMonth(userId, year, month);
        expenses.forEach(summary::addExpense);
        return summary;
    }

    /**
     * Build an annual summary with category breakdown.
     */
    public ExpenseSummary getAnnualSummary(int userId, int year) {
        ExpenseSummary summary = new ExpenseSummary(year, 0);
        List<Expense> expenses = expenseDAO.findByYear(userId, year);
        expenses.forEach(summary::addExpense);
        return summary;
    }

    // ── Validation helpers ────────────────────────────────────────────────────

    private void validateExpenseInputs(String title, BigDecimal amount, Category category, LocalDate date) {
        if (!ValidationUtil.isNotBlank(title))
            throw new IllegalArgumentException("Expense title is required.");
        if (!ValidationUtil.isValidAmount(amount))
            throw new IllegalArgumentException("Amount must be greater than zero.");
        if (category == null)
            throw new IllegalArgumentException("Category is required.");
        if (date == null)
            throw new IllegalArgumentException("Date is required.");
        if (date.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Expense date cannot be in the future.");
    }

    private void validateYearMonth(int year, int month) {
        if (year < 2000 || year > 2100)
            throw new IllegalArgumentException("Invalid year: " + year);
        if (month < 1 || month > 12)
            throw new IllegalArgumentException("Month must be between 1 and 12.");
    }
}
