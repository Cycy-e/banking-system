package com.bank.model;

import java.util.List;

/**
 * Abstract base class for all bank account types.
 *
 * Implements the Bankable interface and provides shared state and behaviour
 * (account number, owner name, balance, transaction history) that every
 * concrete account type inherits.  Subclasses override the abstract methods
 * to express their specific business rules.
 */
public abstract class BankAccount implements Bankable {

    // ── Shared fields ─────────────────────────────────────────────────────────

    protected String             accountNumber;
    protected String             ownerName;
    protected double             balance;
    protected double             interestRate;   // annual %, e.g. 0.05 = 5%
    protected TransactionHistory history;
    protected String             accountType;

    // ── Constructor chaining ──────────────────────────────────────────────────

    /**
     * Full constructor — initialises every shared field.
     * All other constructors chain to this one via this(…).
     */
    public BankAccount(String accountNumber, String ownerName,
                       double initialBalance, double interestRate,
                       String accountType) {
        this.accountNumber = accountNumber;
        this.ownerName     = ownerName;
        this.balance       = initialBalance;
        this.interestRate  = interestRate;
        this.accountType   = accountType;
        this.history       = new TransactionHistory();

        // Record the opening balance as the first transaction
        if (initialBalance > 0) {
            history.add(new Transaction(Transaction.DEPOSIT, initialBalance,
                    initialBalance, "Account opening deposit"));
        }
    }

    /**
     * Convenience constructor — uses a default interest rate of 0%.
     * Demonstrates constructor chaining with this(…).
     */
    public BankAccount(String accountNumber, String ownerName,
                       double initialBalance, String accountType) {
        this(accountNumber, ownerName, initialBalance, 0.0, accountType);
    }

    // ── Concrete shared behaviour ─────────────────────────────────────────────

    /**
     * Standard deposit logic shared by all account types.
     * Subclasses may override if they need different deposit rules.
     */
    @Override
    public boolean deposit(double amount) {
        if (amount <= 0) return false;
        balance += amount;
        history.add(new Transaction(Transaction.DEPOSIT, amount, balance));
        return true;
    }

    /**
     * Overloaded deposit — accepts an integer (e.g. whole-number amounts).
     * Delegates to the double version to avoid code duplication.
     */
    public boolean deposit(int amount) {
        return deposit((double) amount);
    }

    /**
     * Overloaded deposit — accepts an amount and a memo note.
     */
    public boolean deposit(double amount, String description) {
        if (amount <= 0) return false;
        balance += amount;
        history.add(new Transaction(Transaction.DEPOSIT, amount, balance, description));
        return true;
    }

    // ── Abstract methods — subclasses must implement ──────────────────────────

    /**
     * Withdrawal logic differs per account type (min balance, overdraft, lock).
     */
    @Override
    public abstract boolean withdraw(double amount);

    /**
     * Interest calculation formula differs per account type.
     */
    @Override
    public abstract double calculateInterest();

    // ── Bankable defaults ─────────────────────────────────────────────────────

    @Override
    public double getBalance() { return balance; }

    @Override
    public String getAccountSummary() {
        return String.format("%-16s | %s | %-20s | RWF %,.2f",
                accountType, accountNumber, ownerName, balance);
    }

    // ── History helpers ───────────────────────────────────────────────────────

    public List<Transaction>   getTransactionHistory()     { return history.getAll(); }
    public List<Transaction>   getLastNTransactions(int n) { return history.getLastN(n); }
    public TransactionHistory  getRawHistory()             { return history; }

    // ── Getters & setters ─────────────────────────────────────────────────────

    public String getAccountNumber() { return accountNumber; }
    public String getOwnerName()     { return ownerName; }
    public double getInterestRate()  { return interestRate; }
    public String getAccountType()   { return accountType; }

    public void setOwnerName(String ownerName)     { this.ownerName = ownerName; }
    public void setInterestRate(double rate)       { this.interestRate = rate; }

    @Override
    public String toString() {
        return getAccountSummary();
    }
}
