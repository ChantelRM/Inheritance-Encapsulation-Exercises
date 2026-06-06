package za.co.wethinkcode.model;

public class Transaction {
    private String description;
    private double amount;

    public Transaction(String description, double amount) {
        this.description = description;
        this.amount = amount;
    }

    public String description() {
        return description;
    }

    public double amount() {
        return amount;
    }

    public void updateAmount(double amount) {
        if(amount <0) throw new IllegalArgumentException();
        this.amount = amount;
    }

    @Override
    public String toString() {
        return this.description + ": " + "R"+this.amount;
    }
}
