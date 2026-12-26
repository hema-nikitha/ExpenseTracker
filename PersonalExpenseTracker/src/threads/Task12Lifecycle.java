package threads;

// Task 12: Observe the thread lifecycle (states)

public class Task12Lifecycle {

    private static final Object lock = new Object();

    public static void main(String[] args) throws InterruptedException {

        // ---- NEW -> RUNNABLE -> TIMED_WAITING -> TERMINATED ----
        Thread sleeper = new Thread(() -> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                System.out.println("Interrupted");
            }
        }, "Sleeper");

        System.out.println("1. After new:      " + sleeper.getState());   // NEW
        sleeper.start();
        System.out.println("2. After start:    " + sleeper.getState());   // RUNNABLE (or already TIMED_WAITING)
        Thread.sleep(100);
        System.out.println("3. While sleeping: " + sleeper.getState());   // TIMED_WAITING
        sleeper.join();
        System.out.println("4. After finish:   " + sleeper.getState());   // TERMINATED

        // ---- WAITING ----
        Thread waiter = new Thread(() -> {
            synchronized (lock) {
                try {
                    lock.wait();   // waits with no time limit
                } catch (InterruptedException e) {
                    System.out.println("Interrupted");
                }
            }
        }, "Waiter");
        waiter.start();
        Thread.sleep(100);
        System.out.println("5. Waiting forever: " + waiter.getState());   // WAITING

        // ---- BLOCKED ----
        Thread blocked;
        synchronized (lock) {          // main holds the lock now
            blocked = new Thread(() -> {
                synchronized (lock) {  // needs the same lock -> must wait
                    System.out.println("   Blocked thread got the lock");
                }
            }, "Blocked");
            blocked.start();
            Thread.sleep(100);
            System.out.println("6. Waiting for lock: " + blocked.getState());   // BLOCKED
            lock.notifyAll();          // also wake the waiter
        }                              // main releases the lock here

        waiter.join();
        blocked.join();
        System.out.println("7. All done: " + waiter.getState() + ", " + blocked.getState());
    }
}
