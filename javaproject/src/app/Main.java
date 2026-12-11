package app;

import exception.InvalidExpenseException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import model.Category;
import model.Expense;
import service.ExpenseManager;

public class Main {
    private static final ExpenseManager manager = new ExpenseManager();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== Personal Expense Tracker ===");
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> handleAddExpense();
                case "2" -> handleViewAll();
                case "3" -> handleViewByCategory();
                case "4" -> handleSummary();
                case "5" -> handleDeleteExpense();
                case "6" -> {
                    running = false;
                    System.out.println("Exiting... Goodbye!");
                }
                default -> System.out.println("Invalid option. Please enter 1 to 6.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n1. Add Expense");
        System.out.println("2. View All Expenses");
        System.out.println("3. Filter by Category");
        System.out.println("4. View Total & Category Summary");
        System.out.println("5. Delete Expense by ID");
        System.out.println("6. Exit");
    }

    private static void handleAddExpense() {
        try {
            Category category = promptCategory();
            System.out.print("Enter amount (Rs.): ");
            double amount = Double.parseDouble(scanner.nextLine().trim());

            System.out.print("Enter note (optional): ");
            String note = scanner.nextLine();

            System.out.print("Enter date (YYYY-MM-DD) or press Enter for today: ");
            String dateInput = scanner.nextLine().trim();
            LocalDate date = dateInput.isEmpty() ? LocalDate.now() : LocalDate.parse(dateInput);

            Expense created = manager.addExpense(category, amount, note, date);
            System.out.println("Added: " + created);
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount. Please enter a numeric value.");
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use YYYY-MM-DD (e.g., 2026-12-12).");
        } catch (InvalidExpenseException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleViewAll() {
        List<Expense> all = manager.getAllExpenses();
        if (all.isEmpty()) {
            System.out.println("No expenses recorded yet.");
            return;
        }
        System.out.println("\n--- All Expenses ---");
        for (Expense expense : all) {
            System.out.println(expense);
        }
    }

    private static void handleViewByCategory() {
        Category category = promptCategory();
        List<Expense> filtered = manager.getByCategory(category);
        if (filtered.isEmpty()) {
            System.out.println("No expenses found for category: " + category);
            return;
        }
        System.out.println("\n--- Expenses in " + category + " ---");
        for (Expense expense : filtered) {
            System.out.println(expense);
        }
    }

    private static void handleSummary() {
        System.out.println("\n--- Expense Summary ---");
        Map<Category, Double> totals = manager.getCategoryTotals();
        for (Map.Entry<Category, Double> entry : totals.entrySet()) {
            System.out.printf("%-10s : Rs. %.2f%n", entry.getKey(), entry.getValue());
        }
        System.out.printf("Total Spent: Rs. %.2f%n", manager.getTotalExpense());
    }

    private static void handleDeleteExpense() {
        try {
            System.out.print("Enter Expense ID to delete: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            boolean deleted = manager.deleteExpenseById(id);
            if (deleted) {
                System.out.println("Expense #" + id + " deleted.");
            } else {
                System.out.println("No expense found with ID #" + id);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID. Please enter a whole number.");
        }
    }

    private static Category promptCategory() {
        while (true) {
            System.out.println("Select Category:");
            Category[] values = Category.values();
            for (int i = 0; i < values.length; i++) {
                System.out.printf("%d. %s%n", i + 1, values[i]);
            }
            System.out.print("Enter number (1-" + values.length + "): ");
            try {
                int index = Integer.parseInt(scanner.nextLine().trim()) - 1;
                if (index >= 0 && index < values.length) {
                    return values[index];
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Invalid choice. Try again.");
        }
    }
}