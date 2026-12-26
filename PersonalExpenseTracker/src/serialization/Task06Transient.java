package serialization;

import java.io.*;

// Task 6: Exclude a field from serialization using transient

class UserAccount implements Serializable {
    String username;
    transient String password;   // transient = NOT saved
    transient int loginCount;    // transient numbers come back as 0

    UserAccount(String username, String password, int loginCount) {
        this.username = username;
        this.password = password;
        this.loginCount = loginCount;
    }

    @Override
    public String toString() {
        return "UserAccount{username='" + username + "', password='" + password + "', loginCount=" + loginCount + "}";
    }
}

public class Task06Transient {

    public static void main(String[] args) throws Exception {
        UserAccount user = new UserAccount("hema", "secret123", 5);
        System.out.println("Before saving: " + user);

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("user.ser"))) {
            out.writeObject(user);
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("user.ser"))) {
            UserAccount loaded = (UserAccount) in.readObject();
            System.out.println("After loading: " + loaded);
            // password -> null, loginCount -> 0 (default values)
        }
    }
}
