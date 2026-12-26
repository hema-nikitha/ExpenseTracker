package threads;

// Task 18: Create a deadlock (two threads wait for each other forever)

public class Task18Deadlock {

    private static final Object accountA = new Object();
    private static final Object accountB = new Object();

    public static void main(String[] args) throws InterruptedException {

        // Thread 1: locks A, then wants B
        Thread t1 = new Thread(() -> {
            synchronized (accountA) {
                System.out.println("T1: locked A, waiting for B...");
                sleep(100);
                synchronized (accountB) {
                    System.out.println("T1: locked B");   // never happens
                }
            }
        }, "T1");

        // Thread 2: locks B, then wants A  (OPPOSITE order -> deadlock)
        Thread t2 = new Thread(() -> {
            synchronized (accountB) {
                System.out.println("T2: locked B, waiting for A...");
                sleep(100);
                synchronized (accountA) {
                    System.out.println("T2: locked A");   // never happens
                }
            }
        }, "T2");

        // daemon = these threads won't keep the program running forever
        t1.setDaemon(true);
        t2.setDaemon(true);

        t1.start();
        t2.start();

        t1.join(2000);   // wait max 2 seconds
        System.out.println("After 2 seconds -> T1: " + t1.getState() + ", T2: " + t2.getState());
        System.out.println("Both BLOCKED = DEADLOCK! Each holds one lock and waits for the other.");
    }

    static void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            System.out.println("Interrupted");
        }
    }
}
