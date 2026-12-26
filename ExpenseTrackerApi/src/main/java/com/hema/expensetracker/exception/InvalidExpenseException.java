package com.hema.expensetracker.exception;

// 400 Bad Request (business rules that annotations can't check)
public class InvalidExpenseException extends RuntimeException {
    public InvalidExpenseException(String message) {
        super(message);
    }
}
