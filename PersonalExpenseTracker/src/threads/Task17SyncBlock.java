package threads;

// Task 17: Synchronize only a specific block (lock only what really needs it)

class LoggedAccount {
    private int balance = 0;
    private final Object lock = new Object();

    public void deposit(String person, int amount) {
        // Not shared -> no lock needed (other threads can do this at the same time)
        String message = person + " depositing Rs. " + amount;

        // Only the shared data change is locked
        synchronized (lock) {
            balance = balance + amount;
        }

        // Not shared -> no lock needed
        if (amount >= 100000) {
            System.out.println(message);
        }
    }

    public int getBalance() {
        synchronized (lock) {
            return balance;
        }
    }
}

public class Task17SyncBlock {

    public static void main(String[] args) throws InterruptedException {
        LoggedAccount account = new LoggedAccount();

        Runnable task = () -> {
            for (int i = 0; i < 100000; i++) {
                account.deposit(Thread.currentThread().getName(), 1);
            }
        };

        Thread t1 = new Thread(task, "T1");
        Thread t2 = new Thread(task, "T2");
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println("Expected balance: 200000");
        System.out.println("Actual balance:   " + account.getBalance());
    }
}
