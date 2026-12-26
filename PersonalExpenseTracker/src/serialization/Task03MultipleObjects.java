package serialization;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

// Task 3: Serialize many objects at once by saving the whole ArrayList

public class Task03MultipleObjects {

    public static void main(String[] args) {
        List<Student> students = new ArrayList<>();
        students.add(new Student(1, "Hema", 92.5));
        students.add(new Student(2, "Ravi", 85.0));
        students.add(new Student(3, "Sita", 78.5));

        // Save: ArrayList is Serializable, and so is Student -> the whole list is saved
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("students.ser"))) {
            out.writeObject(students);
            System.out.println("Saved " + students.size() + " students");
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // Load it back
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("students.ser"))) {
            @SuppressWarnings("unchecked")
            List<Student> loaded = (List<Student>) in.readObject();
            System.out.println("Loaded " + loaded.size() + " students:");
            for (Student s : loaded) {
                System.out.println("  " + s);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
