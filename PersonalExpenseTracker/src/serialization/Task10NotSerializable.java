package serialization;

import java.io.*;

// Task 10: What happens when a field's class is NOT Serializable

class Engine {                         // NOT Serializable
    String type = "Petrol";
}

class Car implements Serializable {
    String model;
    Engine engine = new Engine();      // problem field

    Car(String model) {
        this.model = model;
    }
}

class SafeCar implements Serializable {
    String model;
    transient Engine engine = new Engine();   // Fix 1: skip it with transient

    SafeCar(String model) {
        this.model = model;
    }
}

public class Task10NotSerializable {

    public static void main(String[] args) throws Exception {
        // Problem
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("car.ser"))) {
            out.writeObject(new Car("Swift"));
        } catch (NotSerializableException e) {
            System.out.println("NotSerializableException: " + e.getMessage());
            System.out.println("-> Car is Serializable, but its Engine field is not.\n");
        }

        // Fix
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("car.ser"))) {
            out.writeObject(new SafeCar("Swift"));
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("car.ser"))) {
            SafeCar loaded = (SafeCar) in.readObject();
            System.out.println("Fixed with transient -> model: " + loaded.model + ", engine: " + loaded.engine);
            System.out.println("Other fix: make Engine implement Serializable, then engine is saved too.");
        }
    }
}
