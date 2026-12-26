package threads;

import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

// Task 20: Create a task using Callable (a task that RETURNS a result)

class SumTask implements Callable<Integer> {
    private final int n;

    SumTask(int n) {
        this.n = n;
    }

    // call() is like run(), but it RETURNS a value and can throw exceptions
    @Override
    public Integer call() throws Exception {
        int sum = 0;
        for (int i = 1; i <= n; i++) {
            sum += i;
        }
        System.out.println(Thread.currentThread().getName() + " calculated the sum");
        return sum;
    }
}

public class Task20Callable {

    public static void main(String[] args) throws Exception {
        SumTask task = new SumTask(100);

        // A Thread can't take a Callable directly, so wrap it in a FutureTask
        FutureTask<Integer> futureTask = new FutureTask<>(task);
        Thread t = new Thread(futureTask, "Calculator");
        t.start();

        int result = futureTask.get();   // waits for the result
        System.out.println("Sum of 1 to 100 = " + result);
    }
}
