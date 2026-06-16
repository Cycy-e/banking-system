package com.bank.ui;

import com.bank.model.BankAccount;
import com.bank.service.AccountService;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;

import java.util.function.Consumer;

/**
 * A modal dialog for creating new bank accounts.
 * Demonstrates event handling and form validation in JavaFX.
 */
public class CreateAccountDialog {

    private final AccountService        service;
    private final Consumer<BankAccount> onCreated;
    private final Stage                 stage;

    public CreateAccountDialog(AccountService service, Consumer<BankAccount> onCreated) {
        this.service   = service;
        this.onCreated = onCreated;
        this.stage     = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Create New Account");
        stage.setResizable(false);
    }

    public void show() {
        VBox root = new VBox(14);
        root.setPadding(new Insets(24));
        root.setPrefWidth(380);
        root.getStyleClass().add("dialog-root");

        Label title = new Label("New Account");
        title.getStyleClass().add("dialog-title");

        // Owner name
        TextField nameField = new TextField();
        nameField.setPromptText("Full name");
        nameField.getStyleClass().add("amount-field");

        // Initial deposit
        TextField balanceField = new TextField();
        balanceField.setPromptText("Initial deposit (RWF)");
        balanceField.getStyleClass().add("amount-field");

        // Account type selector
        ToggleGroup typeGroup = new ToggleGroup();
        RadioButton rbSavings = new RadioButton("Savings Account");
        RadioButton rbCurrent = new RadioButton("Current Account");
        RadioButton rbFixed   = new RadioButton("Fixed Deposit");
        rbSavings.setToggleGroup(typeGroup);
        rbCurrent.setToggleGroup(typeGroup);
        rbFixed.setToggleGroup(typeGroup);
        rbSavings.setSelected(true);
        HBox typeRow = new HBox(16, rbSavings, rbCurrent, rbFixed);
        typeRow.setAlignment(Pos.CENTER_LEFT);

        // Term months (only visible for fixed deposit)
        HBox termRow = new HBox(8);
        Label termLabel = new Label("Term (months):");
        Spinner<Integer> termSpinner = new Spinner<>(1, 120, 12);
        termSpinner.setPrefWidth(90);
        termRow.getChildren().addAll(termLabel, termSpinner);
        termRow.setAlignment(Pos.CENTER_LEFT);
        termRow.setVisible(false);
        termRow.setManaged(false);

        rbFixed.selectedProperty().addListener((obs, o, selected) -> {
            termRow.setVisible(selected);
            termRow.setManaged(selected);
        });

        // Error label
        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");

        // Buttons
        Button btnCreate = new Button("Create Account");
        btnCreate.getStyleClass().add("btn-primary");
        btnCreate.setMaxWidth(Double.MAX_VALUE);

        Button btnCancel = new Button("Cancel");
        btnCancel.setMaxWidth(Double.MAX_VALUE);
        btnCancel.setOnAction(e -> stage.close());

        // ── Create action ──────────────────────────────────────────────────

        btnCreate.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) { errorLabel.setText("Please enter the account owner's name."); return; }

            double balance;
            try {
                balance = Double.parseDouble(balanceField.getText().trim());
                if (balance < 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                errorLabel.setText("Enter a valid initial deposit amount.");
                return;
            }

            BankAccount created;
            if (rbSavings.isSelected()) {
                if (balance < 5_000) {
                    errorLabel.setText("Savings accounts require a minimum of RWF 5,000.");
                    return;
                }
                created = service.createSavingsAccount(name, balance);
            } else if (rbCurrent.isSelected()) {
                created = service.createCurrentAccount(name, balance);
            } else {
                created = service.createFixedDepositAccount(name, balance, termSpinner.getValue());
            }

            onCreated.accept(created);
            stage.close();
        });

        root.getChildren().addAll(
                title,
                new Label("Account Holder Name:"), nameField,
                new Label("Initial Deposit (RWF):"), balanceField,
                new Label("Account Type:"), typeRow,
                termRow,
                errorLabel,
                btnCreate, btnCancel
        );

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setScene(scene);
        stage.showAndWait();
    }
}
