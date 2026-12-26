package com.hema.expensetracker.exception;

// 409 Conflict
public class DuplicateUserException extends RuntimeException {
    public DuplicateUserException(String username) {
        super("Username already taken: " + username);
    }
}
