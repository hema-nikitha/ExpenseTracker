package serialization;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

// Task 17: Compare CSV text storage with binary serialization

public class Task17CsvVsBinary {

    public static void main(String[] args) throws Exception {
        List<String[]> rows = new ArrayList<>();
        List<Student> students = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) {
            students.add(new Student(i, "Student" + i, 50 + (i % 50)));
            rows.add(new String[]{String.valueOf(i), "Student" + i, String.valueOf(50 + (i % 50))});
        }

        // CSV (text)
        long start = System.nanoTime();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("students.csv"))) {
            for (String[] r : rows) {
                bw.write(String.join(",", r));
                bw.newLine();
            }
        }
        long csvTime = (System.nanoTime() - start) / 1_000_000;

        // Binary (serialization)
        start = System.nanoTime();
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("students_1000.ser"))) {
            out.writeObject(students);
        }
        long serTime = (System.nanoTime() - start) / 1_000_000;

        System.out.println("1000 students saved two ways:");
        System.out.printf("%-14s %-10s %-10s%n", "Format", "Size", "Time");
        System.out.printf("%-14s %-10s %-10s%n", "CSV (text)", new File("students.csv").length() + " B", csvTime + " ms");
        System.out.printf("%-14s %-10s %-10s%n", "Serialized", new File("students_1000.ser").length() + " B", serTime + " ms");

        System.out.println("\nFirst line of CSV: " + firstLine("students.csv"));
        System.out.println("Open the .ser file and you'll see unreadable symbols (binary).");
    }

    static String firstLine(String file) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            return br.readLine();
        }
    }
}
