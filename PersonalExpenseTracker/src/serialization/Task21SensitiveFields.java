package serialization;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.charset.StandardCharsets;

// Task 21: Save a sensitive field ENCRYPTED using custom serialization
// transient = skip the field completely. Encryption = save it, but unreadable.

class BankCustomer implements Serializable {
    private static final long serialVersionUID = 1L;

    // DEMO ONLY: a real app must NOT keep the key in code (use env variables or a key vault)
    private static final byte[] KEY = "MyDemoKey1234567".getBytes(StandardCharsets.UTF_8);   // 16 bytes = AES-128

    String name;
    transient String pin;   // never saved as plain text

    BankCustomer(String name, String pin) {
        this.name = name;
        this.pin = pin;
    }

    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();               // saves name
        out.writeObject(encrypt(pin));          // saves pin ENCRYPTED
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        pin = decrypt((byte[]) in.readObject());
    }

    private static byte[] encrypt(String text) throws IOException {
        try {
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(KEY, "AES"));
            return cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IOException("Encryption failed", e);
        }
    }

    private static String decrypt(byte[] data) throws IOException {
        try {
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(KEY, "AES"));
            return new String(cipher.doFinal(data), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IOException("Decryption failed", e);
        }
    }
}

class PlainCustomer implements Serializable {   // no protection, for comparison
    String name;
    String pin;

    PlainCustomer(String name, String pin) {
        this.name = name;
        this.pin = pin;
    }
}

public class Task21SensitiveFields {

    public static void main(String[] args) throws Exception {
        save("plain_customer.ser", new PlainCustomer("Hema", "4821"));
        save("secure_customer.ser", new BankCustomer("Hema", "4821"));

        System.out.println("Is PIN '4821' readable inside plain_customer.ser?  " + fileContains("plain_customer.ser", "4821"));
        System.out.println("Is PIN '4821' readable inside secure_customer.ser? " + fileContains("secure_customer.ser", "4821"));

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("secure_customer.ser"))) {
            BankCustomer c = (BankCustomer) in.readObject();
            System.out.println("\nLoaded back -> name: " + c.name + ", pin: " + c.pin + "  (decrypted correctly)");
        }
    }

    static void save(String file, Object obj) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(obj);
        }
    }

    static boolean fileContains(String file, String text) throws IOException {
        byte[] data;
        try (FileInputStream fis = new FileInputStream(file)) {
            data = fis.readAllBytes();
        }
        return new String(data, StandardCharsets.ISO_8859_1).contains(text);
    }
}
