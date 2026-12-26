package com.hema.expensetracker.exception;

// 404 Not Found (restore asked, but no backup exists yet)
public class BackupNotFoundException extends RuntimeException {
    public BackupNotFoundException() {
        super("No backup found. Please create a backup first.");
    }
}
