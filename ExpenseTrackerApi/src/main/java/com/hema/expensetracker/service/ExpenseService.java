package com.hema.expensetracker.service;

import com.hema.expensetracker.dto.CategoryReport;
import com.hema.expensetracker.dto.MonthlyReport;
import com.hema.expensetracker.dto.TotalResponse;
import com.hema.expensetracker.exception.BackupNotFoundException;
import com.hema.expensetracker.exception.DuplicateExpenseException;
import com.hema.expensetracker.exception.ExpenseNotFoundException;
import com.hema.expensetracker.exception.InvalidExpenseException;
import com.hema.expensetracker.model.Expense;
import com.hema.expensetracker.repository.FileHandler;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.TreeMap;

// Task 119: business rules live here (not in the controller, not in the file layer)
@Service
public class ExpenseService {

    private final FileHandler fileHandler;

    // Constructor injection: Spring passes in the FileHandler object automatically
    public ExpenseService(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
    }

    public synchronized Expense addExpense(Expense expense) {
        checkRealDate(expense.getDate());
        if (findById(expense.getExpenseId()) != null) {
            throw new DuplicateExpenseException(expense.getExpenseId());
        }
        fileHandler.addExpense(expense);
        return expense;
    }

    public List<Expense> getAllExpenses() {
        return fileHandler.getAllExpenses();
    }

    public Expense getExpense(int expenseId) {
        Expense expense = findById(expenseId);
        if (expense == null) {
            throw new ExpenseNotFoundException(expenseId);
        }
        return expense;
    }

    public synchronized Expense updateExpense(int expenseId, Expense updated) {
        checkRealDate(updated.getDate());
        updated.setExpenseId(expenseId);   // the ID always comes from the URL

        List<Expense> expenses = fileHandler.getAllExpenses();
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getExpenseId() == expenseId) {
                expenses.set(i, updated);
                fileHandler.saveAll(expenses);
                return updated;
            }
        }
        throw new ExpenseNotFoundException(expenseId);
    }

    public synchronized void deleteExpense(int expenseId) {
        List<Expense> expenses = fileHandler.getAllExpenses();
        boolean removed = expenses.removeIf(e -> e.getExpenseId() == expenseId);
        if (!removed) {
            throw new ExpenseNotFoundException(expenseId);
        }
        fileHandler.saveAll(expenses);
    }

    public TotalResponse calculateTotal() {
        List<Expense> expenses = fileHandler.getAllExpenses();
        double total = 0;
        for (Expense e : expenses) {
            total += e.getAmount();
        }
        return new TotalResponse(expenses.size(), total);
    }

    public MonthlyReport monthlyReport(int year, int month) {
        YearMonth selected = YearMonth.of(year, month);   // throws DateTimeException if month is 13 etc.
        double total = 0;
        int count = 0;
        Map<String, Double> byCategory = new TreeMap<>();

        for (Expense e : fileHandler.getAllExpenses()) {
            try {
                if (YearMonth.from(LocalDate.parse(e.getDate())).equals(selected)) {
                    total += e.getAmount();
                    count++;
                    byCategory.put(e.getCategory(), byCategory.getOrDefault(e.getCategory(), 0.0) + e.getAmount());
                }
            } catch (DateTimeParseException ex) {
                // skip records with a bad date
            }
        }
        return new MonthlyReport(selected.toString(), count, total, byCategory);
    }

    public CategoryReport categoryReport() {
        Map<String, Double> totals = new TreeMap<>();
        double overall = 0;
        for (Expense e : fileHandler.getAllExpenses()) {
            totals.put(e.getCategory(), totals.getOrDefault(e.getCategory(), 0.0) + e.getAmount());
            overall += e.getAmount();
        }

        String highest = null;
        double max = 0;
        for (Map.Entry<String, Double> entry : totals.entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                highest = entry.getKey();
            }
        }
        return new CategoryReport(totals, overall, highest);
    }

    public synchronized void backup() {
        fileHandler.backup();
    }

    public synchronized void restore() {
        if (!fileHandler.backupExists()) {
            throw new BackupNotFoundException();
        }
        fileHandler.restore();
    }

    // Replace ALL expenses with the given list (used by the console app's .ser restore).
    // Every record is checked first; if one is wrong, nothing is changed.
    public synchronized int importAll(List<Expense> expenses) {
        Set<Integer> ids = new HashSet<>();
        for (Expense e : expenses) {
            String where = "Expense " + e.getExpenseId() + ": ";
            if (e.getExpenseId() <= 0) {
                throw new InvalidExpenseException(where + "ID must be greater than 0");
            }
            if (e.getAmount() <= 0) {
                throw new InvalidExpenseException(where + "amount must be greater than 0");
            }
            if (isBlankOrHasComma(e.getCategory()) || isBlankOrHasComma(e.getDescription())) {
                throw new InvalidExpenseException(where + "category and description must not be empty or contain commas");
            }
            checkRealDate(e.getDate());
            if (!ids.add(e.getExpenseId())) {
                throw new InvalidExpenseException(where + "ID appears more than once");
            }
        }
        fileHandler.saveAll(expenses);
        return expenses.size();
    }

    private static boolean isBlankOrHasComma(String value) {
        return value == null || value.isBlank() || value.contains(",");
    }

    private Expense findById(int expenseId) {
        for (Expense e : fileHandler.getAllExpenses()) {
            if (e.getExpenseId() == expenseId) {
                return e;
            }
        }
        return null;
    }

    // The annotation only checks the SHAPE (yyyy-MM-dd). This checks it is a REAL date (no 2026-02-30).
    private void checkRealDate(String date) {
        try {
            LocalDate.parse(date);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new InvalidExpenseException("Date is not a real date: " + date);
        }
    }
}
