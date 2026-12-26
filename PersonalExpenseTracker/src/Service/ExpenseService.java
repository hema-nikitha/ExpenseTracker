package Service;

import Client.ApiException;
import Client.ExpenseApiClient;
import Exception.ExpenseNotFoundException;
import Model.Expense;
import Util.FileHandler;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

// Business rules of the console app.
// The live data now lives behind the Spring Boot API: every read and write goes through ExpenseApiClient.
// FileHandler is only used for the console's own local files (auto backup and .ser backups).
public class ExpenseService {

    private final ExpenseApiClient api;
    private final FileHandler fileHandler;

    // Task 33: ExecutorService for background work
    // One thread for saving, so saves happen in the same order the user entered them
    private final ExecutorService saveExecutor = Executors.newSingleThreadExecutor(namedThreads("Saver"));
    // A small pool for reports and record processing
    private final ExecutorService workerPool = Executors.newFixedThreadPool(4, namedThreads("Worker"));
    // A scheduler for automatic backups
    private final ScheduledExecutorService backupScheduler =
            Executors.newSingleThreadScheduledExecutor(namedThreads("AutoBackup"));

    // The most recent background save (so reads can wait for it)
    private volatile Future<?> lastSave;

    public ExpenseService(ExpenseApiClient api) {
        this.api = api;
        this.fileHandler = new FileHandler();
        startAutoBackup(2);   // auto backup every 2 minutes
    }

    // Creates named daemon threads, with a handler for uncaught exceptions (Task 34)
    private static ThreadFactory namedThreads(String prefix) {
        AtomicInteger count = new AtomicInteger(1);
        return task -> {
            Thread t = new Thread(task, prefix + "-" + count.getAndIncrement());
            t.setDaemon(true);   // these threads won't stop the program from closing
            t.setUncaughtExceptionHandler((thread, ex) ->
                    System.out.println("Error in " + thread.getName() + ": " + ex.getMessage()));
            return t;
        };
    }

    // ---------- Task 28: save expenses in a background thread ----------
    public Future<?> addExpenseAsync(Expense expense) {
        lastSave = saveExecutor.submit(() -> addExpense(expense));
        return lastSave;
    }

    // Before reading or changing data, finish any save that is still running
    private void waitForPendingSaves() {
        Future<?> pending = lastSave;
        if (pending == null) {
            return;
        }
        try {
            pending.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            // Task 34: an exception thrown inside the background thread arrives here
            System.out.println("Error: background save failed: " + e.getCause().getMessage());
        }
        if (lastSave == pending) {
            lastSave = null;
        }
    }

    // Runs on the Saver thread. Checks the details here first (quick feedback),
    // then the API checks again and saves it (duplicate IDs are caught by the API: 409).
    public void addExpense(Expense expense) {
        if (expense == null) {
            System.out.println("Error: Expense details are missing");
            return;
        }

        if (expense.getExpenseId() <= 0) {
            System.out.println("Error: Invalid expense ID");
            return;
        }

        if (!isValidDetails(expense)) {
            return;   // error already printed
        }

        try {
            api.addExpense(expense);
            System.out.println("\n[Saved expense " + expense.getExpenseId() + " through the API]");
        } catch (ApiException e) {
            System.out.println("\nError: expense " + expense.getExpenseId() + " was not saved: " + e.getMessage());
        }
    }

    public Expense searchExpense(int expenseId)
            throws ExpenseNotFoundException {
        waitForPendingSaves();

        if (expenseId <= 0) {
            throw new IllegalArgumentException("Invalid expense ID");
        }

        Expense expense = api.getExpense(expenseId);   // null means 404 from the API

        if (expense == null) {
            throw new ExpenseNotFoundException(
                    "Expense not found with ID: " + expenseId
            );
        }

        return expense;
    }

    public boolean updateExpense(int expenseId, Expense updatedExpense)
            throws ExpenseNotFoundException {
        waitForPendingSaves();

        if (expenseId <= 0) {
            throw new IllegalArgumentException("Invalid expense ID");
        }

        if (updatedExpense == null) {
            throw new IllegalArgumentException("Expense details are missing");
        }

        if (updatedExpense.getExpenseId() != expenseId) {
            throw new IllegalArgumentException("Expense ID mismatch");
        }

        if (!isValidDetails(updatedExpense)) {
            return false;   // error already printed
        }

        try {
            api.updateExpense(expenseId, updatedExpense);
            return true;
        } catch (ApiException e) {
            if (e.getStatus() == 404) {
                throw new ExpenseNotFoundException("Expense not found with ID: " + expenseId);
            }
            throw e;
        }
    }

    public boolean deleteExpense(int expenseId)
            throws ExpenseNotFoundException {
        waitForPendingSaves();

        if (expenseId <= 0) {
            throw new IllegalArgumentException("Invalid expense ID");
        }

        try {
            api.deleteExpense(expenseId);
            return true;
        } catch (ApiException e) {
            if (e.getStatus() == 404) {
                throw new ExpenseNotFoundException("Expense not found with ID: " + expenseId);
            }
            throw e;
        }
    }

    public List<Expense> viewExpenses() {
        waitForPendingSaves();
        return api.getAllExpenses();
    }

    public double calculateTotalExpenses() {
        waitForPendingSaves();
        return api.getTotal();   // the API adds it up
    }

    public double calculateMonthlyTotal(YearMonth selectedMonth) {
        waitForPendingSaves();
        return api.getMonthlyTotal(selectedMonth.getYear(), selectedMonth.getMonthValue());
    }

    // ---------- Task 29: monthly reports generated concurrently ----------
    // 12 API requests (one per month) are sent at the same time by the worker pool
    public Map<YearMonth, Double> generateYearlyReport(int year)
            throws InterruptedException, ExecutionException {
        waitForPendingSaves();
        YearMonth.of(year, 1);   // throws DateTimeException for an impossible year

        Map<YearMonth, Future<Double>> futures = new TreeMap<>();
        for (int m = 1; m <= 12; m++) {
            YearMonth month = YearMonth.of(year, m);
            futures.put(month, workerPool.submit(
                    () -> api.getMonthlyTotal(month.getYear(), month.getMonthValue())));
        }

        Map<YearMonth, Double> report = new TreeMap<>();
        for (Map.Entry<YearMonth, Future<Double>> entry : futures.entrySet()) {
            report.put(entry.getKey(), entry.getValue().get());   // Task 34: may throw ExecutionException
        }
        return report;
    }

    // ---------- Task 31: process many expense records concurrently ----------
    // The list is fetched from the API once; each record is checked by the worker pool; AtomicInteger counts safely
    public String checkRecordsConcurrently() throws InterruptedException {
        waitForPendingSaves();
        List<Expense> expenses = api.getAllExpenses();

        AtomicInteger valid = new AtomicInteger(0);
        AtomicInteger problems = new AtomicInteger(0);

        List<Callable<Void>> jobs = new ArrayList<>();
        for (Expense e : expenses) {
            jobs.add(() -> {
                if (isRecordValid(e)) {
                    valid.incrementAndGet();
                } else {
                    problems.incrementAndGet();
                }
                return null;
            });
        }

        workerPool.invokeAll(jobs);   // waits until every record is checked

        return "Checked " + expenses.size() + " records: "
                + valid.get() + " valid, " + problems.get() + " with problems";
    }

    // Quiet check (no printing), safe to run from many threads
    private boolean isRecordValid(Expense e) {
        if (e.getExpenseId() <= 0 || e.getAmount() <= 0) {
            return false;
        }
        if (isEmpty(e.getCategory()) || isEmpty(e.getDate()) || isEmpty(e.getDescription())) {
            return false;
        }
        try {
            LocalDate.parse(e.getDate());
            return true;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    // ---------- Task 30: automatic backups ----------
    // Every 2 minutes: get the expenses from the API and save a copy in Data/auto_backup.txt
    private void startAutoBackup(int minutes) {
        backupScheduler.scheduleAtFixedRate(() -> {
            // Task 34: catch errors here. If a scheduled task throws,
            // Java silently STOPS all future runs of it.
            try {
                if (fileHandler.autoBackupExpenses(api.getAllExpenses())) {
                    System.out.println("\n[Auto-backup saved at " + LocalTime.now().withNano(0) + "]");
                }
            } catch (RuntimeException e) {
                System.out.println("\n[Auto-backup failed: " + e.getMessage() + "]");
            }
        }, minutes, minutes, TimeUnit.MINUTES);
    }

    // ---------- Task 26: serialization features ----------

    // Task 22: get all expenses from the API and save them as one .ser file
    public boolean backupSerialized() {
        waitForPendingSaves();
        return fileHandler.serializeBackup(api.getAllExpenses());
    }

    // Task 23: read the .ser file, then send the list to the API to replace everything (ADMIN only).
    // Nothing changes if the backup is missing/corrupted, or if the API rejects it.
    public boolean restoreSerialized() {
        waitForPendingSaves();
        List<Expense> backup = fileHandler.readSerializedBackup();
        if (backup == null) {
            return false;   // missing or corrupted backup -> current data is left untouched
        }
        try {
            System.out.println(api.importAll(backup));
            return true;
        } catch (ApiException e) {
            System.out.println("Error: " + (e.getStatus() == 403
                    ? "only an ADMIN can restore a backup" : e.getMessage()));
            return false;
        }
    }

    // Task 19: export one expense to Data/expense_<id>.ser, then read it back to verify
    public Expense exportExpense(int expenseId) throws ExpenseNotFoundException {
        Expense expense = searchExpense(expenseId);
        File target = new File("Data", "expense_" + expenseId + ".ser");
        if (!fileHandler.serializeExpense(expense, target)) {
            return null;
        }
        return fileHandler.deserializeExpense(target);
    }

    // ---------- Safe shutdown (call when the program exits) ----------
    public void shutdown() {
        backupScheduler.shutdownNow();   // no more auto backups
        saveExecutor.shutdown();         // finish saves already in the queue
        workerPool.shutdown();
        try {
            if (!saveExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                System.out.println("Warning: some saves did not finish in time");
                saveExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            saveExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public Map<String, Double> calculateCategoryTotals() {
        waitForPendingSaves();
        return api.getCategoryTotals();
    }

    public String findHighestCategory() {
        Map<String, Double> totals = calculateCategoryTotals();
        String highest = null;
        double max = 0;

        for (Map.Entry<String, Double> entry : totals.entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                highest = entry.getKey();
            }
        }
        return highest;   // null if there are no expenses
    }

    // Common checks used by both add and update (the API checks again, this just gives quick feedback)
    private boolean isValidDetails(Expense expense) {
        if (expense.getAmount() <= 0) {
            System.out.println("Error: Amount must be greater than 0");
            return false;
        }

        if (isEmpty(expense.getCategory())) {
            System.out.println("Error: Category cannot be empty");
            return false;
        }

        if (isEmpty(expense.getDate())) {
            System.out.println("Error: Date cannot be empty");
            return false;
        }

        if (isEmpty(expense.getDescription())) {
            System.out.println("Error: Description cannot be empty");
            return false;
        }

        if (expense.getCategory().contains(",")
                || expense.getDate().contains(",")
                || expense.getDescription().contains(",")) {
            System.out.println("Error: Commas are not allowed");
            return false;
        }

        try {
            LocalDate.parse(expense.getDate());   // expects yyyy-mm-dd
        } catch (DateTimeParseException e) {
            System.out.println("Error: Date must be in yyyy-mm-dd format");
            return false;
        }

        return true;
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    // Text backup: the API copies expenses.txt to backup.txt
    public boolean backupExpenses() {
        waitForPendingSaves();
        try {
            System.out.println(api.backup());
            return true;
        } catch (ApiException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    // Text restore: the API copies backup.txt back (ADMIN only)
    public boolean restoreExpenses() {
        waitForPendingSaves();
        try {
            System.out.println(api.restore());
            return true;
        } catch (ApiException e) {
            System.out.println("Error: " + (e.getStatus() == 403
                    ? "only an ADMIN can restore a backup" : e.getMessage()));
            return false;
        }
    }
}
