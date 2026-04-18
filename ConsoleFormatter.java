package com.expensetracker.util;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;

import java.math.BigDecimal;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pretty-print helpers for the console UI.
 */
public class ConsoleFormatter {

    public static final String RESET  = "\u001B[0m";
    public static final String BOLD   = "\u001B[1m";
    public static final String CYAN   = "\u001B[36m";
    public static final String GREEN  = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String RED    = "\u001B[31m";
    public static final String BLUE   = "\u001B[34m";

    private static final int LINE_WIDTH = 70;
    private static final String CURRENCY = "₹";

    private ConsoleFormatter() {}

    public static void printHeader(String title) {
        printLine('=');
        System.out.println(BOLD + CYAN + center(title, LINE_WIDTH) + RESET);
        printLine('=');
    }

    public static void printSectionHeader(String title) {
        System.out.println();
        System.out.println(BOLD + YELLOW + "── " + title + " " + "─".repeat(Math.max(0, LINE_WIDTH - title.length() - 4)) + RESET);
    }

    public static void printLine(char ch) {
        System.out.println(String.valueOf(ch).repeat(LINE_WIDTH));
    }

    public static void printSuccess(String msg) {
        System.out.println(GREEN + "✔ " + msg + RESET);
    }

    public static void printError(String msg) {
        System.out.println(RED + "✖ " + msg + RESET);
    }

    public static void printInfo(String msg) {
        System.out.println(BLUE + "ℹ " + msg + RESET);
    }

    public static void printExpenseTable(List<Expense> expenses) {
        if (expenses.isEmpty()) {
            printInfo("No expenses found.");
            return;
        }
        String fmt = "%-5s %-22s %-14s %10s  %-12s  %-10s%n";
        System.out.printf(BOLD + fmt + RESET,
                "ID", "Title", "Category", "Amount", "Date", "Payment");
        printLine('-');
        for (Expense e : expenses) {
            System.out.printf(fmt,
                    e.getId(),
                    truncate(e.getTitle(), 22),
                    truncate(e.getCategory().getDisplayName(), 14),
                    CURRENCY + String.format("%,.2f", e.getAmount()),
                    e.getExpenseDate().toString(),
                    e.getPaymentMethod() == null ? "" : e.getPaymentMethod());
        }
        printLine('-');
        BigDecimal total = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.printf(BOLD + "%-55s %10s%n" + RESET,
                "Total (" + expenses.size() + " records)",
                CURRENCY + String.format("%,.2f", total));
    }

    public static void printCategoryBreakdown(Map<Category, BigDecimal> totals, BigDecimal grandTotal) {
        if (totals.isEmpty()) { printInfo("No data."); return; }
        System.out.printf(BOLD + "%-20s  %12s  %8s%n" + RESET, "Category", "Amount", "Share");
        printLine('-');
        totals.entrySet().stream()
              .sorted(Map.Entry.<Category, BigDecimal>comparingByValue().reversed())
              .forEach(entry -> {
                  double pct = grandTotal.compareTo(BigDecimal.ZERO) == 0 ? 0.0
                          : entry.getValue().doubleValue() / grandTotal.doubleValue() * 100.0;
                  System.out.printf("%-20s  %12s  %7.1f%%%n",
                          entry.getKey().getDisplayName(),
                          CURRENCY + String.format("%,.2f", entry.getValue()),
                          pct);
              });
        printLine('-');
        System.out.printf(BOLD + "%-20s  %12s  %7.1f%%%n" + RESET,
                "TOTAL", CURRENCY + String.format("%,.2f", grandTotal), 100.0);
    }

    public static void printMonthlyTotals(Map<Integer, BigDecimal> monthly, int year) {
        System.out.printf(BOLD + "%-12s  %14s%n" + RESET, "Month", "Amount");
        printLine('-');
        BigDecimal yearTotal = BigDecimal.ZERO;
        for (int m = 1; m <= 12; m++) {
            BigDecimal amt = monthly.getOrDefault(m, BigDecimal.ZERO);
            String monthName = Month.of(m).getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                    + " " + year;
            System.out.printf("%-12s  %14s%n", monthName,
                    CURRENCY + String.format("%,.2f", amt));
            yearTotal = yearTotal.add(amt);
        }
        printLine('-');
        System.out.printf(BOLD + "%-12s  %14s%n" + RESET,
                "YEAR TOTAL", CURRENCY + String.format("%,.2f", yearTotal));
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    private static String center(String s, int width) {
        if (s.length() >= width) return s;
        int pad = (width - s.length()) / 2;
        return " ".repeat(pad) + s;
    }
}
