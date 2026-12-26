package serialization;

import java.io.*;

// Task 22: Serialization security - only load classes you TRUST
// Danger: readObject() can create ANY class found in the file.
// A hacker can send a crafted .ser file to run harmful code. So never deserialize untrusted data blindly.

public class Task22SerializationSecurity {

    public static void main(String[] args) throws Exception {
        // An "unexpected" object arrives in a file that should only contain Students
        byte[] data = toBytes(new UserAccount("hacker", "x", 0));

        // 1. Without a filter: Java happily creates the object
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(data))) {
            System.out.println("No filter   -> loaded: " + in.readObject().getClass().getSimpleName());
        }

        // 2. With a filter: allow ONLY Student (and basic Java classes). Reject everything else.
        ObjectInputFilter onlyStudents = ObjectInputFilter.Config.createFilter(
                "serialization.Student;java.base/*;!*");

        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(data))) {
            in.setObjectInputFilter(onlyStudents);
            in.readObject();
        } catch (InvalidClassException e) {
            System.out.println("With filter -> REJECTED: " + e.getMessage());
        }

        // 3. A real Student still loads fine with the same filter
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(toBytes(new Student(1, "Hema", 92.5))))) {
            in.setObjectInputFilter(onlyStudents);
            System.out.println("With filter -> allowed: " + in.readObject());
        }

        System.out.println("\nSecurity tips:");
        System.out.println("1. Never deserialize data from unknown sources.");
        System.out.println("2. Use ObjectInputFilter to allow only expected classes.");
        System.out.println("3. Mark secrets transient, or encrypt them (Task 21).");
        System.out.println("4. For data from outside (APIs), prefer JSON over Java serialization.");
    }

    static byte[] toBytes(Object obj) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(obj);
        }
        return bytes.toByteArray();
    }
}
