package za.co.wethinkcode.service;

import za.co.wethinkcode.model.TransactionRequest;

public abstract class Bank {

    // TODO: declare private fields here (bankName, accounts, requestQueue, requestCounter)

    // TODO: implement constructor — accepts bankName
    //       Initialise accounts as new HashMap<>(), requestQueue as new ArrayList<>()

    // TODO: implement addAccount(Account account)

    // TODO: implement getAccount(String accountNumber) — returns null if not found

    // TODO: implement getAllAccounts() — returns UNMODIFIABLE map

    // TODO: implement submitRequest(String customerName, String accountNumber, Transaction transaction)
    //       requestId = ++requestCounter
    //       Throws IllegalArgumentException if account number not found

    // TODO: implement processNextRequest()
    //       Find first PENDING request → IN_PROGRESS → call processTransaction() → COMPLETED → return it
    //       Return null if no pending requests

    // TODO: implement requestQueue() — returns UNMODIFIABLE list

    // TODO: implement bankName() — returns bankName

    /**
     * Bank-specific transaction processing logic.
     * Called automatically by processNextRequest().
     * Apply the transaction to the correct account and print a message.
     *
     * @param request the request currently being processed
     */
    protected abstract void processTransaction(TransactionRequest request);
}
