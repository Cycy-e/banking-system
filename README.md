# KigaliBank – Account Management System

A JavaFX-based banking application demonstrating core OOP principles in Java.

---

## Project Structure

```
src/main/java/com/bank/
├── model/
│   ├── Bankable.java            ← Interface: deposit, withdraw, balance, interest
│   ├── BankAccount.java         ← Abstract base class (inheritance root)
│   ├── SavingsAccount.java      ← Extends BankAccount; min balance enforced
│   ├── CurrentAccount.java      ← Extends BankAccount; overdraft allowed
│   ├── FixedDepositAccount.java ← Extends BankAccount; locked until maturity
│   ├── Transaction.java         ← Single transaction record (linked list node)
│   └── TransactionHistory.java  ← Custom singly linked list of Transactions
├── service/
│   └── AccountService.java      ← Business logic; polymorphic account registry
└── ui/
    ├── BankingApp.java          ← JavaFX Application entry point
    ├── DashboardController.java ← Main UI: account list, operations, history
    ├── CreateAccountDialog.java ← Modal dialog for new account creation
    └── TransactionRow.java      ← JavaFX TableView data adapter
```

---

## OOP Concepts Demonstrated

| Concept | Where |
|---|---|
| **Interface** | `Bankable` — declares deposit, withdraw, getBalance, calculateInterest |
| **Abstract class** | `BankAccount` — shared state; abstract withdraw() and calculateInterest() |
| **Inheritance** | `SavingsAccount`, `CurrentAccount`, `FixedDepositAccount` extend `BankAccount` |
| **Method overriding** | Each subclass overrides `withdraw()` and `calculateInterest()` with unique rules |
| **Method overloading** | `deposit(double)`, `deposit(int)`, `deposit(double, String)` in `BankAccount` |
| **Polymorphism** | `AccountService` stores all accounts as `BankAccount` references; calls dispatch at runtime |
| **Constructor chaining** | Convenience constructors use `this(…)` to delegate to full constructors; subclasses use `super(…)` |
| **`this` keyword** | Used in constructors to distinguish parameters from instance fields |
| **`super` keyword** | Subclass constructors call `super(…)` to initialise base class fields |
| **Linked list** | `TransactionHistory` is a hand-written singly linked list with add, remove, search, and getLastN |

---

## How to Run

### Requirements
- JDK 17 or later
- Maven 3.8+
- JavaFX 17 (included via Maven dependency)

### Steps

```bash
cd banking-system
mvn clean javafx:run
```

Or build a JAR and run it:

```bash
mvn clean package
java --module-path <path-to-javafx-sdk>/lib \
     --add-modules javafx.controls,javafx.fxml \
     -jar target/banking-system-1.0-SNAPSHOT.jar
```

---

## Features

- **Create accounts** — Savings, Current, or Fixed Deposit via a dialog
- **Deposit & Withdraw** — enforces account-specific rules (min balance, overdraft, maturity lock)
- **Apply Interest** — credits savings or fixed deposit interest to the balance
- **Charge Fee** — deducts monthly maintenance fee from current accounts
- **Transaction History** — view the last N transactions in a colour-coded table
- **Real-time balance** — balance updates instantly after every operation
- **Demo data** — three pre-loaded accounts on startup so the app is not empty

---

## Account Rules Summary

| Account | Can Overdraft | Min Balance | Interest | Withdrawal Lock |
|---|---|---|---|---|
| Savings | No | RWF 5,000 | 4% p.a. | None |
| Current | Yes (up to limit) | None | None | None |
| Fixed Deposit | No | None | 8% p.a. | Until maturity date |
