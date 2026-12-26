package threads;

// Task 7: Print numbers with a time gap using sleep()

public class Task07Sleep {

    public static void main(String[] args) {
        for (int i = 1; i <= 5; i++) {
            System.out.println("Number: " + i);
            try {
                Thread.sleep(1000);   // pause THIS thread for 1000 ms = 1 second
            } catch (InterruptedException e) {
                System.out.println("Sleep was interrupted");
            }
        }
        System.out.println("Done");
    }
}
