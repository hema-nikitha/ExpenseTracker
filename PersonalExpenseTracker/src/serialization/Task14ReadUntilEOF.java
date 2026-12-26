package serialization;

import java.io.*;

// Task 14: Read objects until the end of the file (we don't know how many there are)

public class Task14ReadUntilEOF {

    public static void main(String[] args) throws Exception {
        // Write a random number of students
        int count = 2 + (int) (Math.random() * 4);   // 2 to 5
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("unknown_count.ser"))) {
            for (int i = 1; i <= count; i++) {
                out.writeObject(new Student(i, "Student" + i, 60 + i * 5));
            }
        }

        // Read without knowing the count
        int read = 0;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("unknown_count.ser"))) {
            while (true) {
                Student s = (Student) in.readObject();
                System.out.println("Read: " + s);
                read++;
            }
        } catch (EOFException e) {
            // Not an error here: it simply means "no more objects"
            System.out.println("Reached end of file. Total objects read: " + read);
        }
    }
}
