package edu.retech.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class CreateInvoiceController {

    @FXML
    private ComboBox<String> repairComboBox;

    @FXML
    private Label customerNameLabel;

    @FXML
    private Label customerPhoneLabel;

    @FXML
    private Label customerEmailLabel;

    @FXML
    private Label deviceLabel;

    @FXML
    private Label deviceModelLabel;

    @FXML
    private Label repairIdLabel;

    @FXML
    private TableView<?> invoicePartsTable;

    @FXML
    private TableColumn<?, ?> partNameColumn;

    @FXML
    private TableColumn<?, ?> quantityColumn;

    @FXML
    private TableColumn<?, ?> unitPriceColumn;

    @FXML
    private TableColumn<?, ?> lineTotalColumn;

    @FXML
    private TextField laborChargeField;

    @FXML
    private TextField additionalChargesField;

    @FXML
    private Label partsSubtotalLabel;

    @FXML
    private Label laborSummaryLabel;

    @FXML
    private Label additionalSummaryLabel;

    @FXML
    private Label grandTotalLabel;

    @FXML
    private Button cancelButton;

    @FXML
    private Button createInvoiceButton;

    @FXML
    private void initialize() {

        // Temporary repair options for UI testing
        repairComboBox.getItems().addAll(
                "REP-001 - Samsung Galaxy A54 - Nimal Perera",
                "REP-002 - Dell Inspiron - Kasun Silva",
                "REP-003 - iPhone 13 - Ayesha Fernando"
        );

        // Initially display empty customer and device information
        customerNameLabel.setText("—");
        customerPhoneLabel.setText("—");
        customerEmailLabel.setText("—");

        deviceLabel.setText("—");
        deviceModelLabel.setText("—");
        repairIdLabel.setText("—");

        // Temporary invoice summary
        partsSubtotalLabel.setText("Rs. 0.00");
        laborSummaryLabel.setText("Rs. 0.00");
        additionalSummaryLabel.setText("Rs. 0.00");
        grandTotalLabel.setText("Rs. 0.00");

        invoicePartsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
    }

    // Navigation back to All Invoices
    public void setCancelNavigation(Runnable navigationAction) {
        cancelButton.setOnAction(event ->
                navigationAction.run()
        );
    }
}