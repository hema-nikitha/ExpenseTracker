package serialization;

import java.io.*;

// Task 7: static fields are NOT serialized (they belong to the class, not the object)

class Employee implements Serializable {
    String name;
    static String companyName = "Infosys";   // shared by all objects

    Employee(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Employee{name='" + name + "', companyName='" + companyName + "'}";
    }
}

public class Task07Static {

    public static void main(String[] args) throws Exception {
        Employee e = new Employee("Hema");
        System.out.println("Saving:  " + e);

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("employee.ser"))) {
            out.writeObject(e);
        }

        // Change the static value AFTER saving
        Employee.companyName = "TCS";

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("employee.ser"))) {
            Employee loaded = (Employee) in.readObject();
            System.out.println("Loaded:  " + loaded);
            // Shows TCS, not Infosys -> the static value was never in the file
        }
    }
}
