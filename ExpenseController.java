package com.expensetracker.controller;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.ExpenseSummary;
import com.expensetracker.service.ExpenseService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Controller layer for expense operations.
 */
public class ExpenseController {

    private final ExpenseService expenseService;
    private final UserController userController;

    public ExpenseController(UserController userController) {
        this.expenseService = new ExpenseService();
        this.userController = userController;
    }

    private int uid() { return userController.getCurrentUser().getId(); }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    public String addExpense(String title, String amountStr, String categoryStr,
                             LocalDate date, String description, String paymentMethod) {
        try {
            BigDecimal amount = parseBD(amountStr);
            Category   cat    = Category.fromString(categoryStr);
            expenseService.addExpense(uid(), title, amount, cat, date, description, paymentMethod);
            return null;
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    public List<Expense> getAllExpenses() {
        try { return expenseService.getAllExpenses(uid()); }
        catch (Exception e) { return Collections.emptyList(); }
    }

    public Expense getExpenseById(int id) {
        try { return expenseService.getExpenseById(id); }
        catch (Exception e) { return null; }
    }

    public List<Expense> getExpensesByDateRange(LocalDate from, LocalDate to) {
        try { return expenseService.getExpensesByDateRange(uid(), from, to); }
        catch (Exception e) { return Collections.emptyList(); }
    }

    public List<Expense> getExpensesByCategory(Category category) {
        try { return expenseService.getExpensesByCategory(uid(), category); }
        catch (Exception e) { return Collections.emptyList(); }
    }

    public List<Expense> getExpensesByMonth(int year, int month) {
        try { return expenseService.getExpensesByMonth(uid(), year, month); }
        catch (Exception e) { return Collections.emptyList(); }
    }

    public List<Expense> searchExpenses(String keyword) {
        try { return expenseService.searchExpenses(uid(), keyword); }
        catch (Exception e) { return Collections.emptyList(); }
    }

    public String updateExpense(int expenseId, String title, String amountStr,
                                String categoryStr, LocalDate date,
                                String description, String paymentMethod) {
        try {
            expenseService.updateExpense(uid(), expenseId, title, parseBD(amountStr),
                    Category.fromString(categoryStr), date, description, paymentMethod);
            return null;
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    public String deleteExpense(int expenseId) {
        try {
            expenseService.deleteExpense(uid(), expenseId);
            return null;
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    // ── Analytics ─────────────────────────────────────────────────────────────

    public Map<Category, BigDecimal> getCategoryBreakdown() {
        try { return expenseService.getCategoryBreakdown(uid()); }
        catch (Exception e) { return Collections.emptyMap(); }
    }

    public Map<Category, BigDecimal> getCategoryBreakdownForMonth(int year, int month) {
        try { return expenseService.getCategoryBreakdownForMonth(uid(), year, month); }
        catch (Exception e) { return Collections.emptyMap(); }
    }

    public Map<Integer, BigDecimal> getMonthlyTotals(int year) {
        try { return expenseService.getMonthlyTotals(uid(), year); }
        catch (Exception e) { return Collections.emptyMap(); }
    }

    public BigDecimal getTotalSpending() {
        try { return expenseService.getTotalSpending(uid()); }
        catch (Exception e) { return BigDecimal.ZERO; }
    }

    public BigDecimal getMonthlySpending(int year, int month) {
        try { return expenseService.getMonthlySpending(uid(), year, month); }
        catch (Exception e) { return BigDecimal.ZERO; }
    }

    public ExpenseSummary getMonthlySummary(int year, int month) {
        return expenseService.getMonthlySummary(uid(), year, month);
    }

    public ExpenseSummary getAnnualSummary(int year) {
        return expenseService.getAnnualSummary(uid(), year);
    }

    public int getExpenseCount() {
        try { return expenseService.getExpenseCount(uid()); }
        catch (Exception e) { return 0; }
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private BigDecimal parseBD(String s) {
        try { return new BigDecimal(s.trim()); }
        catch (Exception e) { throw new IllegalArgumentException("Invalid amount: " + s); }
    }
}
