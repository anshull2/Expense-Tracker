package com.expensetracker.model;

/**
 * Supported expense categories.
 */
public enum Category {
    FOOD("Food & Dining"),
    TRAVEL("Travel & Transport"),
    BILLS("Bills & Utilities"),
    SHOPPING("Shopping"),
    ENTERTAINMENT("Entertainment"),
    HEALTH("Health & Medical"),
    EDUCATION("Education"),
    PERSONAL("Personal Care"),
    INVESTMENT("Investments & Savings"),
    OTHER("Other");

    private final String displayName;

    Category(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }

    /** Case-insensitive lookup; returns OTHER if not matched. */
    public static Category fromString(String s) {
        if (s == null) return OTHER;
        for (Category c : values()) {
            if (c.name().equalsIgnoreCase(s) || c.displayName.equalsIgnoreCase(s)) return c;
        }
        return OTHER;
    }

    @Override
    public String toString() { return displayName; }
}
