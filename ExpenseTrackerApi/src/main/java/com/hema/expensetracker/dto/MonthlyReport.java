package com.hema.expensetracker.dto;

import java.util.Map;

// Response for GET /api/expenses/reports/monthly
public record MonthlyReport(String month, int count, double total, Map<String, Double> byCategory) {
}
