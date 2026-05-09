package za.co.wethinkcode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.model.Account;
import za.co.wethinkcode.model.Transaction;
import za.co.wethinkcode.model.TransactionRequest;
import za.co.wethinkcode.service.Bank;
import za.co.wethinkcode.service.InvestmentBank;
import za.co.wethinkcode.service.SavingsBank;

import static org.junit.jupiter.api.Assertions.*;

class TestBank {

    private SavingsBank savingsBank;
    private InvestmentBank investmentBank;
    private Account aliceAccount;
    private Account bobAccount;

    @BeforeEach
    void setUp() {
        savingsBank     = new SavingsBank("Test Savings Bank");
        investmentBank  = new InvestmentBank("Test Investment Bank");

        aliceAccount = new Account("ACC-001", "Alice", 1000.0);
        bobAccount   = new Account("ACC-002", "Bob",   5000.0);
    }

    @Test
    void addAccountAndRetrieveByNumber() {
        savingsBank.addAccount(aliceAccount);
        Account found = savingsBank.getAccount("ACC-001");
        assertNotNull(found, "Should find an account that was added");
        assertEquals("ACC-001", found.accountNumber());
    }

    @Test
    void getAccount_returnsNullForUnknownNumber() {
        assertNull(savingsBank.getAccount("NONEXISTENT"),
                "Should return null for an account that was never added");
    }

    @Test
    void getAllAccounts_returnsAllAddedAccounts() {
        savingsBank.addAccount(aliceAccount);
        savingsBank.addAccount(bobAccount);
        assertEquals(2, savingsBank.getAllAccounts().size());
    }

    @Test
    void getAllAccounts_returnsUnmodifiableView() {
        savingsBank.addAccount(aliceAccount);
        assertThrows(UnsupportedOperationException.class,
                () -> savingsBank.getAllAccounts().put("Hack", aliceAccount),
                "getAllAccounts() should return an unmodifiable map");
    }

    @Test
    void submitRequest_createsRequestWithCorrectDetails() {
        savingsBank.addAccount(aliceAccount);
        Transaction t = new Transaction("Salary", 5000.0);
        TransactionRequest req = savingsBank.submitRequest("Alice", "ACC-001", t);

        assertNotNull(req);
        assertEquals("Alice", req.customerName());
        assertEquals("ACC-001", req.accountNumber());
        assertEquals(TransactionRequest.RequestStatus.PENDING, req.status());
    }

    @Test
    void submitRequest_assignsUniqueIncrementingIds() {
        savingsBank.addAccount(aliceAccount);
        Transaction t = new Transaction("Salary", 5000.0);
        TransactionRequest r1 = savingsBank.submitRequest("Alice", "ACC-001", t);
        TransactionRequest r2 = savingsBank.submitRequest("Alice", "ACC-001", t);
        assertNotEquals(r1.requestId(), r2.requestId());
        assertEquals(r1.requestId() + 1, r2.requestId());
    }

    @Test
    void submitRequest_throwsWhenAccountNotFound() {
        assertThrows(IllegalArgumentException.class,
                () -> savingsBank.submitRequest("Alice", "NONEXISTENT", new Transaction("x", 10.0)),
                "Should throw when the target account does not exist");
    }

    @Test
    void submitRequest_addsRequestToQueue() {
        savingsBank.addAccount(aliceAccount);
        savingsBank.submitRequest("Alice", "ACC-001", new Transaction("Salary", 5000.0));
        assertEquals(1, savingsBank.requestQueue().size());
    }

    @Test
    void processNextRequest_returnsCompletedRequest() {
        savingsBank.addAccount(aliceAccount);
        savingsBank.submitRequest("Alice", "ACC-001", new Transaction("Salary", 5000.0));
        TransactionRequest completed = savingsBank.processNextRequest();

        assertNotNull(completed);
        assertEquals(TransactionRequest.RequestStatus.COMPLETED, completed.status());
    }

    @Test
    void processNextRequest_processesFifoOrder() {
        savingsBank.addAccount(aliceAccount);
        savingsBank.addAccount(bobAccount);
        savingsBank.submitRequest("Alice", "ACC-001", new Transaction("Salary", 5000.0));
        savingsBank.submitRequest("Bob",   "ACC-002", new Transaction("Bonus",  1000.0));

        TransactionRequest first = savingsBank.processNextRequest();
        assertEquals("Alice", first.customerName(),
                "First request submitted should be processed first (FIFO)");
    }

    @Test
    void processNextRequest_returnsNullOnEmptyQueue() {
        assertNull(savingsBank.processNextRequest(),
                "processNextRequest() should return null when queue is empty");
    }

    @Test
    void requestQueue_returnsUnmodifiableView() {
        savingsBank.addAccount(aliceAccount);
        savingsBank.submitRequest("Alice", "ACC-001", new Transaction("Salary", 5000.0));
        assertThrows(UnsupportedOperationException.class,
                () -> savingsBank.requestQueue().clear(),
                "requestQueue() should return an unmodifiable list");
    }

    @Test
    void processNextRequest_actuallyUpdatesAccountBalance() {
        savingsBank.addAccount(aliceAccount);
        savingsBank.submitRequest("Alice", "ACC-001", new Transaction("Salary", 5000.0));
        savingsBank.processNextRequest();
        assertEquals(6000.0, savingsBank.getAccount("ACC-001").balance(), 0.001,
                "After processing a deposit, account balance should increase");
    }

    @Test
    void savingsBank_isSubclassOfBank() {
        assertTrue(savingsBank instanceof Bank,
                "SavingsBank must extend Bank");
    }

    @Test
    void investmentBank_isSubclassOfBank() {
        assertTrue(investmentBank instanceof Bank,
                "InvestmentBank must extend Bank");
    }

    @Test
    void bankName_returnsCorrectName() {
        assertEquals("Test Savings Bank",    savingsBank.bankName());
        assertEquals("Test Investment Bank", investmentBank.bankName());
    }

    @Test
    void investmentBank_canProcessRequests() {
        investmentBank.addAccount(bobAccount);
        investmentBank.submitRequest("Bob", "ACC-002", new Transaction("Investment return", 2000.0));
        TransactionRequest completed = investmentBank.processNextRequest();

        assertNotNull(completed);
        assertEquals(TransactionRequest.RequestStatus.COMPLETED, completed.status());
        assertEquals("Bob", completed.customerName());
    }
}
