package com.hema.expensetracker.exception;

// 401 Unauthorized
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Wrong username or password");
    }
}
