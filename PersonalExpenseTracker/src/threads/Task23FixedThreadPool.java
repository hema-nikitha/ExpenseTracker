package threads;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Task 23: A fixed-size thread pool (3 threads do 6 tasks)

public class Task23FixedThreadPool {

    public static void main(String[] args) {
        ExecutorService pool = Executors.newFixedThreadPool(3);   // only 3 workers

        for (int i = 1; i <= 6; i++) {
            int taskNo = i;
            pool.execute(() -> {
                System.out.println("Task " + taskNo + " done by " + Thread.currentThread().getName());
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    System.out.println("Interrupted");
                }
            });
        }

        pool.shutdown();
        // Only pool-1-thread-1, -2, -3 appear: the SAME 3 threads are reused for all 6 tasks
    }
}
