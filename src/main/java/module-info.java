module com.bank {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.bank.ui to javafx.fxml;
    exports com.bank.ui;
    exports com.bank.model;
    exports com.bank.service;
}
