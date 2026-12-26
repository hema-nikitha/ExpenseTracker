package threads;

// Task 10: Interrupt a sleeping thread using interrupt()

public class Task10Interrupt {

    public static void main(String[] args) throws InterruptedException {
        Thread sleeper = new Thread(() -> {
            System.out.println("Sleeper: going to sleep for 10 seconds...");
            try {
                Thread.sleep(10000);
                System.out.println("Sleeper: woke up normally");   // won't print
            } catch (InterruptedException e) {
                System.out.println("Sleeper: I was interrupted! Waking up early.");
            }
            System.out.println("Sleeper: finished");
        }, "Sleeper");

        sleeper.start();

        Thread.sleep(2000);   // main waits 2 seconds
        System.out.println("Main: interrupting the sleeper");
        sleeper.interrupt();  // wake the sleeper early

        sleeper.join();
        System.out.println("Main: done");
    }
}
