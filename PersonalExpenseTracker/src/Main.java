import Client.ApiException;
import Client.ExpenseApiClient;
import Service.ExpenseService;
import java.io.Console;
import java.io.UncheckedIOException;
import java.time.DateTimeException;
import java.time.YearMonth;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ExecutionException;
import Model.Expense;
import Exception.ExpenseNotFoundException;

public class Main {
    public static void main(String[] args) {
        System.out.println("Program started");

        Thread current = Thread.currentThread();
        System.out.println("Thread name: " + current.getName());
        System.out.println("Thread ID: " + current.getId());

        current.setName("ExpenseTracker-Main");
        System.out.println("Updated thread name: " + current.getName());

        Scanner sc = new Scanner(System.in);

        // The console app now works through the Spring Boot API, so we log in first
        ExpenseApiClient api = new ExpenseApiClient(ExpenseApiClient.defaultUrl());
        if (!loginToApi(sc, api)) {
            System.out.println("Could not log in. Goodbye!");
            sc.close();
            return;
        }
        System.out.println("Logged in as " + api.getUsername() + " (" + api.getRole() + ")."
                + " All data goes through the API at " + api.getBaseUrl());

        ExpenseService service = new ExpenseService(api);

        boolean running = true;

        while (running) {
            System.out.println("\n===== PERSONAL EXPENSE TRACKER =====");
            System.out.println("1. Add Expense");
            System.out.println("2. View Expenses");
            System.out.println("3. Search Expense");
            System.out.println("4. Update Expense");
            System.out.println("5. Delete Expense");
            System.out.println("6. Calculate Total Expenses");
            System.out.println("7. Backup Expenses");
            System.out.println("8. Restore Expenses");
            System.out.println("9. Monthly Expense Report");
            System.out.println("10. Category-wise Analysis");
            System.out.println("11. Yearly Report (concurrent)");
            System.out.println("12. Check All Records (concurrent)");
            System.out.println("13. Backup as .ser (serialization)");
            System.out.println("14. Restore from .ser (serialization)");
            System.out.println("15. Export One Expense (.ser)");
            System.out.println("16. Exit");
            System.out.print("\nEnter your choice: ");

            int choice = readInt(sc);

            try {
                switch (choice) {
                    case 1: {
                        System.out.print("Enter Expense ID: ");
                        int id = readInt(sc);

                        System.out.print("Enter Amount: ");
                        double amount = readDouble(sc);

                        System.out.print("Enter Category: ");
                        String category = sc.nextLine();

                        System.out.print("Enter Date (yyyy-mm-dd): ");
                        String date = sc.nextLine();

                        System.out.print("Enter Description: ");
                        String description = sc.nextLine();

                        Expense expense = new Expense(id, amount, category, date, description);
                        System.out.println("Saving in background...");
                        service.addExpenseAsync(expense);   // returns at once, menu is free
                        break;
                    }
                    case 2: {
                        List<Expense> expenses = service.viewExpenses();

                        if (expenses.isEmpty()) {
                            System.out.println("No expenses found");
                        } else {
                            System.out.printf("%-5s %-10s %-12s %-12s %-20s%n",
                                    "ID", "Amount", "Category", "Date", "Description");
                            System.out.println("-------------------------------------------------------------");
                            for (Expense e : expenses) {
                                System.out.printf("%-5d %-10.2f %-12s %-12s %-20s%n",
                                        e.getExpenseId(), e.getAmount(), e.getCategory(),
                                        e.getDate(), e.getDescription());
                            }
                        }
                        break;
                    }
                    case 3: {
                        System.out.print("Enter Expense ID to search: ");
                        int id = readInt(sc);

                        try {
                            Expense expense = service.searchExpense(id);
                            System.out.println("Expense found:");
                            System.out.println(expense);
                        } catch (ExpenseNotFoundException | IllegalArgumentException e) {
                            System.out.println("Error: " + e.getMessage());
                        }
                        break;
                    }
                    case 4: {
                        System.out.print("Enter Expense ID to update: ");
                        int id = readInt(sc);

                        Expense existing;
                        try {
                            existing = service.searchExpense(id);
                        } catch (ExpenseNotFoundException | IllegalArgumentException e) {
                            System.out.println("Error: " + e.getMessage());
                            break;
                        }

                        System.out.println("Current details: " + existing);

                        System.out.print("Enter new Amount: ");
                        double amount = readDouble(sc);

                        System.out.print("Enter new Category: ");
                        String category = sc.nextLine();

                        System.out.print("Enter new Date (yyyy-mm-dd): ");
                        String date = sc.nextLine();

                        System.out.print("Enter new Description: ");
                        String description = sc.nextLine();

                        Expense updatedExpense = new Expense(id, amount, category, date, description);

                        try {
                            if (service.updateExpense(id, updatedExpense)) {
                                System.out.println("Expense updated successfully!");
                            } else {
                                System.out.println("Update failed!");
                            }
                        } catch (ExpenseNotFoundException | IllegalArgumentException e) {
                            System.out.println("Error: " + e.getMessage());
                        }
                        break;
                    }
                    case 5: {
                        System.out.print("Enter Expense ID to delete: ");
                        int id = readInt(sc);

                        try {
                            if (service.deleteExpense(id)) {
                                System.out.println("Expense deleted successfully!");
                            } else {
                                System.out.println("Deletion failed!");
                            }
                        } catch (ExpenseNotFoundException | IllegalArgumentException e) {
                            System.out.println("Error: " + e.getMessage());
                        }
                        break;
                    }
                    case 6: {
                        double total = service.calculateTotalExpenses();
                        System.out.printf("Total Expenses: Rs. %.2f%n", total);
                        break;
                    }
                    case 7: {
                        if (service.backupExpenses()) {
                            System.out.println("Backup completed successfully!");
                        } else {
                            System.out.println("Backup failed!");
                        }
                        break;
                    }
                    case 8: {
                        System.out.print("This will replace current expenses with the backup. Are you sure? (y/n): ");
                        String confirm = sc.nextLine().trim();
                        if (!confirm.equalsIgnoreCase("y")) {
                            System.out.println("Restore cancelled");
                            break;
                        }

                        if (service.restoreExpenses()) {
                            System.out.println("Restore completed successfully!");
                        } else {
                            System.out.println("Restore failed!");
                        }
                        break;
                    }
                    case 9: {
                        System.out.print("Enter year (e.g. 2026): ");
                        int year = readInt(sc);

                        System.out.print("Enter month (1-12): ");
                        int month = readInt(sc);

                        try {
                            YearMonth selectedMonth = YearMonth.of(year, month);
                            double total = service.calculateMonthlyTotal(selectedMonth);
                            System.out.printf("Monthly Total for %s: Rs. %.2f%n", selectedMonth, total);
                        } catch (DateTimeException e) {
                            System.out.println("Error: Invalid month or year");
                        }
                        break;
                    }
                    case 10: {
                        Map<String, Double> totals = service.calculateCategoryTotals();

                        if (totals.isEmpty()) {
                            System.out.println("No expenses found");
                            break;
                        }

                        System.out.println("\n===== CATEGORY-WISE ANALYSIS =====");
                        double overall = 0;
                        for (Map.Entry<String, Double> entry : totals.entrySet()) {
                            System.out.printf("%-12s : Rs. %.2f%n", entry.getKey(), entry.getValue());
                            overall += entry.getValue();
                        }
                        System.out.printf("%-12s : Rs. %.2f%n", "Overall", overall);

                        String highest = service.findHighestCategory();
                        System.out.println("Highest spending: " + highest
                                + " (Rs. " + String.format("%.2f", totals.get(highest)) + ")");
                        break;
                    }
                    case 11: {
                        System.out.print("Enter year (e.g. 2026): ");
                        int year = readInt(sc);
                        try {
                            Map<YearMonth, Double> report = service.generateYearlyReport(year);
                            System.out.println("\n===== YEARLY REPORT " + year + " =====");
                            double yearTotal = 0;
                            for (Map.Entry<YearMonth, Double> entry : report.entrySet()) {
                                System.out.printf("%-10s : Rs. %.2f%n", entry.getKey().getMonth(), entry.getValue());
                                yearTotal += entry.getValue();
                            }
                            System.out.printf("%-10s : Rs. %.2f%n", "TOTAL", yearTotal);
                        } catch (DateTimeException e) {
                            System.out.println("Error: Invalid year");
                        } catch (ExecutionException e) {
                            System.out.println("Error while making report: " + e.getCause().getMessage());
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            System.out.println("Report was interrupted");
                        }
                        break;
                    }
                    case 12: {
                        try {
                            System.out.println(service.checkRecordsConcurrently());
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            System.out.println("Check was interrupted");
                        }
                        break;
                    }
                    case 13: {
                        if (service.backupSerialized()) {
                            System.out.println("Serialized backup saved: Data/expenses_backup.ser");
                        } else {
                            System.out.println("Serialized backup failed!");
                        }
                        break;
                    }
                    case 14: {
                        System.out.print("This will replace current expenses with the .ser backup. Are you sure? (y/n): ");
                        String confirm = sc.nextLine().trim();
                        if (!confirm.equalsIgnoreCase("y")) {
                            System.out.println("Restore cancelled");
                            break;
                        }
                        if (service.restoreSerialized()) {
                            System.out.println("Restore from .ser completed successfully!");
                        } else {
                            System.out.println("Restore failed! Your current expenses were not changed.");
                        }
                        break;
                    }
                    case 15: {
                        System.out.print("Enter Expense ID to export: ");
                        int id = readInt(sc);
                        try {
                            Expense copy = service.exportExpense(id);
                            if (copy != null) {
                                System.out.println("Saved to Data/expense_" + id + ".ser and read back:");
                                System.out.println(copy);
                            }
                        } catch (ExpenseNotFoundException | IllegalArgumentException e) {
                            System.out.println("Error: " + e.getMessage());
                        }
                        break;
                    }
                    case 16:
                        service.shutdown();   // let background saves finish first
                        System.out.println("Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please enter 1 to 16.");
                }
            } catch (ApiException e) {
                // the API answered with an error, or it is not running
                System.out.println("Error: " + e.getMessage());
            } catch (UncheckedIOException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        sc.close();
    }

    // Logs in to the API. Uses EXPENSE_API_USERNAME / EXPENSE_API_PASSWORD if they are set,
    // otherwise asks the user. Gives 3 tries. New users can register here too.
    private static boolean loginToApi(Scanner sc, ExpenseApiClient api) {
        String envUser = System.getenv("EXPENSE_API_USERNAME");
        String envPass = System.getenv("EXPENSE_API_PASSWORD");
        if (envUser != null && envPass != null) {
            try {
                api.login(envUser, envPass);
                return true;
            } catch (ApiException e) {
                System.out.println("Login with EXPENSE_API_USERNAME failed: " + e.getMessage());
                if (e.getStatus() == 0) {
                    return false;   // API not running: asking again won't help
                }
            }
        }

        for (int attempt = 1; attempt <= 3; attempt++) {
            System.out.println("\n===== LOGIN (Expense API at " + api.getBaseUrl() + ") =====");
            System.out.println("1. Login");
            System.out.println("2. Register a new account");
            System.out.print("Enter your choice: ");
            int choice = readInt(sc);

            System.out.print("Username: ");
            String username = sc.nextLine().trim();
            String password = readPassword(sc);

            try {
                if (choice == 2) {
                    api.register(username, password);
                    System.out.println("Account created.");
                } else {
                    api.login(username, password);
                }
                return true;
            } catch (ApiException e) {
                System.out.println("Error: " + e.getMessage());
                if (e.getStatus() == 0) {
                    return false;   // API not running: asking again won't help
                }
            }
        }
        return false;
    }

    // Hides the password when running in a real terminal. IntelliJ's console can't hide it.
    private static String readPassword(Scanner sc) {
        Console console = System.console();
        if (console != null) {
            char[] chars = console.readPassword("Password: ");
            return chars == null ? "" : new String(chars);
        }
        System.out.print("Password: ");
        return sc.nextLine();
    }

    private static int readInt(Scanner sc) {
        while (true) {
            try {
                int value = sc.nextInt();
                sc.nextLine();   // clear the Enter key
                return value;
            } catch (InputMismatchException e) {
                sc.nextLine();   // throw away the bad input
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    private static double readDouble(Scanner sc) {
        while (true) {
            try {
                double value = sc.nextDouble();
                sc.nextLine();
                return value;
            } catch (InputMismatchException e) {
                sc.nextLine();
                System.out.print("Please enter a valid amount: ");
            }
        }
    }
}
