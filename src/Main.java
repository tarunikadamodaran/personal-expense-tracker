import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final String DATA_FILE = "expenses.csv";

    public static void main(String[] args) {
        ExpenseManager manager = new ExpenseManager(DATA_FILE);
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Personal Expense Tracker ===");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt(scanner, "Choose an option: ");

            switch (choice) {
                case 1 -> handleAddExpense(scanner, manager);
                case 2 -> printExpenseList(manager.getAllExpenses(), "All Expenses");
                case 3 -> handleFilterByCategory(scanner, manager);
                case 4 -> handleDeleteExpense(scanner, manager);
                case 5 -> printSummary(manager);
                case 6 -> {
                    running = false;
                    System.out.println("Exiting. Your data is saved in " + DATA_FILE);
                }
                default -> System.out.println("Invalid option. Please enter 1-6.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n1. Add Expense");
        System.out.println("2. View All Expenses");
        System.out.println("3. Filter by Category");
        System.out.println("4. Delete Expense by ID");
        System.out.println("5. View Summary (Total & Category Breakdown)");
        System.out.println("6. Exit");
    }

    private static void handleAddExpense(Scanner scanner, ExpenseManager manager) {
        String title = readNonEmptyString(scanner, "Title: ");
        double amount = readPositiveDouble(scanner, "Amount: ");
        String category = readNonEmptyString(scanner, "Category (e.g., Food, Travel, Study): ");
        LocalDate date = readDate(scanner, "Date (YYYY-MM-DD, or press Enter for today): ");

        Expense created = manager.addExpense(title, amount, category, date);
        System.out.println("Added: " + created);
    }

    private static void handleFilterByCategory(Scanner scanner, ExpenseManager manager) {
        String category = readNonEmptyString(scanner, "Enter category: ");
        List<Expense> matches = manager.getExpensesByCategory(category);
        printExpenseList(matches, "Expenses in '" + category + "'");
    }

    private static void handleDeleteExpense(Scanner scanner, ExpenseManager manager) {
        int id = readInt(scanner, "Enter Expense ID to delete: ");
        if (manager.deleteExpenseById(id)) {
            System.out.println("Deleted expense #" + id);
        } else {
            System.out.println("No expense found with ID #" + id);
        }
    }

    private static void printSummary(ExpenseManager manager) {
        System.out.printf("Total Spent: %.2f%n", manager.getTotalAmount());
        Map<String, Double> byCategory = manager.getCategoryTotals();
        if (byCategory.isEmpty()) {
            System.out.println("No category data available.");
            return;
        }
        System.out.println("By Category:");
        for (Map.Entry<String, Double> entry : byCategory.entrySet()) {
            System.out.printf("  - %s: %.2f%n", entry.getKey(), entry.getValue());
        }
    }

    private static void printExpenseList(List<Expense> list, String header) {
        System.out.println("\n--- " + header + " ---");
        if (list.isEmpty()) {
            System.out.println("No expenses found.");
            return;
        }
        for (Expense e : list) {
            System.out.println(e);
        }
    }

    private static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty.");
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readPositiveDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                double val = Double.parseDouble(line);
                if (val > 0) {
                    return val;
                }
                System.out.println("Amount must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static LocalDate readDate(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Use YYYY-MM-DD (e.g., 2026-12-10).");
            }
        }
    }
}