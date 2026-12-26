package threads;

// Task 3: Run main thread and child thread at the same time (concurrent execution)

class CounterThread extends Thread {

    @Override
    public void run() {
        for (int i = 1; i <= 5; i++) {
            System.out.println("Child thread: " + i);
            pause();
        }
    }

    // small pause so we can SEE the two threads take turns
    static void pause() {
        try {
            Thread.sleep(100);   // 100 ms (you'll learn sleep() fully in Task 7)
        } catch (InterruptedException e) {
            System.out.println("Interrupted");
        }
    }
}

public class Task03TwoThreads {

    public static void main(String[] args) {
        CounterThread child = new CounterThread();
        child.start();   // child starts running its loop...

        // ...while main runs its own loop at the same time
        for (int i = 1; i <= 5; i++) {
            System.out.println("Main thread: " + i);
            CounterThread.pause();
        }
    }
}
