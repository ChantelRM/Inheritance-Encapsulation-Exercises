package za.co.wethinkcode;

import org.junit.jupiter.api.Test;
import za.co.wethinkcode.model.Module;
import za.co.wethinkcode.model.Student;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TestStudent {

    private Student buildStudent() {
        return new Student("STU-001", "Alice Dlamini", "alice@example.com");
    }

    @Test
    void constructor_setsFields() {
        Student s = buildStudent();
        assertEquals("STU-001", s.studentId());
        assertEquals("Alice Dlamini", s.name());
        assertEquals("alice@example.com", s.email());
    }

    @Test
    void constructor_startsWithNoModules() {
        Student s = buildStudent();
        assertEquals(0, s.enrolledModules().size());
    }

    @Test
    void enrolledModules_returnsDefensiveCopy() {
        Student s = buildStudent();
        List<Module> copy = s.enrolledModules();
        copy.add(new Module("HACK", "Hack", 99));
        assertEquals(0, s.enrolledModules().size(),
                "Mutating returned list must not affect internal state");
    }

    @Test
    void enrolIn_addsModule() {
        Student s = buildStudent();
        s.enrolIn(new Module("CS101", "Intro to Programming", 15));
        assertEquals(1, s.enrolledModules().size());
    }

    @Test
    void enrolIn_multipleModules() {
        Student s = buildStudent();
        s.enrolIn(new Module("CS101", "Intro to Programming", 15));
        s.enrolIn(new Module("MATH101", "Calculus", 20));
        assertEquals(2, s.enrolledModules().size());
    }

    @Test
    void toString_containsStudentDetails() {
        Student s = buildStudent();
        String result = s.toString();
        assertTrue(result.contains("STU-001"));
        assertTrue(result.contains("Alice Dlamini"));
    }
}
