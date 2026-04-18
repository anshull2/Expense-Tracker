package com.expensetracker.model;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Holds aggregated expense summary data for reporting.
 */
public class ExpenseSummary {

    private int    year;
    private int    month;           // 0 = annual summary
    private BigDecimal totalAmount  = BigDecimal.ZERO;
    private int        totalCount   = 0;
    private Map<Category, BigDecimal> categoryTotals = new HashMap<>();
    private Map<Category, Integer>    categoryCounts = new HashMap<>();

    public ExpenseSummary(int year, int month) {
        this.year  = year;
        this.month = month;
    }

    // ── Accumulation helpers ──────────────────────────────────────────────────

    public void addExpense(Expense e) {
        totalAmount = totalAmount.add(e.getAmount());
        totalCount++;
        categoryTotals.merge(e.getCategory(), e.getAmount(), BigDecimal::add);
        categoryCounts.merge(e.getCategory(), 1, Integer::sum);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public int        getYear()          { return year; }
    public int        getMonth()         { return month; }
    public BigDecimal getTotalAmount()   { return totalAmount; }
    public int        getTotalCount()    { return totalCount; }
    public Map<Category, BigDecimal> getCategoryTotals() { return categoryTotals; }
    public Map<Category, Integer>    getCategoryCounts() { return categoryCounts; }

    public BigDecimal getCategoryTotal(Category c) {
        return categoryTotals.getOrDefault(c, BigDecimal.ZERO);
    }

    /** Percentage share of a category in the total. Returns 0 if total is zero. */
    public double getCategoryPercentage(Category c) {
        if (totalAmount.compareTo(BigDecimal.ZERO) == 0) return 0.0;
        return getCategoryTotal(c).doubleValue() / totalAmount.doubleValue() * 100.0;
    }
}
