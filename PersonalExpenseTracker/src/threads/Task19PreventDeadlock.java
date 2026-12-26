package threads;

// Task 19: Prevent deadlock with lock ordering (all threads lock in the SAME order)

public class Task19PreventDeadlock {

    private static final Object accountA = new Object();
    private static final Object accountB = new Object();

    public static void main(String[] args) throws InterruptedException {

        // Both threads lock A first, then B
        Runnable task = () -> {
            String name = Thread.currentThread().getName();
            synchronized (accountA) {
                System.out.println(name + ": locked A");
                Task18Deadlock.sleep(100);
                synchronized (accountB) {
                    System.out.println(name + ": locked B -> transfer done");
                }
            }
        };

        Thread t1 = new Thread(task, "T1");
        Thread t2 = new Thread(task, "T2");
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println("Both finished. No deadlock!");
    }
}
