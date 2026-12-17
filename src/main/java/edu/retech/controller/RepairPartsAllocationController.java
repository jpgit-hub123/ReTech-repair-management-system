package edu.retech.controller;

import edu.retech.model.dto.RepairListDTO;
import edu.retech.model.dto.RepairPartAllocationItemDTO;
import edu.retech.model.dto.SparePartDTO;
import edu.retech.service.RepairPartService;
import edu.retech.service.RepairService;
import edu.retech.service.SparePartService;
import edu.retech.service.impl.RepairPartServiceImpl;
import edu.retech.service.impl.RepairServiceImpl;
import edu.retech.service.impl.SparePartServiceImpl;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;

import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RepairPartsAllocationController {

    private static final Logger logger = Logger.getLogger(RepairPartsAllocationController.class.getName());

    private final RepairService repairService = new RepairServiceImpl();

    private final SparePartService sparePartService = new SparePartServiceImpl();

    private List<RepairListDTO> activeRepairs = new ArrayList<>();

    private List<SparePartDTO> availableSpareParts = new ArrayList<>();

    private final RepairPartService repairPartService = new RepairPartServiceImpl();

    @FXML
    private ComboBox<RepairListDTO> activeRepairComboBox;

    @FXML
    private Label selectedRepairInfoLabel;

    @FXML
    private ComboBox<SparePartDTO> sparePartComboBox;

    @FXML
    private TextField requestedQuantityField;

    @FXML
    private Label availableStockLabel;

    @FXML
    private Label unitPriceLabel;

    @FXML
    private Button addPartButton;

    @FXML
    private Label allocationMessageLabel;

    @FXML
    private Label totalPartsCostLabel;

    @FXML
    private Button confirmAllocationButton;

    @FXML
    private TableView<RepairPartAllocationItemDTO> allocationTable;

    @FXML
    private TableColumn<RepairPartAllocationItemDTO, String> partNameColumn;

    @FXML
    private TableColumn<RepairPartAllocationItemDTO, String> categoryColumn;

    @FXML
    private TableColumn<RepairPartAllocationItemDTO, String> unitPriceColumn;

    @FXML
    private TableColumn<RepairPartAllocationItemDTO, Integer> quantityColumn;

    @FXML
    private TableColumn<RepairPartAllocationItemDTO, String> lineTotalColumn;

    @FXML
    private TableColumn<RepairPartAllocationItemDTO, Void> actionsColumn;

    private final ObservableList<RepairPartAllocationItemDTO> pendingAllocations = FXCollections.observableArrayList();

    @FXML
    private void initialize() {

        allocationTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        configureAllocationTable();

        configureComboBoxes();

        initializeForm();

        requestedQuantityField.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        updateAddButtonState()
        );

        loadActiveRepairs();

        loadAvailableSpareParts();

    }

    private void configureComboBoxes() {

        activeRepairComboBox.setConverter(new StringConverter<>() {

                    @Override
                    public String toString(RepairListDTO repair) {

                        if (repair == null) {
                            return "";
                        }

                        return "Repair #" + repair.getRepairId()
                                + " - " + Objects.toString(
                                repair.getCustomerName(), "Unknown Customer"
                        )
                                + " - " + Objects.toString(
                                repair.getDeviceType(), "Unknown Device"
                        );
                    }

                    @Override
                    public RepairListDTO fromString(String value) {
                        return null;
                    }
                }
        );

        sparePartComboBox.setConverter(new StringConverter<>() {

                    @Override
                    public String toString(SparePartDTO part) {

                        if (part == null) {
                            return "";
                        }

                        return part.getPartName()
                                + " (" + part.getCategory() + ")";
                    }

                    @Override
                    public SparePartDTO fromString(String value) {
                        return null;
                    }
                }
        );

    }

    private void initializeForm() {

        selectedRepairInfoLabel.setText("No repair selected.");

        availableStockLabel.setText("-");

        unitPriceLabel.setText("LKR 0.00");

        allocationMessageLabel.setText("");

        totalPartsCostLabel.setText("LKR 0.00");

        sparePartComboBox.setDisable(true);

        requestedQuantityField.setDisable(true);

        addPartButton.setDisable(true);

        confirmAllocationButton.setDisable(true);

    }

    private void loadActiveRepairs() {

        try {
            activeRepairs = repairService.findActiveRepairs();
            activeRepairComboBox.setItems(FXCollections.observableArrayList(activeRepairs));

            if (activeRepairs.isEmpty()) {
                selectedRepairInfoLabel.setText("No active repairs available.");
            }

        } catch (SQLException e) {
            logger.log(
                    Level.SEVERE,
                    "Failed to load active repairs.",
                    e
            );
            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to load active repairs."
            );

        }

    }

    private void loadAvailableSpareParts() {

        try {
            availableSpareParts = sparePartService.findAvailableSpareParts();

            availableSpareParts = availableSpareParts.stream()
                    .filter(part ->
                            part.getQuantity() != null && part.getQuantity() > 0
                    )
                    .collect(java.util.stream.Collectors.toList());

            sparePartComboBox.setItems(FXCollections.observableArrayList(availableSpareParts));

            if (availableSpareParts.isEmpty()) {
                allocationMessageLabel.setText("No spare parts are currently available.");
            }

        } catch (SQLException e) {
            logger.log(
                    Level.SEVERE,
                    "Failed to load available spare parts.",
                    e
            );
            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to load available spare parts."
            );
        }
    }

    @FXML
    private void handleRepairSelection() {

        RepairListDTO selectedRepair = activeRepairComboBox.getValue();

        if (selectedRepair == null) {
            selectedRepairInfoLabel.setText("No repair selected.");
            sparePartComboBox.setDisable(true);
            return;
        }
        String model = Objects.toString(selectedRepair.getModel(), "N/A");
        String status = selectedRepair.getRepairStatus() == null
                ? "Unknown"
                : selectedRepair.getRepairStatus()
                .name()
                .replace('_', ' ');

        selectedRepairInfoLabel.setText(
                "Repair ID: #" + selectedRepair.getRepairId()
                        + "\nCustomer: " + selectedRepair.getCustomerName()
                        + "\nDevice: " + selectedRepair.getDeviceType()
                        + "\nModel: " + model
                        + "\nStatus: " + status
        );

        sparePartComboBox.getSelectionModel().clearSelection();

        requestedQuantityField.clear();

        sparePartComboBox.setDisable(availableSpareParts.isEmpty());

        requestedQuantityField.setDisable(true);

        addPartButton.setDisable(true);

        availableStockLabel.setText("-");

        unitPriceLabel.setText("LKR 0.00");

    }

    @FXML
    private void handleSparePartSelection() {

        SparePartDTO selectedPart = sparePartComboBox.getValue();

        if (selectedPart == null) {

            availableStockLabel.setText("-");

            unitPriceLabel.setText("LKR 0.00");

            requestedQuantityField.clear();

            requestedQuantityField.setDisable(true);

            addPartButton.setDisable(true);

            return;
        }

        availableStockLabel.setText(String.valueOf(selectedPart.getQuantity()));

        unitPriceLabel.setText(formatPrice(selectedPart.getUnitPrice()));

        requestedQuantityField.clear();

        requestedQuantityField.setDisable(false);

        addPartButton.setDisable(true);

    }
    private String formatPrice(BigDecimal price) {

        if (price == null) {
            return "LKR 0.00";
        }

        return String.format(
                Locale.US,
                "LKR %,.2f",
                price
        );

    }

    private boolean isValidRequestedQuantity() {

        SparePartDTO selectedPart = sparePartComboBox.getValue();

        if (activeRepairComboBox.getValue() == null || selectedPart == null) {
            return false;
        }

        String quantityText = requestedQuantityField.getText();

        if (quantityText == null || quantityText.isBlank()) {
            return false;
        }

        try {
            int requestedQuantity = Integer.parseInt(quantityText);

            return requestedQuantity > 0 && selectedPart.getQuantity() != null
                    && requestedQuantity <= selectedPart.getQuantity();

        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void updateAddButtonState() {
        addPartButton.setDisable(!isValidRequestedQuantity());
    }

    @FXML
    private void handleAddPart() {

        SparePartDTO selectedPart = sparePartComboBox.getValue();

        if (selectedPart == null) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Please select a spare part",
                    "Spare part is required."
            );
            return;
        }

        int requestedQuantity;

        try {

            requestedQuantity = Integer.parseInt(requestedQuantityField.getText().trim());

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Please enter a valid quantity.",
                    "Requested Quantity should be a number."
            );
            return;
        }

        if (requestedQuantity <= 0) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Quantity must be greater than zero.",
                    "Please enter a valid quantity."
            );
            return;
        }

        int availableStock = selectedPart.getQuantity() == null
                ? 0
                : selectedPart.getQuantity();

        RepairPartAllocationItemDTO existingItem =
                pendingAllocations.stream()
                        .filter(item -> item.getPartId() == selectedPart.getPartId())
                        .findFirst()
                        .orElse(null);

        int totalRequestedQuantity = requestedQuantity;

        if (existingItem != null) {
            totalRequestedQuantity += existingItem.getRequestedQuantity();
        }

        if (totalRequestedQuantity > availableStock) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Insufficient stock",
                    "Please request a quantity below to the available stock."
            );
            return;
        }

        if (existingItem != null) {

            existingItem.setRequestedQuantity(totalRequestedQuantity);
            allocationTable.refresh();

        } else {

            RepairPartAllocationItemDTO item =
                    new RepairPartAllocationItemDTO(
                            selectedPart,
                            requestedQuantity
                    );

            pendingAllocations.add(item);
        }

        requestedQuantityField.clear();

        updateAllocationSummary();
    }

    @FXML
    private void handleConfirmAllocation() {

        RepairListDTO selectedRepair = activeRepairComboBox.getValue();

        if (selectedRepair == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select a repair."
            );
            return;
        }

        if (pendingAllocations.isEmpty()) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please add at least one spare part."
            );
            return;
        }

        int repairId = selectedRepair.getRepairId();

        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);

        confirmationAlert.setTitle("Confirm Allocation");
        confirmationAlert.setHeaderText("Confirm spare parts allocation for Repair #" + repairId);
        confirmationAlert.setContentText("Total Parts Cost: " + totalPartsCostLabel.getText());

        ButtonType result = confirmationAlert.showAndWait().orElse(ButtonType.CANCEL);

        if (result != ButtonType.OK) {
            return;
        }

        confirmAllocationButton.setDisable(true);

        try {
            boolean isAllocated = repairPartService.allocateParts(repairId, pendingAllocations);

            if (isAllocated) {
                pendingAllocations.clear();
                requestedQuantityField.clear();
                sparePartComboBox.getSelectionModel().clearSelection();
                activeRepairComboBox.getSelectionModel().clearSelection();
                availableStockLabel.setText("—");
                unitPriceLabel.setText("—");
                loadAvailableSpareParts();
                updateAllocationSummary();

                allocationMessageLabel.setText(
                        "Parts allocated successfully to Repair #"
                                + repairId + "."
                );

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Allocation Successful",
                        "Spare parts have been allocated successfully."
                );
            }

        } catch (IllegalArgumentException e) {

            allocationMessageLabel.setText(e.getMessage());

            showAlert(
                    Alert.AlertType.WARNING,
                    "Allocation Failed",
                    e.getMessage()
            );

        } catch (SQLException e) {

            logger.log(
                    Level.SEVERE,
                    "Failed to allocate spare parts.",
                    e
            );

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to complete the allocation. "
                            + "Please verify the allocation and stock records "
                            + "before retrying."
            );

        } finally {

            confirmAllocationButton.setDisable(pendingAllocations.isEmpty());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void configureAllocationTable() {

        allocationTable.setItems(pendingAllocations);

        allocationTable.getStyleClass().add("allocation-table");

        partNameColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getPartName()
                )
        );

        categoryColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getCategory()
                )
        );

        unitPriceColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        formatPrice(cell.getValue().getUnitPrice())
                )
        );

        quantityColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(
                        cell.getValue().getRequestedQuantity()
                )
        );

        lineTotalColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        formatPrice(cell.getValue().getLineTotal())
                )
        );

        configureRemoveButton();
    }

    private void configureRemoveButton() {

        actionsColumn.setCellFactory(column -> new TableCell<>() {

            private final Button removeButton = new Button("Remove");

            {

                removeButton.getStyleClass().add("delete-button");

                removeButton.setOnAction(event -> {

                    RepairPartAllocationItemDTO item = getTableView().getItems().get(getIndex());

                    pendingAllocations.remove(item);

                    updateAllocationSummary();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setAlignment(Pos.CENTER);
                setGraphic(empty ? null : removeButton);
            }
        });
    }

    private void updateAllocationSummary() {

        BigDecimal total = pendingAllocations.stream()
                .map(RepairPartAllocationItemDTO::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        totalPartsCostLabel.setText(formatPrice(total));

        confirmAllocationButton.setDisable(pendingAllocations.isEmpty());

        activeRepairComboBox.setDisable(!pendingAllocations.isEmpty());
    }
}
