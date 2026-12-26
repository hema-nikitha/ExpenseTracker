package serialization;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

// Task 11: Serialization makes a DEEP copy, and keeps shared references

public class Task11ShallowVsDeep {

    public static void main(String[] args) throws Exception {
        Address home = new Address("Guntur", "Andhra Pradesh");
        Person sister = new Person("Hema", home);
        Person brother = new Person("Ravi", home);   // SAME Address object shared

        List<Person> family = new ArrayList<>();
        family.add(sister);
        family.add(brother);

        // Shallow copy: a new list, but the SAME Person/Address objects inside
        List<Person> shallow = new ArrayList<>(family);
        System.out.println("Shallow copy shares objects with original? " + (shallow.get(0) == family.get(0)));

        // Deep copy using serialization
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(family);
        }
        List<Person> deep;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            @SuppressWarnings("unchecked")
            List<Person> loaded = (List<Person>) in.readObject();
            deep = loaded;
        }

        System.out.println("Deep copy shares objects with original?    " + (deep.get(0) == family.get(0)));

        // Change the original address
        home.city = "Hyderabad";
        System.out.println("\nAfter changing original city to Hyderabad:");
        System.out.println("Shallow copy sees: " + shallow.get(0).address);   // changed
        System.out.println("Deep copy sees:    " + deep.get(0).address);      // NOT changed

        // Shared reference is kept inside the deep copy
        System.out.println("\nIn the deep copy, do Hema and Ravi still share ONE address object? "
                + (deep.get(0).address == deep.get(1).address));
    }
}
