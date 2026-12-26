package threads;

import java.util.concurrent.atomic.AtomicInteger;

// Task 26: Thread-safe counter with AtomicInteger (no synchronized needed)

public class Task26AtomicInteger {

    private static int normalCounter = 0;                          // NOT safe
    private static AtomicInteger atomicCounter = new AtomicInteger(0);   // safe

    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> {
            for (int i = 0; i < 100000; i++) {
                normalCounter++;                  // read + add + write: can be lost
                atomicCounter.incrementAndGet();  // done as ONE step: never lost
            }
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println("Expected:        200000");
        System.out.println("Normal counter:  " + normalCounter);       // usually less
        System.out.println("Atomic counter:  " + atomicCounter.get()); // always 200000
    }
}
