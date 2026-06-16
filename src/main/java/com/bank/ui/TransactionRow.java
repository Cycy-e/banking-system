package com.bank.ui;

import com.bank.model.Transaction;
import javafx.beans.property.SimpleStringProperty;

/**
 * Simple data holder that wraps a Transaction for display in a JavaFX TableView.
 * Uses JavaFX StringProperty so the table can observe changes.
 */
public class TransactionRow {

    private final SimpleStringProperty timestamp;
    private final SimpleStringProperty type;
    private final SimpleStringProperty description;
    private final SimpleStringProperty amount;
    private final SimpleStringProperty balanceAfter;

    public TransactionRow(Transaction t) {
        this.timestamp   = new SimpleStringProperty(t.getFormattedTimestamp());
        this.type        = new SimpleStringProperty(t.getType());
        this.description = new SimpleStringProperty(t.getDescription());
        this.amount      = new SimpleStringProperty(String.format("%,.2f", t.getAmount()));
        this.balanceAfter= new SimpleStringProperty(String.format("%,.2f", t.getBalanceAfter()));
    }

    // ── Property accessors (required by PropertyValueFactory) ─────────────────

    public String getTimestamp()    { return timestamp.get(); }
    public String getType()         { return type.get(); }
    public String getDescription()  { return description.get(); }
    public String getAmount()       { return amount.get(); }
    public String getBalanceAfter() { return balanceAfter.get(); }
}
