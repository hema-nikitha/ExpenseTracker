package threads;

// Task 6: Create multiple threads, and look at their names and IDs

public class Task06MultipleThreads {

    public static void main(String[] args) {

        // One task that every thread will run
        Runnable task = () -> {
            Thread current = Thread.currentThread();
            System.out.println("Hello from " + current.getName() + " (ID: " + current.getId() + ")");
        };

        // Create 5 threads in a loop, each with its own name
        for (int i = 1; i <= 5; i++) {
            Thread t = new Thread(task, "Worker-" + i);
            t.start();
        }

        // A thread without a name gets a default name like Thread-0
        Thread unnamed = new Thread(task);
        unnamed.start();

        // You can also set the name after creating the thread (before or after start)
        Thread later = new Thread(task);
        later.setName("Renamed-Worker");
        later.start();

        System.out.println("Main thread: " + Thread.currentThread().getName()
                + " (ID: " + Thread.currentThread().getId() + ")");
    }
}
