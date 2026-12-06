package edu.retech.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class PaymentHistoryController {

    @FXML
    private Button backToPaymentsButton;

    @FXML
    private Label totalTransactionsLabel;

    @FXML
    private Label todayTransactionsLabel;

    @FXML
    private Label cashReceivedLabel;

    @FXML
    private Label cardReceivedLabel;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> paymentMethodComboBox;

    @FXML
    private DatePicker fromDatePicker;

    @FXML
    private DatePicker toDatePicker;

    @FXML
    private Button clearFiltersButton;

    @FXML
    private TableView<?> paymentHistoryTable;

    @FXML
    private TableColumn<?, ?> paymentIdColumn;

    @FXML
    private TableColumn<?, ?> invoiceIdColumn;

    @FXML
    private TableColumn<?, ?> customerColumn;

    @FXML
    private TableColumn<?, ?> paymentDateColumn;

    @FXML
    private TableColumn<?, ?> paymentTimeColumn;

    @FXML
    private TableColumn<?, ?> paymentMethodColumn;

    @FXML
    private TableColumn<?, ?> amountColumn;

    @FXML
    private TableColumn<?, ?> receivedByColumn;

    @FXML
    private TableColumn<?, ?> referenceColumn;

    @FXML
    private Label showingCountLabel;

    @FXML
    private Label totalCountLabel;

    @FXML
    private Label currentPageLabel;

    @FXML
    private Button previousPageButton;

    @FXML
    private Button nextPageButton;

    @FXML
    private void initialize() {

        // Temporary summary values
        totalTransactionsLabel.setText("0");
        todayTransactionsLabel.setText("0");

        cashReceivedLabel.setText("Rs. 0.00");
        cardReceivedLabel.setText("Rs. 0.00");

        // Payment method options
        paymentMethodComboBox.getItems().addAll(
                "All Methods",
                "Cash",
                "Card"
        );

        paymentMethodComboBox.setValue("All Methods");

        // Temporary pagination values
        showingCountLabel.setText("0 - 0");
        totalCountLabel.setText("0");
        currentPageLabel.setText("1");

        previousPageButton.setDisable(true);
        nextPageButton.setDisable(true);

        paymentHistoryTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

    }

    // Navigation back to All Payments
    public void setBackNavigation(Runnable navigationAction) {
        backToPaymentsButton.setOnAction(event ->
                navigationAction.run()
        );
    }
}
