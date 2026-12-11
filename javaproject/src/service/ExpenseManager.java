package service;

import exception.InvalidExpenseException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import model.Category;
import model.Expense;

public class ExpenseManager {
    private static final String CSV_FILE = "expenses.csv";
    private final List<Expense> expenses = new ArrayList<>();
    private int nextId = 1;

    public ExpenseManager() {
        loadFromCsv();
    }

    public Expense addExpense(Category category, double amount, String note, LocalDate date)
            throws InvalidExpenseException {
        if (category == null) {
            throw new InvalidExpenseException("Category cannot be null.");
        }
        if (amount <= 0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new InvalidExpenseException("Amount must be a valid positive number.");
        }
        if (date == null) {
            throw new InvalidExpenseException("Date cannot be null.");
        }

        String cleanNote = (note == null || note.isBlank()) ? "No note" : note.trim();
        Expense expense = new Expense(nextId++, category, amount, cleanNote, date);
        expenses.add(expense);
        saveToCsv();
        return expense;
    }

    public List<Expense> getAllExpenses() {
        return new ArrayList<>(expenses);
    }

    public List<Expense> getByCategory(Category category) {
        List<Expense> filtered = new ArrayList<>();
        for (Expense expense : expenses) {
            if (expense.getCategory() == category) {
                filtered.add(expense);
            }
        }
        return filtered;
    }

    public double getTotalSpent() {
        double total = 0;
        for (Expense expense : expenses) {
            total += expense.getAmount();
        }
        return total;
    }

    public double getTotalExpense() {
        return getTotalSpent();
    }

    public Map<Category, Double> getCategoryTotals() {
        Map<Category, Double> totals = new EnumMap<>(Category.class);
        for (Category category : Category.values()) {
            totals.put(category, 0.0);
        }
        for (Expense expense : expenses) {
            Category cat = expense.getCategory();
            totals.put(cat, totals.get(cat) + expense.getAmount());
        }
        return totals;
    }

    public boolean deleteExpenseById(int id) {
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId() == id) {
                expenses.remove(i);
                saveToCsv();
                return true;
            }
        }
        return false;
    }

    private void loadFromCsv() {
        File file = new File(CSV_FILE);
        if (!file.exists()) {
            return;
        }

        int maxId = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", 5);
                if (parts.length < 5) {
                    continue;
                }
                int id = Integer.parseInt(parts[0].trim());
                Category category = Category.valueOf(parts[1].trim());
                double amount = Double.parseDouble(parts[2].trim());
                String note = parts[3].replace("&#44;", ",");
                LocalDate date = LocalDate.parse(parts[4].trim());

                expenses.add(new Expense(id, category, amount, note, date));
                if (id > maxId) {
                    maxId = id;
                }
            }
            nextId = maxId + 1;
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Warning: Could not read " + CSV_FILE + " (" + e.getMessage() + ")");
        }
    }

    private void saveToCsv() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CSV_FILE))) {
            for (Expense expense : expenses) {
                String safeNote = expense.getNote().replace(",", "&#44;");
                String row = expense.getId() + ","
                        + expense.getCategory().name() + ","
                        + expense.getAmount() + ","
                        + safeNote + ","
                        + expense.getDate();
                writer.write(row);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Warning: Could not save to " + CSV_FILE + " (" + e.getMessage() + ")");
        }
    }
}