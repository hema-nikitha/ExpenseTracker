package threads;

// Task 27: Coordinate threads with wait() and notify()
// Producer adds an expense, Consumer saves it. They take turns.

class ExpenseBox {
    private String expense;           // holds ONE item at a time
    private boolean hasItem = false;

    public synchronized void put(String item) throws InterruptedException {
        while (hasItem) {
            wait();                   // box is full -> producer waits
        }
        expense = item;
        hasItem = true;
        System.out.println("Produced: " + item);
        notifyAll();                  // wake the consumer
    }

    public synchronized String take() throws InterruptedException {
        while (!hasItem) {
            wait();                   // box is empty -> consumer waits
        }
        hasItem = false;
        System.out.println("Consumed: " + expense);
        notifyAll();                  // wake the producer
        return expense;
    }
}

public class Task27WaitNotify {

    public static void main(String[] args) throws InterruptedException {
        ExpenseBox box = new ExpenseBox();
        String[] items = {"Food 250", "Travel 100", "Shopping 500"};

        Thread producer = new Thread(() -> {
            try {
                for (String item : items) {
                    box.put(item);
                }
            } catch (InterruptedException e) {
                System.out.println("Producer interrupted");
            }
        }, "Producer");

        Thread consumer = new Thread(() -> {
            try {
                for (int i = 0; i < items.length; i++) {
                    box.take();
                }
            } catch (InterruptedException e) {
                System.out.println("Consumer interrupted");
            }
        }, "Consumer");

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
        System.out.println("All expenses processed");
    }
}
