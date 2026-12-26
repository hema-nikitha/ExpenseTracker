package threads;

// Task 13: A shared bank account (one object used by many threads)

class BankAccount {
    private int balance = 0;

    public void deposit(int amount) {
        balance = balance + amount;
    }

    public int getBalance() {
        return balance;
    }
}

public class Task13SharedAccount {

    public static void main(String[] args) throws InterruptedException {
        BankAccount account = new BankAccount();   // ONE shared object

        // Two people deposit into the SAME account at the same time
        Thread husband = new Thread(() -> account.deposit(500), "Husband");
        Thread wife = new Thread(() -> account.deposit(300), "Wife");

        husband.start();
        wife.start();
        husband.join();
        wife.join();

        System.out.println("Final balance: " + account.getBalance());   // 800
        // Works here because each thread deposits only ONCE.
        // In Task 14, many deposits will break it.
    }
}
