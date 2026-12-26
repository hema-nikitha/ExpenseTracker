package serialization;

import java.io.*;

// Task 8: serialVersionUID = the "version number" of a class

class Product implements Serializable {
    private static final long serialVersionUID = 1L;   // fixed version, set by you

    String name;
    double price;

    Product(String name, double price) {
        this.name = name;
        this.price = price;
    }
}

public class Task08SerialVersionUID {

    public static void main(String[] args) throws Exception {
        // 1. See the version numbers
        long productUID = ObjectStreamClass.lookup(Product.class).getSerialVersionUID();
        long studentUID = ObjectStreamClass.lookup(Student.class).getSerialVersionUID();
        System.out.println("Product UID (set by us):       " + productUID);
        System.out.println("Student UID (made by Java):    " + studentUID);
        System.out.println("-> Student has no serialVersionUID, so Java calculates one from the class.");
        System.out.println("   If you add or change a field in Student, this number CHANGES.\n");

        // 2. Simulate a version mismatch: save, then change the UID inside the saved bytes
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(new Product("Pen", 10.0));
        }
        byte[] data = bytes.toByteArray();

        byte[] className = Product.class.getName().getBytes("UTF-8");
        int pos = indexOf(data, className) + className.length;   // the UID comes right after the class name
        data[pos + 7] = (byte) (data[pos + 7] + 1);               // pretend the file was saved by an OLD version

        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(data))) {
            in.readObject();
        } catch (InvalidClassException e) {
            System.out.println("InvalidClassException: " + e.getMessage());
            System.out.println("-> The file's version does not match the class version, so Java refuses to load it.");
        }
    }

    static int indexOf(byte[] data, byte[] target) {
        for (int i = 0; i <= data.length - target.length; i++) {
            boolean match = true;
            for (int j = 0; j < target.length; j++) {
                if (data[i + j] != target[j]) {
                    match = false;
                    break;
                }
            }
            if (match) {
                return i;
            }
        }
        return -1;
    }
}
