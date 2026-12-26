package threads;

// Task 5: Create threads using the Runnable interface

// Step 1: Implement Runnable (instead of extending Thread)
class PrintTask implements Runnable {

    // Step 2: Put the work inside run()
    @Override
    public void run() {
        for (int i = 1; i <= 3; i++) {
            System.out.println(Thread.currentThread().getName() + " -> " + i);
        }
    }
}

public class Task05Runnable {

    public static void main(String[] args) {
        // Step 3: Create the task (the work)
        PrintTask task = new PrintTask();

        // Step 4: Give the task to a Thread object (the worker)
        Thread t1 = new Thread(task, "Worker-1");

        // Step 5: Start the thread
        t1.start();

        // Bonus: the same task can be given to another thread
        Thread t2 = new Thread(task, "Worker-2");
        t2.start();

        // Short way: lambda (Runnable has only one method, so Java allows this)
        Thread t3 = new Thread(() -> {
            System.out.println(Thread.currentThread().getName() + " -> running with a lambda");
        }, "Worker-3");
        t3.start();
    }
}
