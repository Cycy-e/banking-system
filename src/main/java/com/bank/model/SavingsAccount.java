package com.bank.model;

/**
 * A Savings Account that:
 *  - Earns annual interest (default 4 %)
 *  - Requires a minimum balance to be maintained at all times
 *  - Does NOT allow overdrafts
 */
public class SavingsAccount extends BankAccount {

    private double minimumBalance;

    // ── Constructors ──────────────────────────────────────────────────────────

    /**
     * Full constructor.
     * Uses super(…) to invoke the parent's full constructor.
     */
    public SavingsAccount(String accountNumber, String ownerName,
                          double initialBalance, double interestRate,
                          double minimumBalance) {
        super(accountNumber, ownerName, initialBalance, interestRate, "SAVINGS");
        this.minimumBalance = minimumBalance;
    }

    /**
     * Convenience constructor — default 4 % rate, 5 000 RWF minimum balance.
     * Constructor chaining: this(…) calls the full constructor above.
     */
    public SavingsAccount(String accountNumber, String ownerName, double initialBalance) {
        this(accountNumber, ownerName, initialBalance, 0.04, 5_000.0);
    }

    // ── Overridden banking operations ─────────────────────────────────────────

    /**
     * Withdrawals are only allowed if the remaining balance stays at or above
     * the minimum balance requirement.
     */
    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) return false;

        double balanceAfterWithdrawal = balance - amount;
        if (balanceAfterWithdrawal < minimumBalance) {
            // Insufficient funds — would breach minimum balance
            return false;
        }

        balance -= amount;
        history.add(new Transaction(Transaction.WITHDRAWAL, amount, balance));
        return true;
    }

    /**
     * Overloaded withdraw — accepts an integer amount.
     */
    public boolean withdraw(int amount) {
        return withdraw((double) amount);
    }

    /**
     * Calculates simple annual interest and credits it to the account.
     * Interest = balance × interestRate
     */
    @Override
    public double calculateInterest() {
        double interest = balance * interestRate;
        balance += interest;
        history.add(new Transaction(Transaction.INTEREST, interest, balance,
                String.format("Annual interest at %.1f%%", interestRate * 100)));
        return interest;
    }

    // ── Account-specific summary ──────────────────────────────────────────────

    @Override
    public String getAccountSummary() {
        return super.getAccountSummary()
                + String.format(" | Min Bal: RWF %,.2f | Rate: %.1f%%",
                minimumBalance, interestRate * 100);
    }

    // ── Getters & setters ─────────────────────────────────────────────────────

    public double getMinimumBalance()             { return minimumBalance; }
    public void   setMinimumBalance(double min)   { this.minimumBalance = min; }

    /**
     * Returns the maximum amount that can be safely withdrawn right now.
     */
    public double getWithdrawableAmount() {
        return Math.max(0, balance - minimumBalance);
    }
}
