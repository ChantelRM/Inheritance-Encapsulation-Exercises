package za.co.wethinkcode;

import org.junit.jupiter.api.Test;
import za.co.wethinkcode.model.EnrolmentRequest;

import static org.junit.jupiter.api.Assertions.*;

class TestEnrolmentRequest {

    @Test
    void constructor_setsFields() {
        EnrolmentRequest req = new EnrolmentRequest(1, "Alice", "STU-001", "CS101");
        assertEquals(1, req.requestId());
        assertEquals("Alice", req.studentName());
        assertEquals("STU-001", req.studentId());
        assertEquals("CS101", req.moduleCode());
    }

    @Test
    void constructor_defaultsStatusToPending() {
        EnrolmentRequest req = new EnrolmentRequest(1, "Alice", "STU-001", "CS101");
        assertEquals(EnrolmentRequest.EnrolmentStatus.PENDING, req.status());
    }

    @Test
    void updateStatus_toInProgress() {
        EnrolmentRequest req = new EnrolmentRequest(2, "Bob", "STU-002", "MATH101");
        req.updateStatus(EnrolmentRequest.EnrolmentStatus.IN_PROGRESS);
        assertEquals(EnrolmentRequest.EnrolmentStatus.IN_PROGRESS, req.status());
    }

    @Test
    void updateStatus_toCompleted() {
        EnrolmentRequest req = new EnrolmentRequest(3, "Carol", "STU-003", "ENG101");
        req.updateStatus(EnrolmentRequest.EnrolmentStatus.COMPLETED);
        assertEquals(EnrolmentRequest.EnrolmentStatus.COMPLETED, req.status());
    }

    @Test
    void updateStatus_toRejected() {
        EnrolmentRequest req = new EnrolmentRequest(4, "Dave", "STU-004", "PHY101");
        req.updateStatus(EnrolmentRequest.EnrolmentStatus.REJECTED);
        assertEquals(EnrolmentRequest.EnrolmentStatus.REJECTED, req.status());
    }

    @Test
    void enrolmentStatus_hasFourValues() {
        assertEquals(4, EnrolmentRequest.EnrolmentStatus.values().length);
    }

    @Test
    void toString_containsDetails() {
        EnrolmentRequest req = new EnrolmentRequest(5, "Eve", "STU-005", "CS201");
        String result = req.toString();
        assertTrue(result.contains("Eve"));
        assertTrue(result.contains("CS201"));
    }
}
