package za.co.wethinkcode;

import org.junit.jupiter.api.Test;
import za.co.wethinkcode.model.Account;
import za.co.wethinkcode.model.Transaction;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TestAccount {

    private Account buildAccount() {
        return new Account("ACC-001", "Alice", 1000.0);
    }

    @Test
    void constructor_setsFieldsCorrectly() {
        Account account = buildAccount();
        assertEquals("ACC-001", account.accountNumber());
        assertEquals("Alice", account.ownerName());
        assertEquals(1000.0, account.balance());
    }

    @Test
    void constructor_startsWithEmptyTransactionList() {
        Account account = buildAccount();
        assertEquals(0, account.transactions().size(),
                "A new account should have no transactions");
    }

    @Test
    void getTransactions_returnsDefensiveCopy() {
        Account account = buildAccount();
        List<Transaction> copy = account.transactions();
        copy.add(new Transaction("Hack", 999.0));
        assertEquals(0, account.transactions().size(),
                "Mutating the returned list must not affect the account's internal list");
    }

    @Test
    void addTransaction_deposit_increasesBalance() {
        Account account = buildAccount();
        account.addTransaction(new Transaction("Salary", 5000.0));
        assertEquals(6000.0, account.balance(), 0.001);
    }

    @Test
    void addTransaction_withdrawal_decreasesBalance() {
        Account account = buildAccount();
        account.addTransaction(new Transaction("Groceries", -200.0));
        assertEquals(800.0, account.balance(), 0.001);
    }

    @Test
    void addTransaction_increasesTransactionCount() {
        Account account = buildAccount();
        account.addTransaction(new Transaction("Salary", 5000.0));
        account.addTransaction(new Transaction("Rent", -1500.0));
        assertEquals(2, account.transactions().size());
    }

    @Test
    void toString_containsAccountDetails() {
        Account account = buildAccount();
        String result = account.toString();
        assertTrue(result.contains("ACC-001"), "toString() should contain account number");
        assertTrue(result.contains("Alice"), "toString() should contain owner name");
    }
}
