package com.hema.expensetracker.repository;

import com.hema.expensetracker.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

// Stores users in users.txt (same data folder as expenses.txt). File-based, like the rest of the app.
@Repository
public class UserFileHandler {

    private final File file;

    public UserFileHandler(@Value("${expense.data-dir:data}") String dataDir) {
        File dir = new File(dataDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        this.file = new File(dir, "users.txt");
        try {
            file.createNewFile();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create users file", e);
        }
    }

    public synchronized List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    users.add(new User(parts[0], parts[1], parts[2]));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read users file: " + e.getMessage(), e);
        }
        return users;
    }

    public synchronized User findByUsername(String username) {
        for (User u : getAllUsers()) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    public synchronized void addUser(User user) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            bw.write(user.getUsername() + "," + user.getPasswordHash() + "," + user.getRole());
            bw.newLine();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save user: " + e.getMessage(), e);
        }
    }

    // Rewrites the whole file (used by tests to start empty)
    public synchronized void saveAll(List<User> users) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (User u : users) {
                bw.write(u.getUsername() + "," + u.getPasswordHash() + "," + u.getRole());
                bw.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save users: " + e.getMessage(), e);
        }
    }
}
