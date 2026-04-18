package com.expensetracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a single expense transaction.
 */
public class Expense {

    private int          id;
    private int          userId;
    private String       title;
    private BigDecimal   amount;
    private Category     category;
    private LocalDate    expenseDate;
    private String       description;
    private String       paymentMethod;   // Cash, Card, UPI, etc.
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ── Constructors ──────────────────────────────────────────────────────────

    public Expense() {}

    public Expense(int userId, String title, BigDecimal amount,
                   Category category, LocalDate expenseDate,
                   String description, String paymentMethod) {
        this.userId        = userId;
        this.title         = title;
        this.amount        = amount;
        this.category      = category;
        this.expenseDate   = expenseDate;
        this.description   = description;
        this.paymentMethod = paymentMethod;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public int         getId()                         { return id; }
    public void        setId(int id)                   { this.id = id; }

    public int         getUserId()                     { return userId; }
    public void        setUserId(int userId)           { this.userId = userId; }

    public String      getTitle()                      { return title; }
    public void        setTitle(String title)          { this.title = title; }

    public BigDecimal  getAmount()                     { return amount; }
    public void        setAmount(BigDecimal amount)    { this.amount = amount; }

    public Category    getCategory()                        { return category; }
    public void        setCategory(Category category)       { this.category = category; }

    public LocalDate   getExpenseDate()                          { return expenseDate; }
    public void        setExpenseDate(LocalDate expenseDate)     { this.expenseDate = expenseDate; }

    public String      getDescription()                           { return description; }
    public void        setDescription(String description)         { this.description = description; }

    public String      getPaymentMethod()                              { return paymentMethod; }
    public void        setPaymentMethod(String paymentMethod)          { this.paymentMethod = paymentMethod; }

    public LocalDateTime getCreatedAt()                           { return createdAt; }
    public void          setCreatedAt(LocalDateTime createdAt)    { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt()                           { return updatedAt; }
    public void          setUpdatedAt(LocalDateTime updatedAt)    { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return String.format(
            "Expense{id=%d, title='%s', amount=%.2f, category=%s, date=%s, payment=%s}",
            id, title, amount, category, expenseDate, paymentMethod);
    }
}
