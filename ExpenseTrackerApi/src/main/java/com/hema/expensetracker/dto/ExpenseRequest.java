package com.hema.expensetracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

// Request DTO: what the client SENDS for add and update. All checks happen here.
public record ExpenseRequest(

        @NotNull(message = "Expense ID is required")
        @Positive(message = "Expense ID must be greater than 0")
        Integer expenseId,

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be greater than 0")
        Double amount,

        @NotBlank(message = "Category cannot be empty")
        @Pattern(regexp = "[^,]*", message = "Category cannot contain commas")
        String category,

        @NotBlank(message = "Date cannot be empty")
        @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "Date must be in yyyy-MM-dd format")
        String date,

        @NotBlank(message = "Description cannot be empty")
        @Pattern(regexp = "[^,]*", message = "Description cannot contain commas")
        String description) {
}
