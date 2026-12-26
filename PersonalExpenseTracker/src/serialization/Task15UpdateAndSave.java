package serialization;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

// Task 15: Load objects, change one, and save again (overwrite the file)

public class Task15UpdateAndSave {

    static final String FILE = "students_update.ser";

    public static void main(String[] args) throws Exception {
        List<Student> students = new ArrayList<>();
        students.add(new Student(1, "Hema", 92.5));
        students.add(new Student(2, "Ravi", 85.0));
        save(students);
        System.out.println("Saved: " + load());

        // Load -> change -> save again
        List<Student> loaded = load();
        loaded.set(1, new Student(2, "Ravi", 95.0));   // Ravi's marks updated
        save(loaded);                                   // overwrite (no append)

        System.out.println("After update: " + load());
    }

    static void save(List<Student> list) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE))) {   // overwrite mode
            out.writeObject(list);
        }
    }

    @SuppressWarnings("unchecked")
    static List<Student> load() throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE))) {
            return (List<Student>) in.readObject();
        }
    }
}
