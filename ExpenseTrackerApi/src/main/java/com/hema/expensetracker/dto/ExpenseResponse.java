package com.hema.expensetracker.dto;

// Response DTO: what the client RECEIVES for one expense.
public record ExpenseResponse(int expenseId, double amount, String category, String date, String description) {
}
