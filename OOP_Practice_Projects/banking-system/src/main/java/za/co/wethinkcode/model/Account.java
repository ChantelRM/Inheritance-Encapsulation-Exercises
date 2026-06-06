package za.co.wethinkcode.model;

import java.util.ArrayList;
import java.util.List;

public class Account {
    private String accountNumber, ownerName;
    private double balance;
    private List<Transaction> transactions;

    public Account(String accountNumber, String ownerName, double initialBalance) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = initialBalance;
        this.transactions = new ArrayList<>();
    }

    public String accountNumber() {
        return this.accountNumber;
    }

    public String ownerName() {
        return ownerName;
    }

    public double balance() {
        return this.balance;
    }

    public List<Transaction> transactions() {
        return List.copyOf(transactions);
    }

    public void addTransaction(Transaction newTrans){
        transactions.add(newTrans);
        
    }

    @Override
    public String toString() {
        return "Account{" +
                "accountNumber='" + this.accountNumber + '\'' +
                ", ownerName='" + this.ownerName + '\'' +
                ", balance=" + this.balance +
                '}';
    }

    // TODO: implement transactions() — return a DEFENSIVE COPY of the list

    // TODO: implement addTransaction(Transaction transaction)
    //       Add the transaction to the list AND update the balance
    //       Positive amount = deposit (add to balance), negative = withdrawal (subtract)

    // TODO: override toString() — include accountNumber, ownerName, and balance
}
