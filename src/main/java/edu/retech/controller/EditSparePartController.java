package edu.retech.controller;

import edu.retech.model.dto.SparePartDTO;

import edu.retech.service.SparePartService;
import edu.retech.service.impl.SparePartServiceImpl;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.sql.SQLException;

public class EditSparePartController {

    @FXML
    private Label partIdLabel;

    @FXML
    private TextField partNameField;

    @FXML
    private ComboBox<String> categoryComboBox;

    @FXML
    private TextField brandField;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private TextField unitPriceField;

    @FXML
    private TextField quantityField;

    @FXML
    private TextField reorderLevelField;

    @FXML
    private Button cancelButton;

    @FXML
    private Button saveChangesButton;

    private SparePartDTO sparePart;

    private Runnable cancelNavigation;

    private Runnable updateNavigation;

    private final SparePartService sparePartService = new SparePartServiceImpl();

    @FXML
    private void initialize() {

        categoryComboBox.getItems().addAll(
                "Displays",
                "Batteries",
                "Charging Parts",
                "Cameras",
                "Accessories",
                "Other"
        );
    }

    public void setSparePart(SparePartDTO sparePart) {

        if (sparePart == null) {
            throw new IllegalArgumentException(
                    "Spare part information cannot be null."
            );
        }
        this.sparePart = sparePart;

        partIdLabel.setText("Part ID: " + sparePart.getPartId());
        partNameField.setText(sparePart.getPartName());
        categoryComboBox.setValue(sparePart.getCategory());
        brandField.setText(sparePart.getBrand() == null ? "" : sparePart.getBrand());
        descriptionArea.setText(sparePart.getDescription() == null ? "" : sparePart.getDescription());
        unitPriceField.setText(sparePart.getUnitPrice() == null ? "" : sparePart.getUnitPrice().toPlainString());
        quantityField.setText(sparePart.getQuantity() == null ? "" : sparePart.getQuantity().toString());
        reorderLevelField.setText(sparePart.getReorderLevel() == null ? "" : sparePart.getReorderLevel().toString());
    }

    public void setCancelNavigation(Runnable navigationAction) {
        this.cancelNavigation = navigationAction;
    }

    @FXML
    private void handleCancel() {
        if (cancelNavigation != null) {
            cancelNavigation.run();
        }
    }

    @FXML
    private void handleSaveChanges() {

        if (sparePart == null) {
            showError("No spare part selected.");
            return;
        }

        try {
            String partName = partNameField.getText();
            String category = categoryComboBox.getValue();
            String brand = brandField.getText();
            String description = descriptionArea.getText();

            BigDecimal unitPrice = parseUnitPrice(unitPriceField.getText());
            Integer quantity = parseInteger(quantityField.getText(), "Quantity");
            Integer reorderLevel = parseInteger(reorderLevelField.getText(), "Reorder level");

            sparePart.setPartName(partName);
            sparePart.setCategory(category);
            sparePart.setBrand(brand);
            sparePart.setDescription(description);
            sparePart.setUnitPrice(unitPrice);
            sparePart.setQuantity(quantity);
            sparePart.setReorderLevel(reorderLevel);

            sparePartService.updateSparePart(sparePart);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Update Successful");
            alert.setHeaderText(null);
            alert.setContentText("Spare part updated successfully.");
            alert.showAndWait();

            if (updateNavigation != null) {
                updateNavigation.run();
            }

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
        }
    }

    private BigDecimal parseUnitPrice(String value) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Unit price is required.");
        }

        try {
            return new BigDecimal(value.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid unit price.");
        }
    }

    private Integer parseInteger(String value, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }

        try {
            return Integer.parseInt(value.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid " + fieldName + ".");
        }
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Update Failed");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setUpdateNavigation(Runnable navigationAction) {
        this.updateNavigation = navigationAction;
    }
}
