import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class Expense {
    private final int id;
    private final String title;
    private final double amount;
    private final String category;
    private final LocalDate date;

    public Expense(int id, String title, double amount, String category, LocalDate date) {
        this.id = id;
        this.title = title.trim();
        this.amount = amount;
        this.category = category.trim();
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public double getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public LocalDate getDate() {
        return date;
    }

    public String toCsvLine() {
        String safeTitle = title.replace(",", " ");
        String safeCategory = category.replace(",", " ");
        return id + "," + safeTitle + "," + amount + "," + safeCategory + "," + date;
    }

    public static Expense fromCsvLine(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length != 5) {
            throw new IllegalArgumentException("Malformed CSV line: " + line);
        }
        try {
            int id = Integer.parseInt(parts[0].trim());
            String title = parts[1].trim();
            double amount = Double.parseDouble(parts[2].trim());
            String category = parts[3].trim();
            LocalDate date = LocalDate.parse(parts[4].trim());
            return new Expense(id, title, amount, category, date);
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid field value in CSV line: " + line, e);
        }
    }

    @Override
    public String toString() {
        return String.format("#%d | %s | %s | %.2f | %s",
                id, date, category, amount, title);
    }
}