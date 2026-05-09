package za.co.wethinkcode;

import org.junit.jupiter.api.Test;
import za.co.wethinkcode.model.Module;

import static org.junit.jupiter.api.Assertions.*;

class TestModule {

    @Test
    void constructor_setsFields() {
        Module m = new Module("CS101", "Introduction to Programming", 15);
        assertEquals("CS101", m.code());
        assertEquals("Introduction to Programming", m.name());
        assertEquals(15, m.credits());
    }

    @Test
    void updateCredits_updatesValue() {
        Module m = new Module("CS101", "Intro to Programming", 15);
        m.updateCredits(20);
        assertEquals(20, m.credits());
    }

    @Test
    void updateCredits_throwsOnNegative() {
        Module m = new Module("CS101", "Intro to Programming", 15);
        assertThrows(IllegalArgumentException.class, () -> m.updateCredits(-1));
    }

    @Test
    void updateCredits_allowsZero() {
        Module m = new Module("CS101", "Intro to Programming", 15);
        assertDoesNotThrow(() -> m.updateCredits(0));
        assertEquals(0, m.credits());
    }

    @Test
    void toString_containsCodeAndName() {
        Module m = new Module("CS101", "Intro to Programming", 15);
        String result = m.toString();
        assertTrue(result.contains("CS101"));
        assertTrue(result.contains("Intro to Programming"));
    }
}
