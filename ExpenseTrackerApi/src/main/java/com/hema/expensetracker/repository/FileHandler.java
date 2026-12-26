package com.hema.expensetracker.repository;

import com.hema.expensetracker.model.Expense;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

// Task 118: your FileHandler, now a Spring @Repository (the data layer).
// Spring creates ONE object of it and shares it, so methods are synchronized.
@Repository
public class FileHandler {

    private final File file;
    private final File backupFile;

    // The folder comes from application.properties (expense.data-dir)
    public FileHandler(@Value("${expense.data-dir:data}") String dataDir) {
        File dir = new File(dataDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        this.file = new File(dir, "expenses.txt");
        this.backupFile = new File(dir, "backup.txt");
        try {
            file.createNewFile();   // does nothing if it already exists
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create expenses file", e);
        }
    }

    public synchronized List<Expense> getAllExpenses() {
        List<Expense> expenses = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length != 5) {
                    continue;   // skip broken lines
                }
                try {
                    expenses.add(new Expense(
                            Integer.parseInt(parts[0]),
                            Double.parseDouble(parts[1]),
                            parts[2], parts[3], parts[4]));
                } catch (NumberFormatException e) {
                    // skip lines with bad numbers
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read expenses file: " + e.getMessage(), e);
        }
        return expenses;
    }

    public synchronized void addExpense(Expense expense) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {   // append
            bw.write(toLine(expense));
            bw.newLine();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save expense: " + e.getMessage(), e);
        }
    }

    // Rewrites the whole file (used by update and delete)
    public synchronized void saveAll(List<Expense> expenses) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {   // overwrite
            for (Expense e : expenses) {
                bw.write(toLine(e));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save expenses: " + e.getMessage(), e);
        }
    }

    public synchronized void backup() {
        copy(file, backupFile);
    }

    public synchronized boolean backupExists() {
        return backupFile.exists();
    }

    public synchronized void restore() {
        copy(backupFile, file);
    }

    // Byte-by-byte copy, the same way as in your Core Java project
    private void copy(File from, File to) {
        try (FileInputStream fis = new FileInputStream(from);
             FileOutputStream fos = new FileOutputStream(to)) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not copy " + from.getName() + ": " + e.getMessage(), e);
        }
    }

    private String toLine(Expense e) {
        return e.getExpenseId() + "," + e.getAmount() + "," + e.getCategory() + ","
                + e.getDate() + "," + e.getDescription();
    }
}
