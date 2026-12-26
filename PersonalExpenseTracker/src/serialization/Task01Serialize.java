package serialization;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

// Task 1: Serialize a Student object (object -> bytes -> file)

public class Task01Serialize {

    public static void main(String[] args) {
        Student s = new Student(1, "Hema", 92.5);

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("student.ser"))) {
            out.writeObject(s);   // the whole object is saved in one line
            System.out.println("Saved: " + s);
            System.out.println("File: student.ser (in your project folder)");
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
