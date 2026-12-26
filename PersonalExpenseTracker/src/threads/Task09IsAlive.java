package threads;

// Task 9: Check whether a thread is running using isAlive()

public class Task09IsAlive {

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                System.out.println("Worker interrupted");
            }
        }, "Worker");

        System.out.println("Before start: isAlive = " + worker.isAlive());   // false

        worker.start();
        System.out.println("After start:  isAlive = " + worker.isAlive());   // true

        worker.join();   // wait until it finishes
        System.out.println("After finish: isAlive = " + worker.isAlive());   // false
    }
}
