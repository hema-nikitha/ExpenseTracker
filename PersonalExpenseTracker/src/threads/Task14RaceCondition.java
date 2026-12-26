package threads;

// Task 14: Reproduce a race condition (wrong result because of no synchronization)

class UnsafeAccount {
    private int balance = 0;

    public void deposit(int amount) {
        balance = balance + amount;   // NOT safe: read -> add -> write can mix between threads
    }

    public int getBalance() {
        return balance;
    }
}

public class Task14RaceCondition {

    public static void main(String[] args) throws InterruptedException {
        UnsafeAccount account = new UnsafeAccount();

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
        System.out.println("Actual balance:   " + account.getBalance());   // usually LESS
    }
}
