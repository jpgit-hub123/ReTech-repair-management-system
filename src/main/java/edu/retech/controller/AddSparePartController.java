package edu.retech.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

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

    @FXML
    private void initialize() {

        // Temporary category options for UI testing
        categoryComboBox.getItems().addAll(
                "Displays",
                "Batteries",
                "Charging Parts",
                "Cameras",
                "Accessories",
                "Other"
        );

    }

    // Navigation back to All Spare Parts
    public void setBackNavigation(Runnable navigationAction) {
        cancelButton.setOnAction(event ->
                navigationAction.run()
        );
    }

}
