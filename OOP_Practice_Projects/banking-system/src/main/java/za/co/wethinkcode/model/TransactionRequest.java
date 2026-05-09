package za.co.wethinkcode.model;

public class TransactionRequest {

    public enum RequestStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED,
        REJECTED
    }

    // TODO: declare private fields here (requestId, customerName, accountNumber, transaction, status)

    public TransactionRequest(int requestId, String customerName, String accountNumber, Transaction transaction) {
        // TODO: initialise all fields
        //       Set status to RequestStatus.PENDING
    }

    // TODO: implement getters: requestId(), customerName(), accountNumber(), transaction(), status()

    // TODO: implement updateStatus(RequestStatus status)

    // TODO: override toString() — include requestId, customerName, accountNumber, status
}
