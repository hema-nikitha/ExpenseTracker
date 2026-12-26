package serialization;

import java.io.*;

// Task 19: Externalizable - YOU write and read every field yourself

class Book implements Externalizable {
    String title;
    String author;
    double price;
    String internalNote;   // we choose NOT to save this (no transient needed)

    // REQUIRED: a public no-argument constructor. Java calls it first when loading.
    public Book() {
        System.out.println("  [public Book() constructor called during loading]");
    }

    Book(String title, String author, double price, String internalNote) {
        this.title = title;
        this.author = author;
        this.price = price;
        this.internalNote = internalNote;
    }

    @Override
    public void writeExternal(ObjectOutput out) throws IOException {
        out.writeUTF(title);
        out.writeUTF(author);
        out.writeDouble(price);
        // internalNote is simply not written
    }

    @Override
    public void readExternal(ObjectInput in) throws IOException {
        title = in.readUTF();       // must read in the SAME order as written
        author = in.readUTF();
        price = in.readDouble();
    }

    @Override
    public String toString() {
        return "Book{title='" + title + "', author='" + author + "', price=" + price + ", note='" + internalNote + "'}";
    }
}

class BookSerializable implements Serializable {   // same fields, normal Serializable (for size comparison)
    String title;
    String author;
    double price;

    BookSerializable(String title, String author, double price) {
        this.title = title;
        this.author = author;
        this.price = price;
    }
}

public class Task19Externalizable {

    public static void main(String[] args) throws Exception {
        Book book = new Book("Clean Code", "Robert Martin", 550.0, "Buy 2 more copies");
        System.out.println("Saving:  " + book);

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("book.ser"))) {
            out.writeObject(book);   // Java calls writeExternal()
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("book.ser"))) {
            Book loaded = (Book) in.readObject();   // Java calls Book(), then readExternal()
            System.out.println("Loaded:  " + loaded);
        }

        // Size comparison
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("book_serializable.ser"))) {
            out.writeObject(new BookSerializable("Clean Code", "Robert Martin", 550.0));
        }
        System.out.println("\nFile size with Externalizable: " + new File("book.ser").length() + " bytes");
        System.out.println("File size with Serializable:   " + new File("book_serializable.ser").length() + " bytes");
    }
}
