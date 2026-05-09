# 🎓 Student Management System — Java OOP Scratch Assessment

## Overview

In this scratch assessment, **no skeleton code is provided**. You must design and implement
the entire system from scratch based on the class diagram and requirements below.

This simulates the **hardest version** of your real assessment — read the class diagram,
understand the relationships, and implement everything yourself.

---

## Time Limit

**3 hours**

---

## Assessment Structure

| Component | Weight |
|---|---|
| Implementation | 60% |
| UML Class Diagram | 25% |
| Long Question | 15% |

---

## Class Diagram

```
┌─────────────────────────────────┐
│           <<model>>             │
│            Module               │
├─────────────────────────────────┤
│ - code: String                  │
│ - name: String                  │
│ - credits: int                  │
├─────────────────────────────────┤
│ + Module(code, name, credits)   │
│ + code(): String                │
│ + name(): String                │
│ + credits(): int                │
│ + updateCredits(int): void      │
│ + toString(): String            │
└─────────────────────────────────┘

┌─────────────────────────────────────┐
│             <<model>>               │
│              Student                │
├─────────────────────────────────────┤
│ - studentId: String                 │
│ - name: String                      │
│ - email: String                     │
│ - enrolledModules: List<Module>     │
├─────────────────────────────────────┤
│ + Student(studentId, name, email)   │
│ + studentId(): String               │
│ + name(): String                    │
│ + email(): String                   │
│ + enrolledModules(): List<Module>   │  ← defensive copy!
│ + enrolIn(Module): void             │
│ + toString(): String                │
└─────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│                    <<model>>                        │
│                  EnrolmentRequest                   │
├─────────────────────────────────────────────────────┤
│ - requestId: int                                    │
│ - studentName: String                               │
│ - studentId: String                                 │
│ - moduleCode: String                                │
│ - status: EnrolmentStatus                           │
├─────────────────────────────────────────────────────┤
│ + EnrolmentRequest(requestId, studentName,          │
│                    studentId, moduleCode)           │
│ + requestId(): int                                  │
│ + studentName(): String                             │
│ + studentId(): String                               │
│ + moduleCode(): String                              │
│ + status(): EnrolmentStatus                         │
│ + updateStatus(EnrolmentStatus): void               │
│ + toString(): String                                │
├─────────────────────────────────────────────────────┤
│ <<enum>> EnrolmentStatus                            │
│   PENDING, IN_PROGRESS, COMPLETED, REJECTED         │
└─────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────┐
│                    <<abstract service>>                  │
│                       Institution                        │
├──────────────────────────────────────────────────────────┤
│ - institutionName: String                                │
│ - modules: Map<String, Module>                           │
│ - students: Map<String, Student>                         │
│ - requestQueue: List<EnrolmentRequest>                   │
│ - requestCounter: int                                    │
├──────────────────────────────────────────────────────────┤
│ + Institution(institutionName)                           │
│ + addModule(Module): void                               │
│ + getModule(String): Module                             │
│ + getAllModules(): Map<String, Module>   ← unmodifiable  │
│ + registerStudent(Student): void                        │
│ + getStudent(String): Student                           │
│ + getAllStudents(): Map<String, Student> ← unmodifiable  │
│ + submitEnrolment(studentName, studentId, moduleCode)   │
│       : EnrolmentRequest                                │
│   throws IllegalArgumentException if student or         │
│   module not found                                      │
│ + processNextRequest(): EnrolmentRequest                │
│   (calls enrol(request), returns null if queue empty)   │
│ + requestQueue(): List<EnrolmentRequest> ← unmodifiable │
│ + institutionName(): String                             │
│ # enrol(EnrolmentRequest): void  ← abstract            │
└──────────────────────────────────────────────────────────┘
         ▲                      ▲
         │ extends              │ extends
         │                      │

┌──────────────────────────────┐   ┌──────────────────────────────┐
│       UniversityAdmin        │   │       CollegeAdmin            │
├──────────────────────────────┤   ├──────────────────────────────┤
│                              │   │                              │
├──────────────────────────────┤   ├──────────────────────────────┤
│ + UniversityAdmin(name)      │   │ + CollegeAdmin(name)         │
│ + enrol(request): void       │   │ + enrol(request): void       │
│   Applies enrolment and      │   │   Applies enrolment and      │
│   prints:                    │   │   prints:                    │
│   "[name] enrolling          │   │   "[name] enrolling          │
│   [studentName] in           │   │   [studentName] in           │
│   [moduleCode] — academic    │   │   [moduleCode] — vocational  │
│   track confirmed."          │   │   track confirmed."          │
└──────────────────────────────┘   └──────────────────────────────┘
```

---

## Relationships

| Relationship | Type | Description |
|---|---|---|
| `Student` → `Module` | Association | A `Student` holds a `List<Module>` of enrolled modules |
| `EnrolmentRequest` | — | References student info and module code by value |
| `UniversityAdmin` → `Institution` | Inheritance | Extends and provides `enrol()` implementation |
| `CollegeAdmin` → `Institution` | Inheritance | Extends and provides `enrol()` implementation |

---

## Key Behaviours

### `submitEnrolment(studentName, studentId, moduleCode)`
- Increments `requestCounter`, creates a new `EnrolmentRequest`
- Throws `IllegalArgumentException` if the student or module does not exist in the system
- Adds the request to `requestQueue`

### `processNextRequest()`
- Finds the first `PENDING` request in the queue
- Sets status to `IN_PROGRESS`
- Calls the abstract `enrol(request)` method (implemented by subclass)
- Sets status to `COMPLETED`
- Returns the completed request
- Returns `null` if no pending requests

### `enrol(request)` — in subclasses
- Get the student: `getStudent(request.studentId())`
- Get the module: `getModule(request.moduleCode())`
- Enrol the student: `student.enrolIn(module)`
- Print the confirmation message (see diagram above)

---

## Project Structure — You Create ALL Files

```
student-management/
├── pom.xml                  ← provided
└── src/
    ├── main/
    │   └── java/
    │       └── za/co/wethinkcode/
    │           ├── Main.java
    │           ├── model/
    │           │   ├── Module.java          ← CREATE from scratch
    │           │   ├── Student.java         ← CREATE from scratch
    │           │   └── EnrolmentRequest.java← CREATE from scratch
    │           └── service/
    │               ├── Institution.java     ← CREATE from scratch
    │               ├── UniversityAdmin.java ← CREATE from scratch
    │               └── CollegeAdmin.java    ← CREATE from scratch
    └── test/
        └── java/
            └── za/co/wethinkcode/
                ├── TestModule.java          ← provided
                ├── TestStudent.java         ← provided
                ├── TestEnrolmentRequest.java← provided
                └── TestInstitution.java     ← provided
```

---

## Requirements

- All fields must be `private`
- `enrolledModules()` in `Student` must return a **defensive copy**
- `getAllModules()` and `getAllStudents()` must return **unmodifiable maps**
- `requestQueue()` must return an **unmodifiable list**
- `UniversityAdmin` and `CollegeAdmin` must `extend Institution`
- Both subclass constructors must call `super(name)`
- Both subclasses must `@Override` the `enrol()` method

---

## UML Class Diagram

Produce your OWN UML diagram (do not copy the text one above — draw it in draw.io).
Include all classes, fields, methods, and relationships.
Export as `uml.pdf`.

---

## Long Question

Answer in `answers.txt`:

**"Explain how encapsulation and inheritance each appear in your implementation.
Give one concrete example of each, referencing actual class and method names from your code."**

---

## Tips for Scratch Implementation

1. Start with `Module` — it's the simplest (like `Ingredient`)
2. Then `Student` — remember defensive copy for `enrolledModules()`
3. Then `EnrolmentRequest` — includes the enum (like `Order`)
4. Then `Institution` (abstract) — the hardest, but mirrors `CoffeeMachine` exactly
5. Finally `UniversityAdmin` and `CollegeAdmin` — the easiest, just `extends` + `super()` + `@Override`

*No hints in the code this time. Trust what you've practised. You know this! 🎓*
