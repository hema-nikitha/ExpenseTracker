package serialization;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

// Task 4: Serialize into a custom file inside a folder

public class Task04CustomFile {

    public static void main(String[] args) {
        File folder = new File("SerializedData");
        if (!folder.exists()) {
            folder.mkdir();
        }
        File file = new File(folder, "topper_2026.ser");

        Student topper = new Student(7, "Anjali", 98.0);

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(topper);
            System.out.println("Saved to: " + file.getPath() + " (" + file.length() + " bytes)");
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            System.out.println("Loaded: " + in.readObject());
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
