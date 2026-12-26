package threads;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

// Task 21: Get a task's result using Future

public class Task21Future {

    public static void main(String[] args) throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();

        // submit() gives back a Future right away: a "receipt" for the result
        Future<String> future = executor.submit(() -> {
            Thread.sleep(2000);   // slow work
            return "Report ready!";
        });

        System.out.println("Is the task done? " + future.isDone());   // false

        System.out.println("Main: waiting for result...");
        String result = future.get();   // BLOCKS until the result is ready
        System.out.println("Result: " + result);

        System.out.println("Is the task done? " + future.isDone());   // true
        executor.shutdown();
    }
}
