package edu.retech.controller;

import edu.retech.model.Repair;
import edu.retech.model.dto.InvoiceDTO;
import edu.retech.repository.RepairPartRepository;
import edu.retech.repository.RepairRepository;
import edu.retech.repository.impl.RepairPartRepositoryImpl;
import edu.retech.repository.impl.RepairRepositoryImpl;
import edu.retech.util.CurrencyFormatter;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;

import javafx.print.PrinterJob;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

public class InvoiceDetailsController {

    @FXML
    private Label currencyLabel;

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

    private final RepairRepository repairRepository = new RepairRepositoryImpl();

    private final RepairPartRepository repairPartRepository = new RepairPartRepositoryImpl();

    private InvoiceDTO invoiceDTO;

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

    public void setInvoice(InvoiceDTO invoice) {
        this.invoiceDTO = invoice;
        loadInvoiceDetails();
    }

    private void loadInvoiceDetails() {

        if (invoiceDTO == null) {
            return;
        }

        try {
            Repair repair = repairRepository.findById(invoiceDTO.getRepairId());

            if (repair == null) {
                System.err.println("Repair details not found.");
                return;
            }

            populateInvoiceInformation(repair);
            populateCustomerAndDeviceInformation(repair);
            populatePaymentInformation();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void populateInvoiceInformation(Repair repair) {

        invoiceIdLabel.setText(String.valueOf(invoiceDTO.getInvoiceId()));

        repairIdLabel.setText(String.valueOf(invoiceDTO.getRepairId()));

        currencyLabel.setText(String.valueOf(invoiceDTO.getTotalAmount()));

        invoiceDateLabel.setText(invoiceDTO.getInvoiceDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));

        paymentStatusLabel.setText(invoiceDTO.isPaid() ? "Paid" : "Unpaid");

        partsSubtotalLabel.setText(CurrencyFormatter.format(invoiceDTO.getPartsSubTotal()));

        laborChargesLabel.setText(CurrencyFormatter.format(invoiceDTO.getLabourCharge()));

        additionalChargesLabel.setText(CurrencyFormatter.format(invoiceDTO.getAdditionalCharge()));

        grandTotalLabel.setText(CurrencyFormatter.format(invoiceDTO.getTotalAmount()));
    }

    private void populateCustomerAndDeviceInformation(Repair repair) {

        customerNameLabel.setText(repair.getCustomerName());

        customerPhoneLabel.setText(repair.getCustomerPhone());

        customerEmailLabel.setText(
                repair.getCustomerEmail() != null
                        ? repair.getCustomerEmail()
                        : "Not provided"
        );

        customerAddressLabel.setText(
                repair.getCustomerAddress() != null
                        ? repair.getCustomerAddress()
                        : "Not provided"
        );

        deviceTypeLabel.setText(repair.getDeviceType());

        brandLabel.setText(repair.getBrand());

        modelLabel.setText(repair.getModel());

        technicianLabel.setText(
                repair.getTechnicianName() != null
                        ? repair.getTechnicianName()
                        : "Not assigned"
        );
    }

    private void populatePaymentInformation() {

        if (invoiceDTO.isPaid()) {

            paymentInformationStatusLabel.setText("Paid");
            paymentMethodLabel.setText("Payment details unavailable");
            paymentDateLabel.setText("Not available");

        } else {

            paymentInformationStatusLabel.setText("Unpaid");
            paymentMethodLabel.setText("Not Paid");
            paymentDateLabel.setText("—");
        }
    }

    @FXML
    private void handlePrintInvoice() {

        PrinterJob printerJob = PrinterJob.createPrinterJob();

        if (printerJob == null) {

            showPrintAlert(
                    Alert.AlertType.ERROR,
                    "Printer Error",
                    "No printer is available."
            );

            return;
        }

        boolean proceed = printerJob.showPrintDialog(
                printInvoiceButton.getScene().getWindow()
        );

        if (!proceed) {
            return;
        }

        Node invoiceContent = printInvoiceButton.getParent();

        while (invoiceContent != null &&
                !(invoiceContent instanceof javafx.scene.layout.VBox)) {

            invoiceContent = invoiceContent.getParent();
        }

        if (invoiceContent == null) {

            showPrintAlert(
                    Alert.AlertType.ERROR,
                    "Print Error",
                    "Invoice content could not be found."
            );

            printerJob.cancelJob();
            return;
        }

        boolean success = printerJob.printPage(invoiceContent);

        if (success) {

            printerJob.endJob();

            showPrintAlert(
                    Alert.AlertType.INFORMATION,
                    "Print Successful",
                    "Invoice sent to printer successfully."
            );

        } else {

            printerJob.cancelJob();

            showPrintAlert(
                    Alert.AlertType.ERROR,
                    "Print Failed",
                    "Unable to print the invoice."
            );
        }
    }

    private void showPrintAlert(Alert.AlertType type, String title, String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
