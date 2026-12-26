package serialization;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Task 16: Handle a corrupted (damaged) .ser file without crashing

public class Task16CorruptedFile {

    public static void main(String[] args) throws Exception {
        List<Student> students = new ArrayList<>();
        students.add(new Student(1, "Hema", 92.5));
        students.add(new Student(2, "Ravi", 85.0));

        // Make a good file
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(students);
        }
        byte[] good = bytes.toByteArray();
        writeFile("good.ser", good);

        // Damage 1: file cut in half (like a crash during saving)
        writeFile("cut.ser", Arrays.copyOf(good, good.length / 2));

        // Damage 2: first bytes overwritten with junk
        byte[] junk = good.clone();
        junk[0] = 0;
        junk[1] = 0;
        writeFile("junk.ser", junk);

        System.out.println("good.ser -> " + safeLoad("good.ser"));
        System.out.println("cut.ser  -> " + safeLoad("cut.ser"));
        System.out.println("junk.ser -> " + safeLoad("junk.ser"));
        System.out.println("none.ser -> " + safeLoad("none.ser"));
    }

    // Never crashes: returns an empty list if the file is missing or damaged
    @SuppressWarnings("unchecked")
    static List<Student> safeLoad(String fileName) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fileName))) {
            return (List<Student>) in.readObject();
        } catch (FileNotFoundException e) {
            System.out.print("[missing file] ");
        } catch (EOFException e) {
            System.out.print("[file ends too early: cut or incomplete] ");
        } catch (StreamCorruptedException e) {
            System.out.print("[not a valid serialized file] ");
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.out.print("[cannot read: " + e.getClass().getSimpleName() + "] ");
        }
        return new ArrayList<>();
    }

    static void writeFile(String name, byte[] data) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(name)) {
            fos.write(data);
        }
    }
}
