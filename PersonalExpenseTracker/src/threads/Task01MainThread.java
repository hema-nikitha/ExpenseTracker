package threads;

// Task 1: Identify and rename the main thread
public class Task01MainThread {

    public static void main(String[] args) {
        System.out.println("Program started");

        // Get the thread that is running this main() method
        Thread current = Thread.currentThread();

        System.out.println("Thread name: " + current.getName());
        System.out.println("Thread ID: " + current.getId());

        // Change the thread's name
        current.setName("ExpenseTracker-Main");
        System.out.println("Updated thread name: " + current.getName());
    }
}
