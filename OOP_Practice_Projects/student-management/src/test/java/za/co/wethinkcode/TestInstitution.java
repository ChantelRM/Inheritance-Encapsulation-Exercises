package za.co.wethinkcode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.model.EnrolmentRequest;
import za.co.wethinkcode.model.Module;
import za.co.wethinkcode.model.Student;
import za.co.wethinkcode.service.CollegeAdmin;
import za.co.wethinkcode.service.Institution;
import za.co.wethinkcode.service.UniversityAdmin;

import static org.junit.jupiter.api.Assertions.*;

class TestInstitution {

    private UniversityAdmin university;
    private CollegeAdmin college;
    private Student alice;
    private Student bob;
    private Module cs101;
    private Module math101;

    @BeforeEach
    void setUp() {
        university = new UniversityAdmin("Test University");
        college    = new CollegeAdmin("Test College");

        alice  = new Student("STU-001", "Alice Dlamini", "alice@example.com");
        bob    = new Student("STU-002", "Bob Nkosi",     "bob@example.com");
        cs101  = new Module("CS101",   "Intro to Programming", 15);
        math101 = new Module("MATH101", "Calculus",            20);
    }

    @Test
    void addModuleAndRetrieveByCode() {
        university.addModule(cs101);
        Module found = university.getModule("CS101");
        assertNotNull(found);
        assertEquals("CS101", found.code());
    }

    @Test
    void getModule_returnsNullForUnknownCode() {
        assertNull(university.getModule("NONEXISTENT"));
    }

    @Test
    void getAllModules_returnsAllAdded() {
        university.addModule(cs101);
        university.addModule(math101);
        assertEquals(2, university.getAllModules().size());
    }

    @Test
    void getAllModules_returnsUnmodifiableView() {
        university.addModule(cs101);
        assertThrows(UnsupportedOperationException.class,
                () -> university.getAllModules().put("Hack", cs101));
    }

    @Test
    void registerStudentAndRetrieveById() {
        university.registerStudent(alice);
        Student found = university.getStudent("STU-001");
        assertNotNull(found);
        assertEquals("Alice Dlamini", found.name());
    }

    @Test
    void getAllStudents_returnsUnmodifiableView() {
        university.registerStudent(alice);
        assertThrows(UnsupportedOperationException.class,
                () -> university.getAllStudents().put("Hack", alice));
    }

    @Test
    void submitEnrolment_createsRequestWithCorrectDetails() {
        university.registerStudent(alice);
        university.addModule(cs101);
        EnrolmentRequest req = university.submitEnrolment("Alice Dlamini", "STU-001", "CS101");

        assertNotNull(req);
        assertEquals("Alice Dlamini", req.studentName());
        assertEquals("CS101", req.moduleCode());
        assertEquals(EnrolmentRequest.EnrolmentStatus.PENDING, req.status());
    }

    @Test
    void submitEnrolment_throwsWhenStudentNotFound() {
        university.addModule(cs101);
        assertThrows(IllegalArgumentException.class,
                () -> university.submitEnrolment("Ghost", "NONEXISTENT", "CS101"));
    }

    @Test
    void submitEnrolment_throwsWhenModuleNotFound() {
        university.registerStudent(alice);
        assertThrows(IllegalArgumentException.class,
                () -> university.submitEnrolment("Alice Dlamini", "STU-001", "NONEXISTENT"));
    }

    @Test
    void submitEnrolment_assignsIncrementingIds() {
        university.registerStudent(alice);
        university.registerStudent(bob);
        university.addModule(cs101);
        EnrolmentRequest r1 = university.submitEnrolment("Alice Dlamini", "STU-001", "CS101");
        EnrolmentRequest r2 = university.submitEnrolment("Bob Nkosi",     "STU-002", "CS101");
        assertEquals(r1.requestId() + 1, r2.requestId());
    }

    @Test
    void processNextRequest_returnsCompletedRequest() {
        university.registerStudent(alice);
        university.addModule(cs101);
        university.submitEnrolment("Alice Dlamini", "STU-001", "CS101");

        EnrolmentRequest completed = university.processNextRequest();
        assertNotNull(completed);
        assertEquals(EnrolmentRequest.EnrolmentStatus.COMPLETED, completed.status());
    }

    @Test
    void processNextRequest_fifoOrder() {
        university.registerStudent(alice);
        university.registerStudent(bob);
        university.addModule(cs101);
        university.submitEnrolment("Alice Dlamini", "STU-001", "CS101");
        university.submitEnrolment("Bob Nkosi",     "STU-002", "CS101");

        EnrolmentRequest first = university.processNextRequest();
        assertEquals("Alice Dlamini", first.studentName());
    }

    @Test
    void processNextRequest_returnsNullOnEmptyQueue() {
        assertNull(university.processNextRequest());
    }

    @Test
    void requestQueue_returnsUnmodifiableView() {
        university.registerStudent(alice);
        university.addModule(cs101);
        university.submitEnrolment("Alice Dlamini", "STU-001", "CS101");
        assertThrows(UnsupportedOperationException.class,
                () -> university.requestQueue().clear());
    }

    @Test
    void processNextRequest_actuallyEnrolsStudentInModule() {
        university.registerStudent(alice);
        university.addModule(cs101);
        university.submitEnrolment("Alice Dlamini", "STU-001", "CS101");
        university.processNextRequest();

        Student processed = university.getStudent("STU-001");
        assertEquals(1, processed.enrolledModules().size(),
                "After processing, student should be enrolled in the module");
        assertEquals("CS101", processed.enrolledModules().get(0).code());
    }

    @Test
    void universityAdmin_isSubclassOfInstitution() {
        assertTrue(university instanceof Institution);
    }

    @Test
    void collegeAdmin_isSubclassOfInstitution() {
        assertTrue(college instanceof Institution);
    }

    @Test
    void institutionName_returnsCorrectName() {
        assertEquals("Test University", university.institutionName());
        assertEquals("Test College",    college.institutionName());
    }

    @Test
    void collegeAdmin_canProcessRequests() {
        college.registerStudent(bob);
        college.addModule(math101);
        college.submitEnrolment("Bob Nkosi", "STU-002", "MATH101");
        EnrolmentRequest completed = college.processNextRequest();

        assertNotNull(completed);
        assertEquals(EnrolmentRequest.EnrolmentStatus.COMPLETED, completed.status());
        assertEquals(1, college.getStudent("STU-002").enrolledModules().size());
    }
}
