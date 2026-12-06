package edu.retech.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class AllInvoicesController {

    @FXML
    public Button previewDetailsButton;

    @FXML
    private Label totalInvoicesLabel;

    @FXML
    private Label paidInvoicesLabel;

    @FXML
    private Label unpaidInvoicesLabel;

    @FXML
    private Label totalRevenueLabel;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> paymentStatusComboBox;

    @FXML
    private DatePicker invoiceDatePicker;

    @FXML
    private TableView<?> invoicesTable;

    @FXML
    private TableColumn<?, ?> invoiceIdColumn;

    @FXML
    private TableColumn<?, ?> repairIdColumn;

    @FXML
    private TableColumn<?, ?> customerColumn;

    @FXML
    private TableColumn<?, ?> invoiceDateColumn;

    @FXML
    private TableColumn<?, ?> totalAmountColumn;

    @FXML
    private TableColumn<?, ?> paymentStatusColumn;

    @FXML
    private TableColumn<?, ?> actionsColumn;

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
    private Button createInvoiceButton;

    @FXML
    private Button clearFiltersButton;

    @FXML
    private void initialize() {

        // Temporary summary values
        totalInvoicesLabel.setText("0");
        paidInvoicesLabel.setText("0");
        unpaidInvoicesLabel.setText("0");
        totalRevenueLabel.setText("Rs. 0.00");

        // Payment status options
        paymentStatusComboBox.getItems().addAll(
                "All Status",
                "Paid",
                "Unpaid"
        );
        paymentStatusComboBox.setValue("All Status");

        // Temporary pagination values
        showingCountLabel.setText("0 - 0");
        totalCountLabel.setText("0");
        currentPageLabel.setText("1");

        previousPageButton.setDisable(true);
        nextPageButton.setDisable(true);

        invoicesTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
    }

    // Navigation to Create Invoice screen
    public void setCreateInvoiceNavigation(Runnable navigationAction) {
        createInvoiceButton.setOnAction(event ->
                navigationAction.run()
        );
    }

    // Navigation to Invoice details screen
    public void setInvoiceDetailsNavigation(Runnable navigationAction) {
        previewDetailsButton.setOnAction(event ->
                navigationAction.run()
        );
    }
}