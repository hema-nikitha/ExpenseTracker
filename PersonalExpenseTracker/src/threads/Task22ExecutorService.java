package threads;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

// Task 22: Manage many tasks with ExecutorService

public class Task22ExecutorService {

    public static void main(String[] args) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);

        // Make a list of tasks
        List<Callable<String>> tasks = new ArrayList<>();
        tasks.add(() -> "Food total calculated by " + Thread.currentThread().getName());
        tasks.add(() -> "Travel total calculated by " + Thread.currentThread().getName());
        tasks.add(() -> "Shopping total calculated by " + Thread.currentThread().getName());

        // invokeAll() runs ALL tasks and waits until every one is finished
        List<Future<String>> results = executor.invokeAll(tasks);

        for (Future<String> f : results) {
            System.out.println(f.get());
        }

        executor.shutdown();
    }
}
