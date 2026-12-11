package model;

import java.time.LocalDate;

public class Expense {
    private final int id;
    private final Category category;
    private final double amount;
    private final String note;
    private final LocalDate date;

    public Expense(int id, Category category, double amount, String note, LocalDate date) {
        this.id = id;
        this.category = category;
        this.amount = amount;
        this.note = note;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    public String getNote() {
        return note;
    }

    public LocalDate getDate() {
        return date;
    }

    @Override
    public String toString() {
        return String.format("#%d | %s | Rs. %.2f | %s | %s",
                id, category, amount, note, date);
    }
}