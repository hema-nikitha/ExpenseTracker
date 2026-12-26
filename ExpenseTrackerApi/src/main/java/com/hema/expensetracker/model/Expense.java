package com.hema.expensetracker.model;

// The ENTITY: what we store in expenses.txt.
// No validation here any more: incoming data is checked in ExpenseRequest (the DTO).
public class Expense {

    private int expenseId;
    private double amount;
    private String category;
    private String date;
    private String description;

    public Expense() {
    }

    public Expense(int expenseId, double amount, String category, String date, String description) {
        this.expenseId = expenseId;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.description = description;
    }

    public int getExpenseId() {
        return expenseId;
    }

    public void setExpenseId(int expenseId) {
        this.expenseId = expenseId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Expense{expenseId=" + expenseId + ", amount=" + amount + ", category='" + category
                + "', date='" + date + "', description='" + description + "'}";
    }
}
