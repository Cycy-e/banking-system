package com.bank.model;

/**
 * A Current Account designed for frequent transactions.
 *  - Allows overdrafts up to a pre-set overdraft limit
 *  - Charges a monthly maintenance fee
 *  - Earns no interest by default (rate = 0 %)
 */
public class CurrentAccount extends BankAccount {

    private double overdraftLimit;
    private double maintenanceFee;

    // ── Constructors ──────────────────────────────────────────────────────────

    /**
     * Full constructor.
     */
    public CurrentAccount(String accountNumber, String ownerName,
                          double initialBalance, double overdraftLimit,
                          double maintenanceFee) {
        super(accountNumber, ownerName, initialBalance, 0.0, "CURRENT");
        this.overdraftLimit = overdraftLimit;
        this.maintenanceFee = maintenanceFee;
    }

    /**
     * Convenience constructor — 50 000 RWF overdraft, 2 000 RWF monthly fee.
     */
    public CurrentAccount(String accountNumber, String ownerName, double initialBalance) {
        this(accountNumber, ownerName, initialBalance, 50_000.0, 2_000.0);
    }

    // ── Overridden banking operations ─────────────────────────────────────────

    /**
     * Allows withdrawal into overdraft, but not beyond the overdraft limit.
     * Available funds = balance + overdraftLimit
     */
    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) return false;

        double availableFunds = balance + overdraftLimit;
        if (amount > availableFunds) {
            return false;   // would exceed overdraft limit
        }

        balance -= amount;
        history.add(new Transaction(Transaction.WITHDRAWAL, amount, balance));
        return true;
    }

    /**
     * Overloaded withdraw — integer version for convenience.
     */
    public boolean withdraw(int amount) {
        return withdraw((double) amount);
    }

    /**
     * Deducts the monthly maintenance fee from the account balance.
     * A FEE transaction is recorded even if it causes an overdraft.
     */
    public boolean chargeMaintenanceFee() {
        balance -= maintenanceFee;
        history.add(new Transaction(Transaction.FEE, maintenanceFee, balance,
                "Monthly maintenance fee"));
        return true;
    }

    /**
     * Current accounts do not earn interest; returns 0.
     */
    @Override
    public double calculateInterest() {
        return 0.0;   // no interest on current accounts
    }

    // ── Useful helpers ────────────────────────────────────────────────────────

    /** Returns true when the account is in overdraft (negative balance). */
    public boolean isInOverdraft() {
        return balance < 0;
    }

    /** How much of the overdraft facility is currently being used. */
    public double getOverdraftUsed() {
        return isInOverdraft() ? Math.abs(balance) : 0;
    }

    // ── Summary ───────────────────────────────────────────────────────────────

    @Override
    public String getAccountSummary() {
        String overdraftStatus = isInOverdraft()
                ? String.format(" [OVERDRAFT: RWF %.2f]", getOverdraftUsed())
                : "";
        return super.getAccountSummary()
                + String.format(" | OD Limit: RWF %,.2f | Fee: RWF %.2f%s",
                overdraftLimit, maintenanceFee, overdraftStatus);
    }

    // ── Getters & setters ─────────────────────────────────────────────────────

    public double getOverdraftLimit()               { return overdraftLimit; }
    public void   setOverdraftLimit(double limit)   { this.overdraftLimit = limit; }
    public double getMaintenanceFee()               { return maintenanceFee; }
    public void   setMaintenanceFee(double fee)     { this.maintenanceFee = fee; }
}
