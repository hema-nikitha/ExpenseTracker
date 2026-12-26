package serialization;

import java.io.*;

// Task 9: Serialize an object that contains another object

class Address implements Serializable {   // the inner object must ALSO be Serializable
    String city;
    String state;

    Address(String city, String state) {
        this.city = city;
        this.state = state;
    }

    @Override
    public String toString() {
        return city + ", " + state;
    }
}

class Person implements Serializable {
    String name;
    Address address;   // object inside an object

    Person(String name, Address address) {
        this.name = name;
        this.address = address;
    }

    @Override
    public String toString() {
        return "Person{name='" + name + "', address=" + address + "}";
    }
}

public class Task09NestedObjects {

    public static void main(String[] args) throws Exception {
        Person p = new Person("Hema", new Address("Vijayawada", "Andhra Pradesh"));

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("person.ser"))) {
            out.writeObject(p);   // Address is saved automatically along with Person
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("person.ser"))) {
            Person loaded = (Person) in.readObject();
            System.out.println("Loaded: " + loaded);
        }
    }
}
