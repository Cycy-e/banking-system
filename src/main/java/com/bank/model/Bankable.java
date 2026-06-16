package com.bank.model;

/**
 * Interface defining the core banking operations that all account types must support.
 * This contract ensures consistent behavior across different account implementations.
 */
public interface Bankable {

    /**
     * Deposit a specified amount into the account.
     * @param amount the amount to deposit
     * @return true if the deposit was successful, false otherwise
     */
    boolean deposit(double amount);

    /**
     * Withdraw a specified amount from the account.
     * @param amount the amount to withdraw
     * @return true if the withdrawal was successful, false otherwise
     */
    boolean withdraw(double amount);

    /**
     * Retrieve the current balance of the account.
     * @return the current balance
     */
    double getBalance();

    /**
     * Calculate and apply interest to the account based on its type.
     * @return the interest amount added
     */
    double calculateInterest();

    /**
     * Get a brief summary of the account status.
     * @return account summary string
     */
    String getAccountSummary();
}
