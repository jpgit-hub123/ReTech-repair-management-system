package edu.retech.controller;

import edu.retech.model.Repair;
import edu.retech.model.dto.InvoiceDTO;
import edu.retech.model.dto.InvoicePartDTO;
import edu.retech.repository.InvoiceRepository;
import edu.retech.repository.RepairPartRepository;
import edu.retech.repository.RepairRepository;
import edu.retech.repository.impl.InvoiceRepositoryImpl;
import edu.retech.repository.impl.RepairPartRepositoryImpl;
import edu.retech.repository.impl.RepairRepositoryImpl;
import edu.retech.service.InvoiceService;
import edu.retech.service.impl.InvoiceServiceImpl;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CreateInvoiceController {

    @FXML
    private ComboBox<Repair> repairComboBox;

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
    private TableView<InvoicePartDTO> invoicePartsTable;

    @FXML
    private TableColumn<InvoicePartDTO, String> partNameColumn;

    @FXML
    private TableColumn<InvoicePartDTO, Integer> quantityColumn;

    @FXML
    private TableColumn<InvoicePartDTO, BigDecimal> unitPriceColumn;

    @FXML
    private TableColumn<InvoicePartDTO, BigDecimal> lineTotalColumn;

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

    private static final Logger logger = Logger.getLogger(CreateInvoiceController.class.getName());

    private final RepairRepository repairRepository = new RepairRepositoryImpl();

    private final InvoiceRepository invoiceRepository = new InvoiceRepositoryImpl();

    private final InvoiceService invoiceService = new InvoiceServiceImpl();

    private final RepairPartRepository repairPartRepository = new RepairPartRepositoryImpl();

    private BigDecimal partsSubtotal = BigDecimal.ZERO;

    @FXML
    private void initialize() {

        configureInvoicePartsTable();

        loadReadyRepairs();

        customerNameLabel.setText("—");
        customerPhoneLabel.setText("—");
        customerEmailLabel.setText("—");

        deviceLabel.setText("—");
        deviceModelLabel.setText("—");
        repairIdLabel.setText("—");

        partsSubtotalLabel.setText("Rs. 0.00");
        laborSummaryLabel.setText("Rs. 0.00");
        additionalSummaryLabel.setText("Rs. 0.00");
        grandTotalLabel.setText("Rs. 0.00");
        laborChargeField.setText("0.00");
        additionalChargesField.setText("0.00");

        laborChargeField.textProperty().addListener(
                (observable, oldValue, newValue) -> updateInvoiceSummary()
        );

        additionalChargesField.textProperty().addListener(
                (observable, oldValue, newValue) -> updateInvoiceSummary()
        );

        createInvoiceButton.setOnAction(event -> handleCreateInvoice());

        createInvoiceButton.setDisable(true);

        invoicePartsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        repairComboBox.setOnAction(event -> handleRepairSelection());
    }

    private void loadReadyRepairs() {

        try {
            List<Repair> repairs = repairRepository.findReadyForCollection();

            repairComboBox.getItems().setAll(repairs);

            repairComboBox.setConverter(new StringConverter<>() {

                @Override
                public String toString(Repair repair) {

                    if (repair == null) {
                        return "";
                    }

                    return String.format(
                            "REP-%03d - %s - %s %s",
                            repair.getRepairId(),
                            repair.getDeviceType(),
                            repair.getBrand(),
                            repair.getModel()
                    );
                }

                @Override
                public Repair fromString(String string) {
                    return null;
                }
            });

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to load ready repairs.", e);
        }
    }

    private void handleRepairSelection() {

        Repair selectedRepair = repairComboBox.getValue();

        if (selectedRepair == null) {

            invoicePartsTable.getItems().clear();

            partsSubtotal = BigDecimal.ZERO;
            partsSubtotalLabel.setText("Rs. 0.00");

            updateInvoiceSummary();

            return;
        }

        try {

            Repair repair = repairRepository.findById(selectedRepair.getRepairId());

            if (repair == null) {
                return;
            }

            customerNameLabel.setText(repair.getCustomerName());
            customerPhoneLabel.setText(repair.getCustomerPhone());
            customerEmailLabel.setText(
                    repair.getCustomerEmail() == null ||
                            repair.getCustomerEmail().isBlank()
                            ? "—"
                            : repair.getCustomerEmail()
            );
            deviceLabel.setText(repair.getDeviceType());
            deviceModelLabel.setText(repair.getBrand() + " " + repair.getModel());
            repairIdLabel.setText(String.valueOf(repair.getRepairId()));

            loadAllocatedParts(repair.getRepairId());

        } catch (SQLException e) {
            logger.log(
                    Level.SEVERE,
                    "Failed to load repair details and allocated parts.",
                    e
            );

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Failed to load repair details and allocated parts."
            );
        }
    }

    public void setCancelNavigation(Runnable navigationAction) {
        cancelButton.setOnAction(event ->
                navigationAction.run()
        );
    }

    private void updateInvoiceSummary() {

        try {
            BigDecimal labourCharge = new BigDecimal(laborChargeField.getText().trim());

            BigDecimal additionalCharge = new BigDecimal(additionalChargesField.getText().trim());

            if (labourCharge.compareTo(BigDecimal.ZERO) < 0 || additionalCharge.compareTo(BigDecimal.ZERO) < 0) {

                createInvoiceButton.setDisable(true);
                grandTotalLabel.setText("Invalid charges");
                return;
            }

            BigDecimal totalAmount = partsSubtotal.add(labourCharge).add(additionalCharge);

            laborSummaryLabel.setText("Rs. " + labourCharge);
            additionalSummaryLabel.setText("Rs. " + additionalCharge);

            grandTotalLabel.setText("Rs. " + totalAmount);

            createInvoiceButton.setDisable(repairComboBox.getValue() == null);

        } catch (NumberFormatException | NullPointerException e) {

            createInvoiceButton.setDisable(true);
            grandTotalLabel.setText("Invalid amount");
        }
    }

    private void handleCreateInvoice() {

        Repair selectedRepair = repairComboBox.getValue();

        if (selectedRepair == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "No Repair Selected",
                    "Please select a repair."
            );
            return;
        }

        try {

            BigDecimal labourCharge =
                    new BigDecimal(laborChargeField.getText().trim());

            BigDecimal additionalCharge =
                    new BigDecimal(additionalChargesField.getText().trim());

            if (labourCharge.compareTo(BigDecimal.ZERO) < 0 ||
                    additionalCharge.compareTo(BigDecimal.ZERO) < 0) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Invalid Charges",
                        "Charges cannot be negative."
                );
                return;
            }

            InvoiceDTO invoice = invoiceService.generateInvoice(
                    selectedRepair.getRepairId(),
                    labourCharge,
                    additionalCharge
            );

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Invoice Created",
                    "Invoice generated successfully!\n\n" +
                            "Invoice ID: " + invoice.getInvoiceId() +
                            "\nTotal Amount: Rs. " + invoice.getTotalAmount()
            );

            createInvoiceButton.setDisable(true);

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Input",
                    "Please enter valid numeric values for charges."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Cannot Create Invoice",
                    e.getMessage()
            );

        } catch (SQLException e) {

            logger.log(Level.SEVERE, "Failed to create invoice.", e);

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Failed to create invoice. Please try again."
            );
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {

        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void configureInvoicePartsTable() {

        partNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("partName")
        );

        quantityColumn.setCellValueFactory(
                new PropertyValueFactory<>("quantity")
        );

        unitPriceColumn.setCellValueFactory(
                new PropertyValueFactory<>("unitPrice")
        );

        lineTotalColumn.setCellValueFactory(
                new PropertyValueFactory<>("lineTotal")
        );

        invoicePartsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
    }

    private void loadAllocatedParts(int repairId) throws SQLException {

        List<InvoicePartDTO> parts = repairPartRepository.findByRepairId(repairId);

        invoicePartsTable.setItems(
                FXCollections.observableArrayList(parts)
        );

        partsSubtotal = BigDecimal.ZERO;

        for (InvoicePartDTO part : parts) {
            partsSubtotal = partsSubtotal.add(part.getLineTotal());
        }

        partsSubtotalLabel.setText(
                "Rs. " + partsSubtotal.setScale(2, java.math.RoundingMode.HALF_UP)
        );

        updateInvoiceSummary();
    }
}