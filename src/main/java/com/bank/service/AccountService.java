package com.bank.service;

import com.bank.model.*;

import java.time.LocalDate;
import java.util.*;

/**
 * Service layer — manages a collection of BankAccount objects and exposes
 * high-level banking operations to the UI layer.
 *
 * Uses polymorphism: all accounts are stored as BankAccount references,
 * and operations like deposit/withdraw delegate to the correct subclass
 * via method overriding at runtime.
 */
public class AccountService {

    // ── Account registry ──────────────────────────────────────────────────────

    // Key: accountNumber  →  Value: BankAccount (polymorphic reference)
    private final Map<String, BankAccount> accounts = new LinkedHashMap<>();
    private       int                      nextId   = 1001;

    // ── Account creation ──────────────────────────────────────────────────────

    /**
     * Creates a new Savings Account and registers it.
     * @return the newly created account
     */
    public SavingsAccount createSavingsAccount(String ownerName, double initialBalance) {
        String         number  = generateAccountNumber("SAV");
        SavingsAccount account = new SavingsAccount(number, ownerName, initialBalance);
        accounts.put(number, account);
        return account;
    }

    /**
     * Creates a new Current Account.
     */
    public CurrentAccount createCurrentAccount(String ownerName, double initialBalance) {
        String         number  = generateAccountNumber("CUR");
        CurrentAccount account = new CurrentAccount(number, ownerName, initialBalance);
        accounts.put(number, account);
        return account;
    }

    /**
     * Creates a new Fixed Deposit Account.
     * @param termMonths how long the deposit is locked (in months)
     */
    public FixedDepositAccount createFixedDepositAccount(String ownerName,
                                                          double depositAmount,
                                                          int termMonths) {
        String               number     = generateAccountNumber("FXD");
        LocalDate            maturity   = LocalDate.now().plusMonths(termMonths);
        FixedDepositAccount  account    = new FixedDepositAccount(
                number, ownerName, depositAmount, 0.08, maturity);
        accounts.put(number, account);
        return account;
    }

    // ── Operations ────────────────────────────────────────────────────────────

    /**
     * Deposits into an account identified by account number.
     * Returns true on success, false if account not found or deposit fails.
     */
    public boolean deposit(String accountNumber, double amount) {
        BankAccount account = accounts.get(accountNumber);
        if (account == null) return false;
        return account.deposit(amount);   // polymorphic dispatch
    }

    /**
     * Overloaded deposit — accepts an integer amount.
     */
    public boolean deposit(String accountNumber, int amount) {
        return deposit(accountNumber, (double) amount);
    }

    /**
     * Withdraws from an account identified by account number.
     */
    public boolean withdraw(String accountNumber, double amount) {
        BankAccount account = accounts.get(accountNumber);
        if (account == null) return false;
        return account.withdraw(amount);  // polymorphic dispatch
    }

    /**
     * Applies interest to an account.
     * @return the interest credited, or -1 if account not found
     */
    public double applyInterest(String accountNumber) {
        BankAccount account = accounts.get(accountNumber);
        if (account == null) return -1;
        return account.calculateInterest();
    }

    /**
     * Charges the monthly fee on a CurrentAccount.
     * @return true if the fee was applied
     */
    public boolean chargeMonthlyFee(String accountNumber) {
        BankAccount account = accounts.get(accountNumber);
        if (account instanceof CurrentAccount ca) {
            return ca.chargeMaintenanceFee();
        }
        return false;
    }

    // ── Enquiries ─────────────────────────────────────────────────────────────

    /**
     * Looks up an account by its number.
     */
    public BankAccount getAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    /**
     * Returns all accounts as an unmodifiable list (polymorphic collection).
     */
    public List<BankAccount> getAllAccounts() {
        return Collections.unmodifiableList(new ArrayList<>(accounts.values()));
    }

    /**
     * Returns all accounts belonging to a given owner name (case-insensitive).
     */
    public List<BankAccount> getAccountsByOwner(String ownerName) {
        List<BankAccount> result = new ArrayList<>();
        for (BankAccount a : accounts.values()) {
            if (a.getOwnerName().equalsIgnoreCase(ownerName)) {
                result.add(a);
            }
        }
        return result;
    }

    /**
     * Total balance across all accounts — demonstrates iterating a
     * polymorphic collection and calling getBalance() on each.
     */
    public double getTotalAssetsUnderManagement() {
        return accounts.values().stream()
                .mapToDouble(BankAccount::getBalance)
                .sum();
    }

    // ── Utility ───────────────────────────────────────────────────────────────

    private String generateAccountNumber(String prefix) {
        return prefix + "-" + (nextId++);
    }

    public boolean accountExists(String accountNumber) {
        return accounts.containsKey(accountNumber);
    }
}
