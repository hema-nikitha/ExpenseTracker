package com.hema.expensetracker.controller;

import com.hema.expensetracker.dto.CategoryReport;
import com.hema.expensetracker.dto.ExpenseRequest;
import com.hema.expensetracker.dto.ExpenseResponse;
import com.hema.expensetracker.dto.MessageResponse;
import com.hema.expensetracker.dto.MonthlyReport;
import com.hema.expensetracker.dto.TotalResponse;
import com.hema.expensetracker.exception.InvalidExpenseException;
import com.hema.expensetracker.mapper.ExpenseMapper;
import com.hema.expensetracker.model.Expense;
import com.hema.expensetracker.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

// The controller only handles HTTP (URLs, JSON, status codes) and DTO <-> Entity conversion.
// All rules are in ExpenseService. Every URL here needs a valid JWT token.
@RestController
@RequestMapping("/api/expenses")
@Tag(name = "Expenses", description = "Personal Expense Tracker APIs")
public class ExpenseController {

    private final ExpenseService service;

    public ExpenseController(ExpenseService service) {
        this.service = service;
    }

    // Task 121
    @PostMapping
    @Operation(summary = "Add a new expense")
    public ResponseEntity<ExpenseResponse> addExpense(@Valid @RequestBody ExpenseRequest request) {
        var saved = service.addExpense(ExpenseMapper.toEntity(request));   // DTO -> Entity
        return ResponseEntity.status(HttpStatus.CREATED).body(ExpenseMapper.toResponse(saved));   // Entity -> DTO
    }

    // Task 122
    @GetMapping
    @Operation(summary = "Get all expenses")
    public List<ExpenseResponse> getAllExpenses() {
        return ExpenseMapper.toResponseList(service.getAllExpenses());
    }

    // Task 123
    @GetMapping("/{id}")
    @Operation(summary = "Get one expense by ID")
    public ExpenseResponse getExpense(@PathVariable("id") int id) {
        return ExpenseMapper.toResponse(service.getExpense(id));
    }

    // Task 124
    @PutMapping("/{id}")
    @Operation(summary = "Update an expense")
    public ExpenseResponse updateExpense(@PathVariable("id") int id, @Valid @RequestBody ExpenseRequest request) {
        return ExpenseMapper.toResponse(service.updateExpense(id, ExpenseMapper.toEntity(request)));
    }

    // Task 125
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an expense")
    public ResponseEntity<Void> deleteExpense(@PathVariable("id") int id) {
        service.deleteExpense(id);
        return ResponseEntity.noContent().build();   // 204 No Content
    }

    // Task 126
    @GetMapping("/total")
    @Operation(summary = "Total of all expenses")
    public TotalResponse getTotal() {
        return service.calculateTotal();
    }

    // Task 127
    @GetMapping("/reports/monthly")
    @Operation(summary = "Monthly report, e.g. ?year=2026&month=12")
    public MonthlyReport monthlyReport(@RequestParam("year") int year, @RequestParam("month") int month) {
        return service.monthlyReport(year, month);
    }

    // Task 128
    @GetMapping("/reports/category")
    @Operation(summary = "Category-wise totals and highest spending category")
    public CategoryReport categoryReport() {
        return service.categoryReport();
    }

    // Task 129
    @PostMapping("/backup")
    @Operation(summary = "Back up all expenses to backup.txt")
    public MessageResponse backup() {
        service.backup();
        return new MessageResponse("Backup completed successfully");
    }

    // Task 130
    @PostMapping("/restore")
    @Operation(summary = "Restore expenses from backup.txt (ADMIN only)")
    public MessageResponse restore() {
        service.restore();
        return new MessageResponse("Restore completed successfully");
    }

    // Used by the console app to restore its .ser backup through the API
    @PostMapping("/import")
    @Operation(summary = "Replace ALL expenses with the given list (ADMIN only)")
    public MessageResponse importExpenses(@RequestBody List<ExpenseRequest> requests) {
        List<Expense> expenses = new ArrayList<>();
        for (ExpenseRequest r : requests) {
            if (r == null || r.expenseId() == null || r.amount() == null || r.category() == null
                    || r.date() == null || r.description() == null) {
                throw new InvalidExpenseException("Every expense needs expenseId, amount, category, date and description");
            }
            expenses.add(ExpenseMapper.toEntity(r));
        }
        int count = service.importAll(expenses);
        return new MessageResponse("Imported " + count + " expenses");
    }
}
