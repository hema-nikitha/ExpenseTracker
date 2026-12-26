package com.hema.expensetracker.dto;

import java.util.Map;

// Response for GET /api/expenses/reports/category
public record CategoryReport(Map<String, Double> totals, double overall, String highestCategory) {
}
