package serialization;

import java.io.*;

// Task 12: Write many objects one by one into the SAME stream

public class Task12WriteMany {

    public static void main(String[] args) throws Exception {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("many.ser"))) {
            out.writeObject(new Student(1, "Hema", 92.5));
            out.writeObject(new Student(2, "Ravi", 85.0));
            out.writeObject(new Student(3, "Sita", 78.5));
            System.out.println("Wrote 3 students, one after another");
        }

        // Read them back in the SAME order they were written
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("many.ser"))) {
            for (int i = 1; i <= 3; i++) {
                System.out.println("Read " + i + ": " + in.readObject());
            }
        }
        // Problem: we had to KNOW there were 3. Task 14 fixes this (read until EOF).
    }
}
