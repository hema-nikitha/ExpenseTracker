package threads;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

// Task 25: Shut down an executor safely

public class Task25Shutdown {

    public static void main(String[] args) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);

        for (int i = 1; i <= 4; i++) {
            int taskNo = i;
            executor.submit(() -> {
                try {
                    Thread.sleep(1000);
                    System.out.println("Task " + taskNo + " finished");
                } catch (InterruptedException e) {
                    System.out.println("Task " + taskNo + " was stopped");
                }
            });
        }

        // 1. shutdown(): no NEW tasks accepted, but already-submitted tasks still finish
        executor.shutdown();
        System.out.println("shutdown() called. Is shut down? " + executor.isShutdown());

        // 2. awaitTermination(): wait (max 5 seconds) for running tasks to finish
        if (executor.awaitTermination(5, TimeUnit.SECONDS)) {
            System.out.println("All tasks finished cleanly");
        } else {
            // 3. shutdownNow(): force stop if they take too long
            List<Runnable> notStarted = executor.shutdownNow();
            System.out.println("Forced stop. Tasks never started: " + notStarted.size());
        }

        System.out.println("Is terminated? " + executor.isTerminated());
    }
}
