package threads;

// Task 2: Create your first child thread

// Step 1: Make a class that extends Thread
class MyThread extends Thread {

    // Step 2: Put the work for the new thread inside run()
    @Override
    public void run() {
        System.out.println("Child thread running: " + Thread.currentThread().getName());
        for (int i = 1; i <= 5; i++) {
            System.out.println("Child: " + i);
        }
        System.out.println("Child thread finished");
    }
}

public class Task02ChildThread {

    public static void main(String[] args) {
        System.out.println("Main thread started: " + Thread.currentThread().getName());

        // Step 3: Create the thread object (state: NEW, not running yet)
        MyThread t1 = new MyThread();

        // Step 4: start() creates a NEW thread, and that thread calls run()
        t1.start();

        System.out.println("Main thread finished");
    }
}
