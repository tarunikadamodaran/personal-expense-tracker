import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExpenseManager {
    private final List<Expense> expenses = new ArrayList<>();
    private final String storageFilePath;
    private int nextId = 1;

    public ExpenseManager(String storageFilePath) {
        this.storageFilePath = storageFilePath;
        loadFromFile();
    }

    public Expense addExpense(String title, double amount, String category, LocalDate date) {
        Expense expense = new Expense(nextId++, title, amount, category, date);
        expenses.add(expense);
        saveToFile();
        return expense;
    }

    public boolean deleteExpenseById(int id) {
        boolean removed = expenses.removeIf(e -> e.getId() == id);
        if (removed) {
            saveToFile();
        }
        return removed;
    }

    public List<Expense> getAllExpenses() {
        return new ArrayList<>(expenses);
    }

    public List<Expense> getExpensesByCategory(String category) {
        String target = category.trim().toLowerCase();
        List<Expense> filtered = new ArrayList<>();
        for (Expense e : expenses) {
            if (e.getCategory().toLowerCase().equals(target)) {
                filtered.add(e);
            }
        }
        return filtered;
    }

    public double getTotalAmount() {
        double total = 0.0;
        for (Expense e : expenses) {
            total += e.getAmount();
        }
        return total;
    }

    public Map<String, Double> getCategoryTotals() {
        Map<String, Double> totals = new HashMap<>();
        for (Expense e : expenses) {
            totals.merge(e.getCategory(), e.getAmount(), Double::sum);
        }
        return totals;
    }

    private void loadFromFile() {
        File file = new File(storageFilePath);
        if (!file.exists()) {
            return;
        }

        int maxId = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                try {
                    Expense exp = Expense.fromCsvLine(line);
                    expenses.add(exp);
                    if (exp.getId() > maxId) {
                        maxId = exp.getId();
                    }
                } catch (IllegalArgumentException ex) {
                    System.out.println("Skipping corrupted record: " + ex.getMessage());
                }
            }
            nextId = maxId + 1;
        } catch (IOException e) {
            System.out.println("Could not load saved expenses: " + e.getMessage());
        }
    }

    private void saveToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(storageFilePath))) {
            for (Expense e : expenses) {
                writer.println(e.toCsvLine());
            }
        } catch (IOException e) {
            System.out.println("Failed to save expenses: " + e.getMessage());
        }
    }
}