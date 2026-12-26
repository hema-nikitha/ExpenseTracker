package threads;

// Task 11: Set thread priorities using setPriority()

public class Task11Priority {

    public static void main(String[] args) {
        Runnable task = () -> {
            Thread t = Thread.currentThread();
            System.out.println(t.getName() + " running with priority " + t.getPriority());
        };

        Thread low = new Thread(task, "Low");
        Thread normal = new Thread(task, "Normal");
        Thread high = new Thread(task, "High");

        low.setPriority(Thread.MIN_PRIORITY);      // 1
        normal.setPriority(Thread.NORM_PRIORITY);  // 5 (default)
        high.setPriority(Thread.MAX_PRIORITY);     // 10

        low.start();
        normal.start();
        high.start();

        System.out.println("Main priority: " + Thread.currentThread().getPriority());
        // Note: priority is only a HINT to the OS. High is NOT guaranteed to run first.
    }
}
