package threads;

// Task 16: Synchronize an entire method (withdraw: check balance, then take money)

class ATMAccount {
    private int balance = 1000;

    // Whole method is locked: the "check" and the "take" happen together
    public synchronized void withdraw(String person, int amount) {
        System.out.println(person + " wants Rs. " + amount + " | balance: " + balance);
        if (balance >= amount) {
            try {
                Thread.sleep(100);   // pretend the ATM is slow
            } catch (InterruptedException e) {
                System.out.println("Interrupted");
            }
            balance = balance - amount;
            System.out.println(person + " got Rs. " + amount + " | balance left: " + balance);
        } else {
            System.out.println(person + ": Insufficient balance!");
        }
    }
}

public class Task16SyncMethod {

    public static void main(String[] args) throws InterruptedException {
        ATMAccount account = new ATMAccount();

        // Both try to take 800 from a 1000 balance at the same time
        Thread a = new Thread(() -> account.withdraw("Ravi", 800), "Ravi");
        Thread b = new Thread(() -> account.withdraw("Sita", 800), "Sita");
        a.start();
        b.start();
        a.join();
        b.join();
        // Without synchronized, BOTH could pass the check and balance would go to -600.
    }
}
