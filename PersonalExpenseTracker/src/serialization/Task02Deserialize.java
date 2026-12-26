package serialization;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;

// Task 2: Deserialize the Student object (file -> bytes -> object)
// Run Task01Serialize first, so student.ser exists.

public class Task02Deserialize {

    public static void main(String[] args) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("student.ser"))) {
            Student s = (Student) in.readObject();   // readObject() returns Object, so we cast
            System.out.println("Loaded: " + s);
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
