package edu.retech.controller;

import edu.retech.model.dto.SparePartDTO;
import edu.retech.service.SparePartService;
import edu.retech.service.impl.SparePartServiceImpl;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AddSparePartController {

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
    private Button savePartButton;

     private final static Logger logger = Logger.getLogger(AddSparePartController.class.getName());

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

    public void setBackNavigation(Runnable navigationAction) {
        cancelButton.setOnAction(event ->
                navigationAction.run()
        );
    }

    @FXML
    private void handleSave() {

        try {

            BigDecimal unitPrice = parseUnitPrice(unitPriceField.getText());

            Integer quantity = parseInteger(quantityField.getText(), "quantity");

            Integer reorderLevel = parseInteger(reorderLevelField.getText(), "reorder level");

            SparePartDTO sparePartDTO = new SparePartDTO(
                    partNameField.getText(),
                    categoryComboBox.getValue(),
                    brandField.getText(),
                    unitPrice,
                    quantity,
                    reorderLevel,
                    descriptionArea.getText()
            );

            boolean saved = sparePartService.saveSparePart(sparePartDTO);

            if (saved) {
                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        "Spare part registered successfully."
                );

                clearForm();
            } else {
                showAlert(
                        Alert.AlertType.ERROR,
                        "Registration Failed",
                        "Unable to register spare part."
                );
            }

        } catch (NumberFormatException e) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Input",
                    "Please enter valid numeric values."
            );
        } catch (IllegalArgumentException e) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Spare Part Details",
                    e.getMessage()
            );
        } catch (SQLException e) {
            logger.log(
                    Level.SEVERE,
                    "Failed to save spare part.",
                    e
            );
            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to save spare part. Please try again."
            );
        }

    }

    private BigDecimal parseUnitPrice(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return new BigDecimal(value.strip());

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Please enter a valid unit price."
            );
        }

    }

    private Integer parseInteger(String value, String fieldName) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return Integer.parseInt(value.strip());

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Please enter a valid " + fieldName + "."
            );
        }
    }

    private void clearForm() {

        partNameField.clear();
        categoryComboBox.setValue(null);
        brandField.clear();
        descriptionArea.clear();
        unitPriceField.clear();
        quantityField.clear();
        reorderLevelField.clear();
        partNameField.requestFocus();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
