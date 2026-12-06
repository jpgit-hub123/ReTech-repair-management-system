package edu.retech.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class InvoiceDetailsController {

    @FXML
    private Button backButton;

    @FXML
    private Button printInvoiceButton;

    @FXML
    private Label invoiceIdLabel;

    @FXML
    private Label paymentStatusLabel;

    @FXML
    private Label invoiceDateLabel;

    @FXML
    private Label repairIdLabel;

    @FXML
    private Label customerNameLabel;

    @FXML
    private Label customerPhoneLabel;

    @FXML
    private Label customerEmailLabel;

    @FXML
    private Label customerAddressLabel;

    @FXML
    private Label deviceTypeLabel;

    @FXML
    private Label brandLabel;

    @FXML
    private Label modelLabel;

    @FXML
    private Label technicianLabel;

    @FXML
    private TableView<?> invoiceItemsTable;

    @FXML
    private TableColumn<?, ?> itemDescriptionColumn;

    @FXML
    private TableColumn<?, ?> itemTypeColumn;

    @FXML
    private TableColumn<?, ?> itemQuantityColumn;

    @FXML
    private TableColumn<?, ?> itemUnitPriceColumn;

    @FXML
    private TableColumn<?, ?> itemTotalColumn;

    @FXML
    private Label partsSubtotalLabel;

    @FXML
    private Label laborChargesLabel;

    @FXML
    private Label additionalChargesLabel;

    @FXML
    private Label grandTotalLabel;

    @FXML
    private Label paymentInformationStatusLabel;

    @FXML
    private Label paymentMethodLabel;

    @FXML
    private Label paymentDateLabel;

    @FXML
    private void initialize() {

        // Temporary values for UI testing.
        invoiceItemsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

    }

    // Navigation back to All Invoices
    public void setBackNavigation(Runnable navigationAction) {
        backButton.setOnAction(event ->
                navigationAction.run()
        );
    }
}
