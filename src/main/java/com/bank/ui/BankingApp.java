package com.bank.ui;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import com.bank.service.AccountService;

public class BankingApp extends Application {

    private AccountService service;

    @Override
    public void start(Stage primaryStage) {
        service = new AccountService();

        // Seed a few demo accounts so the app is not empty on first launch
        seedDemoData();

        DashboardController dashboard = new DashboardController(service);

        Scene scene = new Scene((Parent) dashboard.getRoot(), 1100, 720);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        primaryStage.setTitle("KigaliBank — Account Management System");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    private void seedDemoData() {
        service.createSavingsAccount("Alice Uwimana", 250_000);
        service.createCurrentAccount("Bob Habimana", 80_000);
        service.createFixedDepositAccount("Claudine Mukamana", 500_000, 12);

        String[] nums = service.getAllAccounts().stream()
                .map(a -> a.getAccountNumber()).toArray(String[]::new);
        if (nums.length > 0) {
            service.deposit(nums[0], 50_000);
            service.withdraw(nums[0], 20_000);
            service.applyInterest(nums[0]);
        }
        if (nums.length > 1) {
            service.deposit(nums[1], 30_000);
            service.withdraw(nums[1], 90_000);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}