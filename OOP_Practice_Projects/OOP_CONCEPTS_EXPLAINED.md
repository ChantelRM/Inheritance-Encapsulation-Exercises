# ☕ OOP Concepts Explained — Coffee Machine Assessment

---

## 1. The `service` Package — What Is It and Why Does It Exist?

In Java projects, we split code into **packages** (folders) based on *responsibility*:

```
model/          ← Plain data objects (Ingredient, Recipe, Order)
service/        ← Business logic — things that DO something
```

The `service` package holds the "brains" of the application. It contains:

| Class            | Responsibility |
|------------------|----------------|
| `CoffeeMachine`  | Abstract base — manages recipes, orders, queue processing |
| `EspressoMachine`| Concrete subclass — knows HOW to brew espresso |
| `DripMachine`    | Concrete subclass — knows HOW to brew drip coffee |

Think of `model` classes as **nouns** (things) and `service` classes as **verbs** (actors that do work).

---

## 2. Encapsulation — The "Private + Getter/Setter" Pattern

**Encapsulation** means hiding the internal data of a class and only exposing it through controlled methods.

### Why do we make fields `private`?

```java
// BAD — no encapsulation
public class Ingredient {
    public String name;       // anyone can change this freely
    public double quantity;   // nothing stops quantity = -999
}

// Somewhere else in the code...
ingredient.quantity = -500;  // nobody stops this! your app breaks silently
```

```java
// GOOD — encapsulated
public class Ingredient {
    private String name;       // only this class can touch it directly
    private double quantity;

    public void updateQuantity(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative!");
        }
        this.quantity = amount;   // guard is enforced here
    }
}
```

**Key rule:** `private` fields + `public` methods = encapsulation.

### Encapsulation in `Recipe` — Defensive Copies

This is the trickiest part of the assessment:

```java
public class Recipe {
    private List<Ingredient> ingredients;

    // Constructor — store a COPY, not the original reference
    public Recipe(String name, List<Ingredient> ingredients) {
        this.name = name;
        this.ingredients = new ArrayList<>(ingredients); // ← defensive copy
    }

    // Getter — return a COPY, not your internal list
    public List<Ingredient> ingredients() {
        return new ArrayList<>(this.ingredients); // ← defensive copy
    }
}
```

**Why?** If you return `this.ingredients` directly:
```java
List<Ingredient> list = recipe.ingredients();
list.clear();  // This would DESTROY the recipe's internal data!
```
Returning a copy means callers can do whatever they want — it won't affect your object.

### Encapsulation in `CoffeeMachine` — Unmodifiable Collections

```java
public Map<String, Recipe> getAllRecipes() {
    return Collections.unmodifiableMap(recipes); // caller can READ but not modify
}

public List<Order> orderQueue() {
    return Collections.unmodifiableList(orderQueue); // same idea
}
```
The tests literally call `.put()` and `.clear()` and expect an `UnsupportedOperationException` — that's how the marker checks you did this correctly.

---

## 3. Inheritance — Extend and Specialise

**Inheritance** lets a child class reuse code from a parent class and add/override specific behaviour.

### The Abstract Parent: `CoffeeMachine`

```java
public abstract class CoffeeMachine {

    private String machineName;
    private Map<String, Recipe> recipes;
    private List<Order> orderQueue;
    private int orderCounter;

    public CoffeeMachine(String machineName) {
        this.machineName = machineName;
        this.recipes = new HashMap<>();
        this.orderQueue = new ArrayList<>();
        this.orderCounter = 0;
    }

    // All the shared logic lives HERE — subclasses get this for free
    public void addRecipe(Recipe recipe) { ... }
    public Order placeOrder(String customer, String recipeName) { ... }
    public Order processNextOrder() { ... }

    // THIS is what subclasses MUST implement — the one thing that differs
    protected abstract void brew(Order order);
}
```

`abstract` means:
- You **cannot** create a `new CoffeeMachine(...)` directly
- Any class that extends it **must** implement `brew()`
- All other methods are inherited automatically

### The Concrete Children

```java
public class EspressoMachine extends CoffeeMachine {

    public EspressoMachine(String machineName) {
        super(machineName);  // ← calls CoffeeMachine's constructor
    }

    @Override
    protected void brew(Order order) {
        System.out.println(getMachineName() + " brewing " +
            order.recipe().name() + " for " + order.customerName() +
            " using high-pressure espresso extraction.");
    }
}
```

```java
public class DripMachine extends CoffeeMachine {

    public DripMachine(String machineName) {
        super(machineName);  // ← calls CoffeeMachine's constructor
    }

    @Override
    protected void brew(Order order) {
        System.out.println(getMachineName() + " brewing " +
            order.recipe().name() + " for " + order.customerName() +
            " using slow drip-filter method.");
    }
}
```

---

## 4. The `super` Keyword — Your Most Important Tool

This is what tripped you up. Let's nail it completely.

### `super()` in the Constructor

When a child class has a constructor, you **must** call the parent's constructor first using `super(...)`.

```java
// Parent
public class CoffeeMachine {
    private String machineName;

    public CoffeeMachine(String machineName) {
        this.machineName = machineName;   // parent initialises its own field
    }
}

// Child
public class DripMachine extends CoffeeMachine {

    public DripMachine(String machineName) {
        super(machineName);  // ← MUST be first line! Hands the value to the parent.
        // Now CoffeeMachine's constructor runs and sets machineName
        // DripMachine doesn't need to declare machineName — it's inherited
    }
}
```

**Rules about `super()`:**
1. It must be the **first statement** in a constructor
2. If the parent has NO no-arg constructor, you MUST call `super(...)` with the right arguments
3. Without it, Java tries to call `super()` (no-args) automatically — and crashes if that doesn't exist

### `super.method()` — Calling a Parent's Method

```java
public class DripMachine extends CoffeeMachine {

    @Override
    protected void brew(Order order) {
        // If you wanted to call the parent version first:
        // super.brew(order);  ← only works if parent brew() isn't abstract

        // Usually for brew() you just provide your own implementation:
        System.out.println("Drip brewing...");
    }
}
```

### Mental Model — Think of It Like a Form

`super(machineName)` is like saying: *"Hey parent, here's the info you need to fill out your part of the form. I'll handle the rest on my own."*

```
DripMachine constructor called with "My Drip Machine"
    └─> super("My Drip Machine")
            └─> CoffeeMachine sets: machineName = "My Drip Machine"
                                    recipes = new HashMap<>()
                                    orderQueue = new ArrayList<>()
    └─> Back in DripMachine: nothing else to set, construction done!
```

---

## 5. How `processNextOrder()` Works — The Full Flow

This method is where everything connects:

```java
public Order processNextOrder() {
    // Find the first PENDING order
    for (Order order : orderQueue) {
        if (order.status() == OrderStatus.PENDING) {
            order.updateStatus(OrderStatus.IN_PROGRESS);
            brew(order);              // ← calls the subclass's brew() method!
            order.updateStatus(OrderStatus.COMPLETED);
            return order;
        }
    }
    return null;  // no pending orders
}
```

This is the power of inheritance + abstract methods. `CoffeeMachine` doesn't know *how* to brew — it just knows *when* to brew. The child decides the *how*.

---

## 6. Quick Reference Card

```
ENCAPSULATION
  private fields         — hide the data
  public getters         — controlled read access
  public setters         — controlled write access (with validation!)
  defensive copies       — new ArrayList<>(list) in constructor AND getter
  unmodifiable wrappers  — Collections.unmodifiableList/Map for external access

INHERITANCE
  extends                — child inherits from parent
  abstract class         — cannot be instantiated; may have abstract methods
  abstract void method() — child MUST implement this; parent has no body
  @Override              — signals you are replacing the parent's method

SUPER
  super(args)            — call parent constructor; MUST be first line
  super.method()         — call parent's version of an overridden method
```

---

## 7. Common Mistakes to Avoid

| Mistake | Fix |
|--------|-----|
| `public class DripMachine {` — missing `extends CoffeeMachine` | Add `extends CoffeeMachine` |
| Constructor without `super(machineName)` | Add `super(machineName);` as first line |
| Forgetting `@Override` on `brew()` | Add `@Override` annotation |
| Returning `this.ingredients` directly | Return `new ArrayList<>(this.ingredients)` |
| Returning the internal map directly from `getAllRecipes()` | Return `Collections.unmodifiableMap(recipes)` |
| Making fields package-private instead of `private` | Explicitly write `private` on every field |
| Using `customer()` vs `customerName()` | Check what the tests call — match exactly |
