package threads;

// Task 4: Compare start() and run()

class WorkThread extends Thread {

    @Override
    public void run() {
        System.out.println("run() is executing in: " + Thread.currentThread().getName());
    }
}

public class Task04StartVsRun {

    public static void main(String[] args) {
        System.out.println("main() is executing in: " + Thread.currentThread().getName());

        // 1. Calling run() directly: just a normal method call, NO new thread
        WorkThread t1 = new WorkThread();
        System.out.println("\n--- Calling t1.run() ---");
        t1.run();

        // 2. Calling start(): creates a NEW thread, which then calls run()
        WorkThread t2 = new WorkThread();
        System.out.println("\n--- Calling t2.start() ---");
        t2.start();

        // 3. Calling start() twice on the same thread is NOT allowed
        try {
            t2.start();
        } catch (IllegalThreadStateException e) {
            System.out.println("Error: a thread can be started only once -> " + e);
        }
    }
}
