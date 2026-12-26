package threads;

// Task 8: Make main wait for another thread using join()

public class Task08Join {

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            for (int i = 1; i <= 3; i++) {
                System.out.println("Worker: step " + i);
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    System.out.println("Worker interrupted");
                }
            }
            System.out.println("Worker finished");
        }, "Worker");

        worker.start();

        System.out.println("Main: waiting for worker...");
        worker.join();   // main STOPS here until worker is finished
        System.out.println("Main: worker is done, main continues");
    }
}
