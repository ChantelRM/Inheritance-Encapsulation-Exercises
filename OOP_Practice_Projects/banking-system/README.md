# 🏦 Banking System — Java OOP Practice Assessment

## Overview

In this practice assessment you will design and implement a banking system simulation in Java.
The program manages bank accounts and processes customer transactions through different account types.

This mirrors the **exact format** of your real assessment — TODOs in skeletons, step-by-step instructions, and a full test suite.

### Learning Outcomes
- OOP (Encapsulation, Inheritance)
- Abstract classes and the `super` keyword
- Defensive copies and unmodifiable collections
- Unit testing

---

## Time Limit (Self-imposed)

**3 hours** — same as your real test.

---

## Assessment Structure

| Component | Weight |
|---|---|
| Implementation | 60% |
| UML Class Diagram | 25% |
| Long Question | 15% |

---

## Project Structure

```
banking-system/
├── pom.xml
└── src/
    ├── main/
    │   └── java/
    │       └── za/co/wethinkcode/
    │           ├── Main.java
    │           ├── model/
    │           │   ├── Transaction.java      ← like Ingredient
    │           │   ├── Account.java          ← like Recipe
    │           │   └── TransactionRequest.java ← like Order
    │           └── service/
    │               ├── Bank.java             ← like CoffeeMachine (abstract)
    │               ├── SavingsBank.java      ← like EspressoMachine
    │               └── InvestmentBank.java   ← like DripMachine
    └── test/
        └── java/
            └── za/co/wethinkcode/
                ├── TestTransaction.java
                ├── TestAccount.java
                ├── TestTransactionRequest.java
                └── TestBank.java
```

---

## Implementation Steps

Work through the steps **in order**.

---

### Step 1 — Implement `Transaction`

**File:** `src/main/java/za/co/wethinkcode/model/Transaction.java`

A `Transaction` represents a single money movement (e.g., a deposit or withdrawal).

#### Fields

| Field       | Type     | Details |
|-------------|----------|---------|
| `description` | `String` | What the transaction is for (e.g. `"Salary deposit"`). Must be **private**. |
| `amount`    | `double` | The amount of money in Rands. Must be **private**. |

#### Constructor

Accepts `description` (String) and `amount` (double). Assigns both fields.

#### Methods

| Method | Details |
|--------|---------|
| `description()` | Returns the description. |
| `amount()` | Returns the amount. |
| `updateAmount(double)` | Updates the amount. Throws `IllegalArgumentException` if value is **negative**. |
| `toString()` | Returns e.g. `"Salary deposit: R150.0"` |

> **Encapsulation tip:** The `updateAmount` validation is exactly like `updateQuantity` in `Ingredient`. The pattern is identical!

---

### Step 2 — Implement `Account`

**File:** `src/main/java/za/co/wethinkcode/model/Account.java`

An `Account` has an owner name, an account number, a balance, and a history of transactions.

#### Fields

| Field          | Type                 | Details |
|----------------|----------------------|---------|
| `accountNumber` | `String`            | Unique account ID (e.g. `"ACC-001"`). Must be **private**. |
| `ownerName`    | `String`             | The account holder's name. Must be **private**. |
| `balance`      | `double`             | Current balance in Rands. Must be **private**. |
| `transactions` | `List<Transaction>`  | History of all transactions. Must be **private**. |

#### Constructor

Accepts `accountNumber`, `ownerName`, and `initialBalance`. Store a **new empty ArrayList** for transactions (not passed in). Set balance to `initialBalance`.

#### Methods

| Method | Details |
|--------|---------|
| `accountNumber()` | Returns account number. |
| `ownerName()` | Returns owner name. |
| `balance()` | Returns current balance. |
| `transactions()` | Returns a **defensive copy** of the transactions list. |
| `addTransaction(Transaction)` | Appends the transaction AND updates balance: deposit adds, withdrawal subtracts. |
| `toString()` | Returns account number, owner, and balance. |

> **Design Tip:** When you `addTransaction`, you need to decide if it's a credit or debit. You can add a `TransactionType` enum (DEPOSIT/WITHDRAWAL) to `Transaction`, or simply treat all amounts as signed (positive = deposit, negative = withdrawal). Look at what the tests expect.

---

### Step 3 — Implement `TransactionRequest`

**File:** `src/main/java/za/co/wethinkcode/model/TransactionRequest.java`

A `TransactionRequest` links a customer name, account number, and transaction — and tracks whether it has been processed.

#### Fields

| Field           | Type                   | Details |
|-----------------|------------------------|---------|
| `requestId`     | `int`                  | Unique numeric ID. Must be **private**. |
| `customerName`  | `String`               | The requester's name. Must be **private**. |
| `accountNumber` | `String`               | Target account number. Must be **private**. |
| `transaction`   | `Transaction`          | The transaction to apply. Must be **private**. |
| `status`        | `RequestStatus`        | Current status. Defaults to `PENDING`. Must be **private**. |

#### Enum (define inside this class)

```java
public enum RequestStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    REJECTED
}
```

#### Constructor

Accepts `requestId`, `customerName`, `accountNumber`, `transaction`. Sets status to `PENDING`.

#### Methods

| Method | Details |
|--------|---------|
| `requestId()` | Returns the ID. |
| `customerName()` | Returns customer name. |
| `accountNumber()` | Returns account number. |
| `transaction()` | Returns the `Transaction`. |
| `status()` | Returns the current `RequestStatus`. |
| `updateStatus(RequestStatus)` | Updates the status. |
| `toString()` | Includes `requestId`, `customerName`, `accountNumber`, and `status`. |

---

### Step 4 — Implement `Bank` (Abstract Class)

**File:** `src/main/java/za/co/wethinkcode/service/Bank.java`

`Bank` is the abstract base class that manages accounts and transaction requests.

#### Fields

| Field           | Type                      | Details |
|-----------------|---------------------------|---------|
| `bankName`      | `String`                  | Display name. Must be **private**. |
| `accounts`      | `Map<String, Account>`    | Maps account number to Account. Must be **private**. |
| `requestQueue`  | `List<TransactionRequest>`| Queue of all requests. Must be **private**. |
| `requestCounter`| `int`                     | Starts at 0; incremented per request. Must be **private**. |

#### Constructor

Accepts `bankName`. Initialises `accounts` as `new HashMap<>()`, `requestQueue` as `new ArrayList<>()`.

#### Concrete Methods

| Method | Details |
|--------|---------|
| `addAccount(Account)` | Adds the account to the map using its account number as key. |
| `getAccount(String)` | Returns the `Account` for the given number, or `null`. |
| `getAllAccounts()` | Returns an **unmodifiable** Map of accounts. |
| `submitRequest(String, String, Transaction)` | Creates a new `TransactionRequest` (`requestId = ++requestCounter`), adds to queue, returns it. Throws `IllegalArgumentException` if account number not found. |
| `processNextRequest()` | Finds first `PENDING` request, sets `IN_PROGRESS`, calls `processTransaction(request)`, sets `COMPLETED`, returns it. Returns `null` if none pending. |
| `requestQueue()` | Returns an **unmodifiable** list of the queue. |
| `bankName()` | Returns `bankName`. |

#### Abstract Method

```java
protected abstract void processTransaction(TransactionRequest request);
```

Subclasses must override this to provide bank-specific transaction processing logic.

---

### Step 5 — Implement `SavingsBank` & `InvestmentBank`

**Files:** `service/SavingsBank.java` and `service/InvestmentBank.java`

#### SavingsBank

| | Details |
|---|---|
| Extends | `Bank` |
| Constructor | Accepts `bankName`, passes to `super()`. |
| `processTransaction(request)` | Applies the transaction to the account and prints: `"[bankName] processing [description] for [customerName] on account [accountNumber] — standard savings rate applied."` |

#### InvestmentBank

| | Details |
|---|---|
| Extends | `Bank` |
| Constructor | Accepts `bankName`, passes to `super()`. |
| `processTransaction(request)` | Applies the transaction to the account and prints: `"[bankName] processing [description] for [customerName] on account [accountNumber] — investment portfolio updated."` |

> **Hint for applying the transaction:** Inside `processTransaction`, get the account via `getAccount(request.accountNumber())`, then call `account.addTransaction(request.transaction())`.

---

## UML Class Diagram

Produce a UML class diagram using draw.io showing all six classes with:
- All fields (access modifier, name, type)
- All methods (access modifier, name, parameters, return type)
- Inheritance arrows (extends)
- Association arrows (holds a reference to)

Export as `uml.pdf`.

---

## Long Question

Answer in `answers.txt`:

**"Based on the banking system you implemented, write a brief problem statement. Explain what problem the system solves, who would use it, and what it enables them to do that they could not do before."**

---

## Checklist Before Submitting

- [ ] All fields are `private`
- [ ] `transactions()` in `Account` returns a defensive copy
- [ ] `getAllAccounts()` returns unmodifiable map
- [ ] `requestQueue()` returns unmodifiable list
- [ ] `SavingsBank` and `InvestmentBank` both `extend Bank`
- [ ] Both subclass constructors call `super(bankName)`
- [ ] Both subclasses `@Override` `processTransaction`
- [ ] `mvn clean compile` passes with no errors
- [ ] All tests pass

*Good luck! You've got this. 💪*
