package edu.retech.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class EditEmployeeController {

    @FXML
    private TextField employeeIdField;

    @FXML
    private TextField usernameField;

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField emailField;

    @FXML
    private ComboBox<String> roleComboBox;

    @FXML
    private ComboBox<String> statusComboBox;

    @FXML
    private Label messageLabel;

    @FXML
    private Button cancelButton;

    @FXML
    private Button saveChangesButton;

    @FXML
    private void initialize() {

        // Role options
        roleComboBox.getItems().addAll(
                "ADMIN",
                "RECEPTIONIST",
                "TECHNICIAN"
        );

        // Account status options
        statusComboBox.getItems().addAll(
                "Active",
                "Inactive"
        );

    }

    // Cancel Navigation
    public void setCancelNavigation(Runnable navigationAction) {
        cancelButton.setOnAction(event ->
                navigationAction.run()
        );

    }

}
