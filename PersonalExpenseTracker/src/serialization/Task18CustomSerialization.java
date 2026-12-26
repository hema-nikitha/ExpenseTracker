package serialization;

import java.io.*;

// Task 18: Custom serialization with private writeObject() and readObject()
// Java calls these two methods AUTOMATICALLY if your class has them.

class Order implements Serializable {
    private static final long serialVersionUID = 1L;

    String item;
    int quantity;
    double pricePerItem;
    transient double totalPrice;   // not saved: we can calculate it again

    Order(String item, int quantity, double pricePerItem) {
        this.item = item;
        this.quantity = quantity;
        this.pricePerItem = pricePerItem;
        this.totalPrice = quantity * pricePerItem;
    }

    // Called by Java during SAVING
    private void writeObject(ObjectOutputStream out) throws IOException {
        System.out.println("  [custom writeObject() called]");
        out.defaultWriteObject();                          // save normal fields (item, quantity, price)
        out.writeLong(System.currentTimeMillis());         // save something extra: when it was saved
    }

    // Called by Java during LOADING
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        System.out.println("  [custom readObject() called]");
        in.defaultReadObject();                            // load normal fields
        long savedAt = in.readLong();                      // read the extra value in the SAME order
        totalPrice = quantity * pricePerItem;              // rebuild the transient field
        System.out.println("  Saved " + (System.currentTimeMillis() - savedAt) + " ms ago");
    }

    @Override
    public String toString() {
        return "Order{item='" + item + "', quantity=" + quantity + ", price=" + pricePerItem + ", total=" + totalPrice + "}";
    }
}

public class Task18CustomSerialization {

    public static void main(String[] args) throws Exception {
        Order order = new Order("Notebook", 3, 40.0);
        System.out.println("Saving:  " + order);

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("order.ser"))) {
            out.writeObject(order);
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("order.ser"))) {
            Order loaded = (Order) in.readObject();
            System.out.println("Loaded:  " + loaded);
            System.out.println("-> total was transient, but readObject() rebuilt it (not 0.0)");
        }
    }
}
