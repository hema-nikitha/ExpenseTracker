package Model;

import java.io.Serializable;

// Task 18: Serializable, so Expense objects can be saved as bytes (.ser files)
public class Expense implements Serializable {

    // Fixed version number: adding small things later won't break old .ser backups
    private static final long serialVersionUID = 1L;

    private int expenseId;
    private double amount;
    private String category;
    private String date;
    private String description;

    // Task 24: sensitive data -> transient, so it is NEVER written into a .ser backup
    private transient String paymentReference;   // e.g. UPI ID or card reference

    public Expense(int expenseId,double amount,String category,String date,String description){
        this.expenseId=expenseId;
        this.amount=amount;
        this.category=category;
        this.date=date;
        this.description=description;

    }
    public int getExpenseId(){
        return expenseId;

    }
    public void setExpenseId(int expenseId){
        this.expenseId=expenseId;

    }
    public double getAmount(){
        return amount;

    }
    public void setAmount(double amount){
        this.amount=amount;

    }
    public String getCategory(){
        return category;
    }
    public void setCategory(String category){
        this.category=category;

    }
    public String getDate(){
        return date;
    }
    public void setDate(String date){
        this.date=date;
    }
    public String getDescription(){
        return description;
    }
    public void setDescription(String description){
        this.description=description;
    }
    public String getPaymentReference() {
        return paymentReference;
    }

    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }

    @Override
    public String toString(){
        return "Expense{" +
                "expenseId=" + expenseId +
                ", amount=" + amount +
                ", category='" + category + '\'' +
                ", date='" + date + '\'' +
                ", description='" + description + '\'' +
                '}';
    }



    public static void main(String[] args){
        Expense e1=new Expense(101,250.0,"Food","2026-12-14","Lunch");
        System.out.println(e1);

     }
}
