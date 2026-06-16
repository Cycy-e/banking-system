package com.bank.ui;

import com.bank.model.*;
import com.bank.service.AccountService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

import java.util.List;

/**
 * Builds and manages the main dashboard UI.
 * Wires up all sub-panels: account list, operations panel, transaction viewer.
 */
public class DashboardController {

    private final AccountService service;
    private final BorderPane     root;

    // ── References to sub-components ─────────────────────────────────────────
    private ListView<BankAccount>           accountListView;
    private Label                           balanceLabel;
    private Label                           accountInfoLabel;
    private TableView<TransactionRow>       txTable;
    private ObservableList<TransactionRow>  txData;
    private Label                           statusBar;

    // ── Constructor ───────────────────────────────────────────────────────────

    public DashboardController(AccountService service) {
        this.service = service;
        this.root    = new BorderPane();
        build();
    }

    public Node getRoot() { return root; }

    // ── Layout assembly ───────────────────────────────────────────────────────

    private void build() {
        root.setTop(buildHeader());
        root.setLeft(buildAccountPanel());
        root.setCenter(buildMainPanel());
        root.setBottom(buildStatusBar());
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private Node buildHeader() {
        HBox header = new HBox();
        header.getStyleClass().add("header");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 24, 14, 24));

        Label logo = new Label("🏦 KigaliBank");
        logo.getStyleClass().add("header-logo");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label tagline = new Label("Account Management System");
        tagline.getStyleClass().add("header-tagline");

        header.getChildren().addAll(logo, spacer, tagline);
        return header;
    }

    // ── Left panel — account list ─────────────────────────────────────────────

    private Node buildAccountPanel() {
        VBox panel = new VBox(10);
        panel.getStyleClass().add("sidebar");
        panel.setPadding(new Insets(16));
        panel.setPrefWidth(260);

        Label title = new Label("ACCOUNTS");
        title.getStyleClass().add("section-title");

        accountListView = new ListView<>();
        accountListView.getStyleClass().add("account-list");
        accountListView.setPrefHeight(380);
        refreshAccountList();

        // Custom cell factory showing account type + owner name
        accountListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(BankAccount account, boolean empty) {
                super.updateItem(account, empty);
                if (empty || account == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    VBox cell = new VBox(2);
                    Label name = new Label(account.getOwnerName());
                    name.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
                    Label info = new Label(account.getAccountType()
                            + " · " + account.getAccountNumber());
                    info.setStyle("-fx-font-size: 11px; -fx-text-fill: #888;");
                    Label bal = new Label(String.format("RWF %,.0f", account.getBalance()));
                    bal.setStyle(account.getBalance() < 0
                            ? "-fx-text-fill: #e74c3c; -fx-font-size: 12px;"
                            : "-fx-text-fill: #27ae60; -fx-font-size: 12px;");
                    cell.getChildren().addAll(name, info, bal);
                    setGraphic(cell);
                    setText(null);
                }
            }
        });

        // When an account is selected, update the detail panel
        accountListView.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, selected) -> onAccountSelected(selected));

        // New account button
        Button btnNew = new Button("+ New Account");
        btnNew.getStyleClass().add("btn-primary");
        btnNew.setMaxWidth(Double.MAX_VALUE);
        btnNew.setOnAction(e -> new CreateAccountDialog(service, this::onAccountCreated)
                .show());

        panel.getChildren().addAll(title, accountListView, btnNew);
        return panel;
    }

    // ── Centre panel ─────────────────────────────────────────────────────────

    private Node buildMainPanel() {
        VBox panel = new VBox(16);
        panel.setPadding(new Insets(16));

        // Account info strip
        accountInfoLabel = new Label("Select an account to get started");
        accountInfoLabel.getStyleClass().add("account-info-label");
        accountInfoLabel.setWrapText(true);

        balanceLabel = new Label("");
        balanceLabel.getStyleClass().add("balance-label");

        HBox infoRow = new HBox(20, accountInfoLabel, new Region(), balanceLabel);
        HBox.setHgrow(infoRow.getChildren().get(1), Priority.ALWAYS);
        infoRow.setAlignment(Pos.CENTER_LEFT);
        infoRow.getStyleClass().add("info-strip");
        infoRow.setPadding(new Insets(12, 16, 12, 16));

        // Operations panel
        Node ops = buildOperationsPanel();

        // Transaction history table
        Node txPanel = buildTransactionPanel();

        panel.getChildren().addAll(infoRow, ops, txPanel);
        VBox.setVgrow(txPanel, Priority.ALWAYS);
        return panel;
    }

    // ── Operations panel ──────────────────────────────────────────────────────

    private Node buildOperationsPanel() {
        HBox ops = new HBox(12);
        ops.setAlignment(Pos.CENTER_LEFT);

        TextField amountField = new TextField();
        amountField.setPromptText("Amount (RWF)");
        amountField.setPrefWidth(160);
        amountField.getStyleClass().add("amount-field");

        Button btnDeposit = new Button("Deposit");
        btnDeposit.getStyleClass().addAll("btn-primary", "btn-deposit");

        Button btnWithdraw = new Button("Withdraw");
        btnWithdraw.getStyleClass().addAll("btn-primary", "btn-withdraw");

        Button btnInterest = new Button("Apply Interest");
        btnInterest.getStyleClass().add("btn-secondary");

        Button btnFee = new Button("Charge Fee");
        btnFee.getStyleClass().add("btn-secondary");

        // ── Event handlers ─────────────────────────────────────────────────

        btnDeposit.setOnAction(e -> {
            BankAccount selected = getSelectedAccount();
            if (selected == null) { showStatus("No account selected.", true); return; }
            double amount = parseAmount(amountField.getText());
            if (amount <= 0) { showStatus("Enter a valid amount.", true); return; }

            boolean ok = service.deposit(selected.getAccountNumber(), amount);
            if (ok) {
                showStatus(String.format("Deposited RWF %,.0f to %s",
                        amount, selected.getOwnerName()), false);
                amountField.clear();
                refreshAll(selected.getAccountNumber());
            } else {
                showStatus("Deposit failed — fixed deposits cannot receive top-ups.", true);
            }
        });

        btnWithdraw.setOnAction(e -> {
            BankAccount selected = getSelectedAccount();
            if (selected == null) { showStatus("No account selected.", true); return; }
            double amount = parseAmount(amountField.getText());
            if (amount <= 0) { showStatus("Enter a valid amount.", true); return; }

            boolean ok = service.withdraw(selected.getAccountNumber(), amount);
            if (ok) {
                showStatus(String.format("Withdrew RWF %,.0f from %s",
                        amount, selected.getOwnerName()), false);
                amountField.clear();
                refreshAll(selected.getAccountNumber());
            } else {
                showStatus("Withdrawal failed — check minimum balance, overdraft limit, or maturity.", true);
            }
        });

        btnInterest.setOnAction(e -> {
            BankAccount selected = getSelectedAccount();
            if (selected == null) { showStatus("No account selected.", true); return; }
            double interest = service.applyInterest(selected.getAccountNumber());
            if (interest >= 0) {
                showStatus(String.format("Interest of RWF %,.2f credited.", interest), false);
                refreshAll(selected.getAccountNumber());
            } else {
                showStatus("Interest not applicable for this account type.", true);
            }
        });

        btnFee.setOnAction(e -> {
            BankAccount selected = getSelectedAccount();
            if (selected == null) { showStatus("No account selected.", true); return; }
            boolean ok = service.chargeMonthlyFee(selected.getAccountNumber());
            if (ok) {
                showStatus("Monthly maintenance fee charged.", false);
                refreshAll(selected.getAccountNumber());
            } else {
                showStatus("Fee only applies to Current Accounts.", true);
            }
        });

        ops.getChildren().addAll(
                new Label("Amount:"), amountField,
                btnDeposit, btnWithdraw, btnInterest, btnFee);
        ops.getStyleClass().add("ops-bar");
        ops.setPadding(new Insets(10, 16, 10, 16));
        return ops;
    }

    // ── Transaction history table ─────────────────────────────────────────────

    private Node buildTransactionPanel() {
        VBox panel = new VBox(8);

        HBox titleRow = new HBox(10);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("TRANSACTION HISTORY");
        title.getStyleClass().add("section-title");

        Spinner<Integer> nSpinner = new Spinner<>(1, 100, 10);
        nSpinner.setPrefWidth(80);
        nSpinner.setEditable(true);
        Label nLabel = new Label("Show last:");

        Button btnRefresh = new Button("↻ Refresh");
        btnRefresh.getStyleClass().add("btn-secondary");
        btnRefresh.setOnAction(e -> {
            BankAccount sel = getSelectedAccount();
            if (sel != null) loadTransactions(sel, nSpinner.getValue());
        });

        nSpinner.valueProperty().addListener((obs, o, n) -> {
            BankAccount sel = getSelectedAccount();
            if (sel != null) loadTransactions(sel, n);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        titleRow.getChildren().addAll(title, spacer, nLabel, nSpinner, btnRefresh);

        // Table
        txData = FXCollections.observableArrayList();
        txTable = new TableView<>(txData);
        txTable.getStyleClass().add("tx-table");
        txTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<TransactionRow, String> colDate = new TableColumn<>("Date & Time");
        colDate.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        colDate.setPrefWidth(180);

        TableColumn<TransactionRow, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setPrefWidth(110);
        colType.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String type, boolean empty) {
                super.updateItem(type, empty);
                if (empty || type == null) { setText(null); setStyle(""); return; }
                setText(type);
                setStyle(switch (type) {
                    case "DEPOSIT"    -> "-fx-text-fill: #27ae60; -fx-font-weight: bold;";
                    case "WITHDRAWAL" -> "-fx-text-fill: #e74c3c; -fx-font-weight: bold;";
                    case "INTEREST"   -> "-fx-text-fill: #2980b9; -fx-font-weight: bold;";
                    case "FEE"        -> "-fx-text-fill: #e67e22; -fx-font-weight: bold;";
                    default           -> "";
                });
            }
        });

        TableColumn<TransactionRow, String> colDesc = new TableColumn<>("Description");
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));

        TableColumn<TransactionRow, String> colAmount = new TableColumn<>("Amount (RWF)");
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colAmount.setStyle("-fx-alignment: CENTER-RIGHT;");

        TableColumn<TransactionRow, String> colBalance = new TableColumn<>("Balance After (RWF)");
        colBalance.setCellValueFactory(new PropertyValueFactory<>("balanceAfter"));
        colBalance.setStyle("-fx-alignment: CENTER-RIGHT;");

        txTable.getColumns().addAll(colDate, colType, colDesc, colAmount, colBalance);
        VBox.setVgrow(txTable, Priority.ALWAYS);

        panel.getChildren().addAll(titleRow, txTable);
        return panel;
    }

    // ── Status bar ────────────────────────────────────────────────────────────

    private Node buildStatusBar() {
        HBox bar = new HBox();
        bar.getStyleClass().add("status-bar");
        bar.setPadding(new Insets(6, 16, 6, 16));

        statusBar = new Label("Welcome to KigaliBank");
        statusBar.getStyleClass().add("status-text");
        bar.getChildren().add(statusBar);
        return bar;
    }

    // ── Event callbacks ───────────────────────────────────────────────────────

    private void onAccountSelected(BankAccount account) {
        if (account == null) return;
        balanceLabel.setText(String.format("RWF %,.2f", account.getBalance()));
        balanceLabel.setStyle(account.getBalance() < 0
                ? "-fx-text-fill: #e74c3c;" : "-fx-text-fill: #27ae60;");
        accountInfoLabel.setText(account.getAccountSummary());
        loadTransactions(account, 10);
    }

    private void onAccountCreated(BankAccount account) {
        refreshAccountList();
        accountListView.getSelectionModel().select(account);
        showStatus("Account created: " + account.getAccountNumber(), false);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void loadTransactions(BankAccount account, int n) {
        txData.clear();
        List<Transaction> txList = account.getLastNTransactions(n);
        for (Transaction t : txList) {
            txData.add(new TransactionRow(t));
        }
    }

    private void refreshAccountList() {
        BankAccount selected = getSelectedAccount();
        ObservableList<BankAccount> items =
                FXCollections.observableArrayList(service.getAllAccounts());
        accountListView.setItems(items);
        if (selected != null) {
            accountListView.getSelectionModel().select(
                    items.stream()
                         .filter(a -> a.getAccountNumber().equals(selected.getAccountNumber()))
                         .findFirst().orElse(null));
        }
    }

    private void refreshAll(String accountNumber) {
        refreshAccountList();
        BankAccount account = service.getAccount(accountNumber);
        if (account != null) onAccountSelected(account);
    }

    private BankAccount getSelectedAccount() {
        return accountListView.getSelectionModel().getSelectedItem();
    }

    private double parseAmount(String text) {
        try { return Double.parseDouble(text.trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private void showStatus(String message, boolean isError) {
        statusBar.setText(message);
        statusBar.setStyle(isError ? "-fx-text-fill: #e74c3c;" : "-fx-text-fill: #27ae60;");
    }
}
