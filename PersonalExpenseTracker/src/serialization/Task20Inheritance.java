package serialization;

import java.io.*;

// Task 20: Serialization with inheritance

// Case A: parent IS Serializable -> child is Serializable automatically
class Vehicle implements Serializable {
    String brand;

    Vehicle(String brand) {
        this.brand = brand;
    }
}

class Bike extends Vehicle {          // no "implements Serializable" needed here
    int engineCC;

    Bike(String brand, int engineCC) {
        super(brand);
        this.engineCC = engineCC;
    }
}

// Case B: parent is NOT Serializable, child IS
class Animal {                        // not Serializable
    String habitat = "unknown";

    Animal() {                        // no-arg constructor: Java calls it during loading
        System.out.println("  [Animal() constructor ran]");
    }
}

class Dog extends Animal implements Serializable {
    String name;

    Dog(String name, String habitat) {
        this.name = name;
        this.habitat = habitat;       // parent field
    }
}

// Case C: parent NOT Serializable AND has NO no-arg constructor
class Machine {
    String type;

    Machine(String type) {            // only a constructor WITH arguments
        this.type = type;
    }
}

class Robot extends Machine implements Serializable {
    String model;

    Robot(String type, String model) {
        super(type);
        this.model = model;
    }
}

public class Task20Inheritance {

    public static void main(String[] args) throws Exception {
        System.out.println("Case A: parent is Serializable");
        Bike bike = (Bike) copy(new Bike("Royal Enfield", 350));
        System.out.println("  brand=" + bike.brand + ", engineCC=" + bike.engineCC + "  -> both saved");

        System.out.println("\nCase B: parent is NOT Serializable");
        Dog original = new Dog("Tommy", "house");   // 1st "Animal() ran": normal object creation
        System.out.println("  (now loading...)");
        Dog dog = (Dog) copy(original);              // 2nd "Animal() ran": during loading
        System.out.println("  name=" + dog.name + ", habitat=" + dog.habitat
                + "  -> parent field LOST (reset by parent constructor)");

        System.out.println("\nCase C: parent NOT Serializable and has no no-arg constructor");
        try {
            copy(new Robot("Industrial", "R2"));
        } catch (InvalidClassException e) {
            System.out.println("  InvalidClassException: " + e.getMessage());
        }
    }

    // save to bytes and load back
    static Object copy(Object obj) throws IOException, ClassNotFoundException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(obj);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return in.readObject();
        }
    }
}
