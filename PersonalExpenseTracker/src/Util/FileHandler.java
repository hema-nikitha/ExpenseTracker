package Util;

import Model.Expense;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

// The console app's OWN local files: the automatic backup and the .ser backups.
// The live data (expenses.txt) is no longer touched here: it is read and written
// only by the Spring Boot API (see Client/ExpenseApiClient.java).
public class FileHandler {

    private static File dir = new File("Data");
    private static File autoBackupFile = new File(dir, "auto_backup.txt");
    private static File serBackupFile = new File(dir, "expenses_backup.ser");

    public FileHandler() {
        if (!dir.exists() && !dir.mkdirs()) {
            System.out.println("Error: could not create the Data folder");
        }
    }

    // Task 30: automatic backup. The list now comes from the API; we write it as text lines.
    public synchronized boolean autoBackupExpenses(List<Expense> expenses) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(autoBackupFile))) {
            for (Expense e : expenses) {
                bw.write(e.getExpenseId() + ","
                        + e.getAmount() + ","
                        + e.getCategory() + ","
                        + e.getDate() + ","
                        + e.getDescription());
                bw.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    // ===================== SERIALIZATION (Tasks 19-25) =====================

    // Task 19: save ONE Expense object into its own .ser file
    public synchronized boolean serializeExpense(Expense expense, File target) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(target))) {
            out.writeObject(expense);
            return true;
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    // Task 19: read ONE Expense object back (null if missing or damaged)
    public synchronized Expense deserializeExpense(File source) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(source))) {
            return (Expense) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.out.println("Error: could not read " + source.getName() + " (" + e.getClass().getSimpleName() + ")");
            return null;
        }
    }

    // Tasks 20 + 22: save the COMPLETE expense list (fetched from the API) as one serialized object
    public synchronized boolean serializeBackup(List<Expense> expenses) {
        File temp = new File(dir, "expenses_backup.ser.tmp");

        // Write to a temp file first. If the program crashes while writing,
        // the old good backup is still safe.
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(temp))) {
            out.writeObject(new ArrayList<>(expenses));
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
            temp.delete();
            return false;
        }

        // Only now replace the old backup with the new one
        try {
            Files.move(temp.toPath(), serBackupFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    // Tasks 21 + 25: read the list back. Returns null if missing or corrupted.
    @SuppressWarnings("unchecked")
    public synchronized List<Expense> readSerializedBackup() {
        if (!serBackupFile.exists()) {
            System.out.println("Error: No .ser backup found. Please take a serialized backup first.");
            return null;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(serBackupFile))) {
            return (List<Expense>) in.readObject();
        } catch (EOFException e) {
            System.out.println("Error: backup file is incomplete (it was cut while saving)");
        } catch (StreamCorruptedException e) {
            System.out.println("Error: backup file is corrupted (not a valid .ser file)");
        } catch (InvalidClassException e) {
            System.out.println("Error: backup was made by an incompatible version of Expense");
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.out.println("Error: cannot read backup (" + e.getClass().getSimpleName() + ")");
        }
        return null;
    }
}
