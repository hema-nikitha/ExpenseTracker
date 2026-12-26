package com.hema.expensetracker.exception;

// 404 Not Found
public class ExpenseNotFoundException extends RuntimeException {
    public ExpenseNotFoundException(int expenseId) {
        super("Expense not found with ID: " + expenseId);
    }
}
