package edu.retech.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class RepairDetailsController {

    @FXML
    private Button backButton;

    @FXML
    private Button editRepairButton;

    @FXML
    private Button updateStatusButton;

    @FXML
    private Label repairIdLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Label priorityLabel;

    @FXML
    private Label receivedDateLabel;

    @FXML
    private Label expectedDateLabel;

    @FXML
    private Label technicianLabel;

    @FXML
    private Label customerNameLabel;

    @FXML
    private Label phoneLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label addressLabel;

    @FXML
    private Label deviceTypeLabel;

    @FXML
    private Label brandLabel;

    @FXML
    private Label modelLabel;

    @FXML
    private Label serialNumberLabel;

    @FXML
    private Label reportedIssueLabel;

    @FXML
    private Label diagnosisLabel;

    @FXML
    private Label repairNotesLabel;

    @FXML
    private Label accessoriesLabel;

    @FXML
    private void initialize() {

        // Temporary sample information for UI testing.
        // These values will later come from the database.
    }

    // Navigation back to All Repairs
    public void setBackNavigation(Runnable navigationAction) {
        backButton.setOnAction(event ->
                navigationAction.run()
        );
    }
}