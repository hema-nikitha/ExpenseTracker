package com.hema.expensetracker;

import com.hema.expensetracker.exception.BackupNotFoundException;
import com.hema.expensetracker.exception.DuplicateExpenseException;
import com.hema.expensetracker.exception.ExpenseNotFoundException;
import com.hema.expensetracker.model.Expense;
import com.hema.expensetracker.repository.FileHandler;
import com.hema.expensetracker.service.ExpenseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Task 135: service-layer tests (plain JUnit, no Spring needed)
class ExpenseServiceTest {

    @TempDir
    Path tempDir;

    private ExpenseService service;

    @BeforeEach
    void setUp() {
        service = new ExpenseService(new FileHandler(tempDir.toString()));
    }

    @Test
    void addThenFind() {
        service.addExpense(new Expense(1, 100.0, "Food", "2026-12-01", "Lunch"));
        assertThat(service.getExpense(1).getCategory()).isEqualTo("Food");
    }

    @Test
    void duplicateIdIsRejected() {
        service.addExpense(new Expense(1, 100.0, "Food", "2026-12-01", "Lunch"));
        assertThatThrownBy(() -> service.addExpense(new Expense(1, 50.0, "Food", "2026-12-02", "Tea")))
                .isInstanceOf(DuplicateExpenseException.class);
    }

    @Test
    void missingExpenseThrows() {
        assertThatThrownBy(() -> service.getExpense(99)).isInstanceOf(ExpenseNotFoundException.class);
        assertThatThrownBy(() -> service.deleteExpense(99)).isInstanceOf(ExpenseNotFoundException.class);
    }

    @Test
    void restoreWithoutBackupThrows() {
        assertThatThrownBy(() -> service.restore()).isInstanceOf(BackupNotFoundException.class);
    }

    @Test
    void totalIsCorrect() {
        service.addExpense(new Expense(1, 100.0, "Food", "2026-12-01", "A"));
        service.addExpense(new Expense(2, 250.5, "Travel", "2026-12-02", "B"));
        assertThat(service.calculateTotal().total()).isEqualTo(350.5);
        assertThat(service.calculateTotal().count()).isEqualTo(2);
    }
}
