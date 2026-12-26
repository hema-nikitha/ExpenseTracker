package com.hema.expensetracker.exception;

// 409 Conflict
public class DuplicateExpenseException extends RuntimeException {
    public DuplicateExpenseException(int expenseId) {
        super("Expense ID already exists: " + expenseId);
    }
}
