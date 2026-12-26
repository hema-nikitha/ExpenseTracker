package serialization;

import java.io.*;

// Task 13: Append objects to an existing .ser file safely

public class Task13AppendSafely {

    public static void main(String[] args) throws Exception {

        // ---------- WRONG way ----------
        new File("append_wrong.ser").delete();
        appendWrong("append_wrong.ser", new Student(1, "Hema", 92.5));
        appendWrong("append_wrong.ser", new Student(2, "Ravi", 85.0));   // writes a 2nd header!
        System.out.println("WRONG way (new ObjectOutputStream each time):");
        readAll("append_wrong.ser");

        // ---------- RIGHT way ----------
        File file = new File("append_right.ser");
        file.delete();
        appendRight(file, new Student(1, "Hema", 92.5));
        appendRight(file, new Student(2, "Ravi", 85.0));
        appendRight(file, new Student(3, "Sita", 78.5));
        System.out.println("\nRIGHT way (header only once):");
        readAll("append_right.ser");
    }

    static void appendWrong(String fileName, Student s) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileName, true))) {
            out.writeObject(s);
        }
    }

    static void appendRight(File file, Student s) throws IOException {
        boolean fileHasData = file.exists() && file.length() > 0;
        FileOutputStream fos = new FileOutputStream(file, true);   // true = append
        // First write -> normal stream (writes header). Later writes -> no header.
        try (ObjectOutputStream out = fileHasData
                ? new AppendingObjectOutputStream(fos)
                : new ObjectOutputStream(fos)) {
            out.writeObject(s);
        }
    }

    static void readAll(String fileName) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fileName))) {
            while (true) {
                System.out.println("  " + in.readObject());
            }
        } catch (EOFException e) {
            System.out.println("  (end of file)");
        } catch (StreamCorruptedException e) {
            System.out.println("  StreamCorruptedException -> the extra header broke the file!");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("  Error: " + e);
        }
    }
}
