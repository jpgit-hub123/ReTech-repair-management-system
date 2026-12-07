package edu.retech.controller;

import edu.retech.model.dto.SparePartDTO;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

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

}
