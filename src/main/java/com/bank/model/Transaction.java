package com.bank.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single banking transaction (deposit, withdrawal, or interest).
 * Used as nodes in the TransactionHistory linked list.
 */
public class Transaction {

    // Transaction type constants
    public static final String DEPOSIT    = "DEPOSIT";
    public static final String WITHDRAWAL = "WITHDRAWAL";
    public static final String INTEREST   = "INTEREST";
    public static final String FEE        = "FEE";

    private final String        type;
    private final double        amount;
    private final double        balanceAfter;
    private final LocalDateTime timestamp;
    private final String        description;

    /**
     * Primary constructor — creates a transaction with all details.
     * @param type         transaction type (DEPOSIT, WITHDRAWAL, etc.)
     * @param amount       the transaction amount
     * @param balanceAfter account balance after this transaction
     * @param description  optional note describing the transaction
     */
    public Transaction(String type, double amount, double balanceAfter, String description) {
        this.type         = type;
        this.amount       = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp    = LocalDateTime.now();
        this.description  = description;
    }

    /**
     * Overloaded constructor — creates a transaction without a custom description.
     * Calls the primary constructor using constructor chaining (this).
     */
    public Transaction(String type, double amount, double balanceAfter) {
        this(type, amount, balanceAfter, type.charAt(0) + type.substring(1).toLowerCase());
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getType()         { return type; }
    public double getAmount()       { return amount; }
    public double getBalanceAfter() { return balanceAfter; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getDescription()  { return description; }

    /**
     * Returns a formatted timestamp string for UI display.
     */
    public String getFormattedTimestamp() {
        return timestamp.format(DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm:ss"));
    }

    @Override
    public String toString() {
        return String.format("[%s] %-12s RWF %10.2f  | Balance: RWF %.2f",
                getFormattedTimestamp(), type, amount, balanceAfter);
    }
}
