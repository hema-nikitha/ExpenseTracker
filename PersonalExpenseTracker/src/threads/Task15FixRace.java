package threads;

// Task 15: Fix the race condition with synchronized

class SafeAccount {
    private int balance = 0;

    // synchronized = only ONE thread at a time can run this method on this object
    public synchronized void deposit(int amount) {
        balance = balance + amount;
    }

    public synchronized int getBalance() {
        return balance;
    }
}

public class Task15FixRace {

    public static void main(String[] args) throws InterruptedException {
        SafeAccount account = new SafeAccount();

        Runnable task = () -> {
            for (int i = 0; i < 100000; i++) {
                account.deposit(1);
            }
        };

        Thread t1 = new Thread(task, "T1");
        Thread t2 = new Thread(task, "T2");
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println("Expected balance: 200000");
        System.out.println("Actual balance:   " + account.getBalance());   // always 200000
    }
}
