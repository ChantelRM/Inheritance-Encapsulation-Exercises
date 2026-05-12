package za.co.wethinkcode.model;

public class Transaction {

    // TODO: declare private fields here (description, amount)
    private String description;
    private double amount;

    // TODO: implement constructor — accepts description and amount

    public Transaction(String description, double amount) {
        this.description = description;
        this.amount = amount;
    }

    // TODO: implement getters: description() and amount()

    public String description() {
        return description;
    }

    public double amount() {
        return amount;
    }

    // TODO: implement updateAmount(double) — throws IllegalArgumentException if negative

    public void setAmount(double amount) {
        if(amount <0) throw new IllegalArgumentException();
        this.amount = amount;
    }

    // TODO: override toString() — e.g. "Salary deposit: R150.0"

    @Override
    public String toString() {
        return this.description + ": " + "R"+this.amount;
    }
}
