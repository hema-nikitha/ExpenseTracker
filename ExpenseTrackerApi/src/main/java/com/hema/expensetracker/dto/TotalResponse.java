package com.hema.expensetracker.dto;

// Response for GET /api/expenses/total
public record TotalResponse(int count, double total) {
}
