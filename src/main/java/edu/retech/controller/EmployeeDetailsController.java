package edu.retech.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class EmployeeDetailsController {

    @FXML
    private Button backButton;

    @FXML
    private Button editEmployeeButton;

    @FXML
    private Label employeeInitialsLabel;

    @FXML
    private Label employeeNameLabel;

    @FXML
    private Label employeeIdLabel;

    @FXML
    private Label employeeRoleLabel;

    @FXML
    private Label employeeStatusLabel;

    @FXML
    private Label fullNameLabel;

    @FXML
    private Label usernameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label accountEmployeeIdLabel;

    @FXML
    private Label assignedRoleLabel;

    @FXML
    private Label accountStatusLabel;
    @FXML
    private void initialize() {

        // Temporary values for UI testing.

        // Actual employee information will later
        // be provided using Employee DTO.

    }

    // Back Navigation
    public void setBackNavigation(Runnable navigationAction) {
        backButton.setOnAction(event ->
                navigationAction.run()
        );

    }

    // Edit Navigation
    public void setEditNavigation(Runnable navigationAction) {
        editEmployeeButton.setOnAction(event ->
                navigationAction.run()
        );

    }

}
