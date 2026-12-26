package com.hema.expensetracker.mapper;

import com.hema.expensetracker.dto.ExpenseRequest;
import com.hema.expensetracker.dto.ExpenseResponse;
import com.hema.expensetracker.model.Expense;

import java.util.List;

// Converts between DTOs (what the client sees) and the Entity (what we store)
public final class ExpenseMapper {

    private ExpenseMapper() {
    }

    // DTO -> Entity
    public static Expense toEntity(ExpenseRequest request) {
        return new Expense(
                request.expenseId(),
                request.amount(),
                request.category().trim(),
                request.date().trim(),
                request.description().trim());
    }

    // Entity -> DTO
    public static ExpenseResponse toResponse(Expense expense) {
        return new ExpenseResponse(
                expense.getExpenseId(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getDate(),
                expense.getDescription());
    }

    public static List<ExpenseResponse> toResponseList(List<Expense> expenses) {
        return expenses.stream().map(ExpenseMapper::toResponse).toList();
    }
}
