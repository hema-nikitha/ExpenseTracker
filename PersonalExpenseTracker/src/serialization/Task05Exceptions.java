package serialization;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.StreamCorruptedException;

// Task 5: Handle serialization exceptions

public class Task05Exceptions {

    public static void main(String[] args) {

        // Case 1: file does not exist -> FileNotFoundException
        System.out.println("Case 1: reading a missing file");
        readStudent("no_such_file.ser");

        // Case 2: file exists but is not a serialized object -> StreamCorruptedException (an IOException)
        System.out.println("\nCase 2: reading a normal text file");
        try (FileOutputStream fos = new FileOutputStream("not_serialized.ser")) {
            fos.write("hello, this is plain text".getBytes());
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        readStudent("not_serialized.ser");
    }

    static void readStudent(String fileName) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fileName))) {
            Student s = (Student) in.readObject();
            System.out.println("Loaded: " + s);

        } catch (FileNotFoundException e) {           // most specific first
            System.out.println("FileNotFoundException: file is missing -> " + fileName);
        } catch (StreamCorruptedException e) {
            System.out.println("StreamCorruptedException: file is not a valid serialized object");
        } catch (IOException e) {                     // any other read/write problem
            System.out.println("IOException: " + e.getMessage());
        } catch (ClassNotFoundException e) {          // the class of the saved object is missing
            System.out.println("ClassNotFoundException: " + e.getMessage());
        }
    }
}
