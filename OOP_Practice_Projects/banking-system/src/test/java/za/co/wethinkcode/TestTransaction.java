package za.co.wethinkcode;

import org.junit.jupiter.api.Test;
import za.co.wethinkcode.model.Transaction;

import static org.junit.jupiter.api.Assertions.*;

class TestTransaction {

    @Test
    void constructor_setsDescriptionAndAmount() {
        Transaction t = new Transaction("Salary deposit", 5000.0);
        assertEquals("Salary deposit", t.description());
        assertEquals(5000.0, t.amount());
    }

    @Test
    void updateAmount_updatesValue() {
        Transaction t = new Transaction("Bonus", 1000.0);
        t.updateAmount(2000.0);
        assertEquals(2000.0, t.amount());
    }

    @Test
    void updateAmount_throwsOnNegativeValue() {
        Transaction t = new Transaction("Payment", 500.0);
        assertThrows(IllegalArgumentException.class,
                () -> t.updateAmount(-100.0));
    }

    @Test
    void updateAmount_allowsZero() {
        Transaction t = new Transaction("Zero test", 100.0);
        assertDoesNotThrow(() -> t.updateAmount(0.0));
        assertEquals(0.0, t.amount());
    }

    @Test
    void toString_containsDescriptionAndAmount() {
        Transaction t = new Transaction("Salary deposit", 5000.0);
        String result = t.toString();
        assertTrue(result.contains("Salary deposit"),
                "toString() should contain the description");
        assertTrue(result.contains("5000"),
                "toString() should contain the amount");
    }
}
