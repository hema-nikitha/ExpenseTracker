package threads;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

// Task 24: submit() does not wait. Main keeps working, and collects the result later.

public class Task24Submit {

    public static void main(String[] args) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);

        System.out.println("Main: submitting backup task");
        Future<String> backup = executor.submit(() -> {
            Thread.sleep(1500);
            return "Backup completed";
        });
        System.out.println("Main: submit() returned immediately, I am free!");

        // Main does other work while the backup runs
        for (int i = 1; i <= 3; i++) {
            System.out.println("Main: showing menu option " + i);
            Thread.sleep(300);
        }

        // Now we actually need the result
        System.out.println("Main: now waiting for backup result...");
        System.out.println("Main: " + backup.get());

        executor.shutdown();
    }
}
