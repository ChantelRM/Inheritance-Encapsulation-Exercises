package za.co.wethinkcode;

import org.junit.jupiter.api.Test;
import za.co.wethinkcode.model.Transaction;
import za.co.wethinkcode.model.TransactionRequest;

import static org.junit.jupiter.api.Assertions.*;

class TestTransactionRequest {

    private Transaction sampleTransaction() {
        return new Transaction("Salary deposit", 5000.0);
    }

    @Test
    void constructor_setsFieldsCorrectly() {
        TransactionRequest req = new TransactionRequest(1, "Alice", "ACC-001", sampleTransaction());
        assertEquals(1, req.requestId());
        assertEquals("Alice", req.customerName());
        assertEquals("ACC-001", req.accountNumber());
        assertEquals("Salary deposit", req.transaction().description());
    }

    @Test
    void constructor_defaultsStatusToPending() {
        TransactionRequest req = new TransactionRequest(1, "Alice", "ACC-001", sampleTransaction());
        assertEquals(TransactionRequest.RequestStatus.PENDING, req.status(),
                "A new request should have PENDING status");
    }

    @Test
    void updateStatus_toInProgress() {
        TransactionRequest req = new TransactionRequest(2, "Bob", "ACC-002", sampleTransaction());
        req.updateStatus(TransactionRequest.RequestStatus.IN_PROGRESS);
        assertEquals(TransactionRequest.RequestStatus.IN_PROGRESS, req.status());
    }

    @Test
    void updateStatus_toCompleted() {
        TransactionRequest req = new TransactionRequest(3, "Carol", "ACC-003", sampleTransaction());
        req.updateStatus(TransactionRequest.RequestStatus.COMPLETED);
        assertEquals(TransactionRequest.RequestStatus.COMPLETED, req.status());
    }

    @Test
    void updateStatus_toRejected() {
        TransactionRequest req = new TransactionRequest(4, "Dave", "ACC-004", sampleTransaction());
        req.updateStatus(TransactionRequest.RequestStatus.REJECTED);
        assertEquals(TransactionRequest.RequestStatus.REJECTED, req.status());
    }

    @Test
    void requestStatus_hasFourValues() {
        TransactionRequest.RequestStatus[] values = TransactionRequest.RequestStatus.values();
        assertEquals(4, values.length,
                "RequestStatus must define exactly 4 values: PENDING, IN_PROGRESS, COMPLETED, REJECTED");
    }

    @Test
    void toString_containsRequestDetails() {
        TransactionRequest req = new TransactionRequest(5, "Eve", "ACC-005", sampleTransaction());
        String result = req.toString();
        assertTrue(result.contains("Eve"), "toString() should include customer name");
        assertTrue(result.contains("ACC-005"), "toString() should include account number");
    }
}
