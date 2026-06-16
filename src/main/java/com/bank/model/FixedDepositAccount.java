package com.bank.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * A Fixed Deposit Account.
 *  - Deposit is locked until the maturity date
 *  - Earns a higher interest rate than savings (default 8 %)
 *  - Withdrawals are blocked before maturity
 *  - On maturity, the full amount plus accrued interest can be withdrawn
 */
public class FixedDepositAccount extends BankAccount {

    private final LocalDate maturityDate;
    private final double    principalAmount;   // original deposit — never changes
    private boolean         matured;

    // ── Constructors ──────────────────────────────────────────────────────────

    /**
     * Full constructor.
     */
    public FixedDepositAccount(String accountNumber, String ownerName,
                               double depositAmount, double interestRate,
                               LocalDate maturityDate) {
        super(accountNumber, ownerName, depositAmount, interestRate, "FIXED DEPOSIT");
        this.principalAmount = depositAmount;
        this.maturityDate    = maturityDate;
        this.matured         = LocalDate.now().isAfter(maturityDate)
                            || LocalDate.now().isEqual(maturityDate);
    }

    /**
     * Convenience constructor — 8 % interest, 1-year term starting today.
     */
    public FixedDepositAccount(String accountNumber, String ownerName, double depositAmount) {
        this(accountNumber, ownerName, depositAmount, 0.08,
                LocalDate.now().plusYears(1));
    }

    // ── Overridden banking operations ─────────────────────────────────────────

    /**
     * Fixed deposits cannot receive top-up deposits after creation.
     */
    @Override
    public boolean deposit(double amount) {
        // Fixed deposits are locked — no additional deposits allowed
        return false;
    }

    /**
     * Withdrawals are only permitted on or after the maturity date.
     */
    @Override
    public boolean withdraw(double amount) {
        if (!isMatured()) {
            // Account has not matured yet
            return false;
        }
        if (amount > balance) {
            return false;   // cannot withdraw more than available balance
        }

        balance -= amount;
        history.add(new Transaction(Transaction.WITHDRAWAL, amount, balance,
                "Post-maturity withdrawal"));
        return true;
    }

    /**
     * Calculates interest based on the number of days elapsed since the
     * account was opened, using simple interest: P × r × (days / 365).
     * Interest is credited to the balance and recorded as a transaction.
     */
    @Override
    public double calculateInterest() {
        // Days from account creation until today (or maturity, whichever is sooner)
        LocalDate today         = LocalDate.now();
        LocalDate effectiveDate = today.isAfter(maturityDate) ? maturityDate : today;
        long daysElapsed        = ChronoUnit.DAYS.between(
                maturityDate.minusYears(1),   // approximate opening date
                effectiveDate);

        double interest = principalAmount * interestRate * (daysElapsed / 365.0);
        balance = principalAmount + interest;   // recalculate from principal
        history.add(new Transaction(Transaction.INTEREST, interest, balance,
                 String.format("Interest for %d days at %.1f%%",
                        daysElapsed, interestRate * 100)));
        return interest;
    }

    /**
     * Refreshes the maturity flag based on today's date.
     */
    public boolean isMatured() {
        matured = !LocalDate.now().isBefore(maturityDate);
        return matured;
    }

    /** Days remaining until maturity (0 if already matured). */
    public long daysUntilMaturity() {
        if (isMatured()) return 0;
        return ChronoUnit.DAYS.between(LocalDate.now(), maturityDate);
    }

    // ── Summary ───────────────────────────────────────────────────────────────

    @Override
    public String getAccountSummary() {
        String status = isMatured() ? "MATURED" : daysUntilMaturity() + " days left";
        return super.getAccountSummary()
                + String.format(" | Matures: %s | Rate: %.1f%% | Status: %s",
                maturityDate, interestRate * 100, status);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public LocalDate getMaturityDate()    { return maturityDate; }
    public double    getPrincipalAmount() { return principalAmount; }
}
