package com.bank.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A custom singly linked list that stores Transaction objects.
 * New transactions are added at the head so the most recent entry
 * is always at position 0 (constant-time insertion).
 */
public class TransactionHistory {

    // ── Inner node class ─────────────────────────────────────────────────────

    private static class Node {
        Transaction data;
        Node        next;

        Node(Transaction data) {
            this.data = data;
            this.next = null;
        }
    }

    // ── Fields ────────────────────────────────────────────────────────────────

    private Node head;   // most recent transaction
    private int  size;

    // ── Constructor ───────────────────────────────────────────────────────────

    public TransactionHistory() {
        this.head = null;
        this.size = 0;
    }

    // ── Core linked-list operations ───────────────────────────────────────────

    /**
     * Adds a new transaction to the front of the list (O(1)).
     * @param transaction the transaction to record
     */
    public void add(Transaction transaction) {
        Node newNode = new Node(transaction);
        newNode.next = head;
        head = newNode;
        size++;
    }

    /**
     * Removes the most recently added transaction (the head node).
     * Useful for rolling back a bad entry.
     * @return the removed transaction, or null if the list is empty
     */
    public Transaction removeLatest() {
        if (head == null) return null;
        Transaction removed = head.data;
        head = head.next;
        size--;
        return removed;
    }

    /**
     * Searches for the first transaction matching the given type.
     * @param type transaction type to search for
     * @return the matching Transaction, or null if not found
     */
    public Transaction findFirst(String type) {
        Node current = head;
        while (current != null) {
            if (current.data.getType().equalsIgnoreCase(type)) {
                return current.data;
            }
            current = current.next;
        }
        return null;
    }

    /**
     * Returns the last N transactions as an ordered list (most recent first).
     * @param n number of transactions to retrieve; if n >= size, returns all
     * @return list of transactions
     */
    public List<Transaction> getLastN(int n) {
        List<Transaction> result = new ArrayList<>();
        Node current = head;
        int  count   = 0;
        while (current != null && count < n) {
            result.add(current.data);
            current = current.next;
            count++;
        }
        return result;
    }

    /**
     * Returns all transactions as a list (most recent first).
     */
    public List<Transaction> getAll() {
        return getLastN(size);
    }

    /**
     * Calculates the total amount deposited across all recorded transactions.
     */
    public double getTotalDeposits() {
        double total   = 0;
        Node   current = head;
        while (current != null) {
            if (Transaction.DEPOSIT.equals(current.data.getType())) {
                total += current.data.getAmount();
            }
            current = current.next;
        }
        return total;
    }

    /**
     * Calculates the total amount withdrawn across all recorded transactions.
     */
    public double getTotalWithdrawals() {
        double total   = 0;
        Node   current = head;
        while (current != null) {
            if (Transaction.WITHDRAWAL.equals(current.data.getType())) {
                total += current.data.getAmount();
            }
            current = current.next;
        }
        return total;
    }

    public int  getSize()    { return size; }
    public boolean isEmpty() { return size == 0; }

    @Override
    public String toString() {
        if (isEmpty()) return "No transactions recorded.";
        StringBuilder sb = new StringBuilder();
        for (Transaction t : getAll()) {
            sb.append(t).append("\n");
        }
        return sb.toString();
    }
}
