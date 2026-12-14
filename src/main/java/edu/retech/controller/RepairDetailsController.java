package edu.retech.controller;

import edu.retech.enums.RepairPriority;
import edu.retech.enums.RepairStatus;
import edu.retech.model.dto.RepairDetailsDTO;
import edu.retech.service.RepairService;
import edu.retech.service.impl.RepairServiceImpl;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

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
    private Label accessoriesLabel;

    private int repairId;

    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(
            "dd MMM yyyy", Locale.ENGLISH);

    private static final Logger logger = Logger.getLogger(RepairDetailsController.class.getName());

    private final RepairService repairService = new RepairServiceImpl();

    @FXML
    private void initialize() {

    }

    public void setBackNavigation(Runnable navigationAction) {
        backButton.setOnAction(event ->
                navigationAction.run()
        );
    }

    public void setRepairId(int repairId) {

        this.repairId = repairId;

        loadDetailsOntoTheFields();
    }

    private void loadDetailsOntoTheFields() {

        try {

            RepairDetailsDTO repairDetailsDTO = repairService.findRepairById(repairId);

            if (repairDetailsDTO == null) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Repair Not Found",
                        "No repair record found for ID: " + repairId
                );

                return;

            }

            repairIdLabel.setText("REPAIR_ID: " + repairDetailsDTO.getRepairId());

            statusLabel.setText(formatStatus(repairDetailsDTO.getRepairStatus()));

            priorityLabel.setText(formatPriority(repairDetailsDTO.getRepairPriority()));

            receivedDateLabel.setText(repairDetailsDTO.getReceivedDate().format(dateFormatter));

            if (repairDetailsDTO.getExpectedCompletionDate() == null) {

                expectedDateLabel.setText("---");
            } else {

                expectedDateLabel.setText(repairDetailsDTO.getExpectedCompletionDate().format(dateFormatter));
            }

            setLabelValue(repairDetailsDTO.getTechnicianName(), technicianLabel);

            customerNameLabel.setText(repairDetailsDTO.getCustomerName());

            phoneLabel.setText(repairDetailsDTO.getCustomerPhone());

            setLabelValue(repairDetailsDTO.getCustomerEmail(), emailLabel);

            setLabelValue(repairDetailsDTO.getCustomerAddress(), addressLabel);

            deviceTypeLabel.setText(repairDetailsDTO.getDeviceType());

            brandLabel.setText(repairDetailsDTO.getBrand());

            setLabelValue(repairDetailsDTO.getModel(), modelLabel);

            setLabelValue(repairDetailsDTO.getSerialNumber(), serialNumberLabel);

            reportedIssueLabel.setText(repairDetailsDTO.getReportedIssue());

            setLabelValue(repairDetailsDTO.getDiagnosis(), diagnosisLabel);

            setLabelValue(repairDetailsDTO.getAccessories(), accessoriesLabel);

        } catch (SQLException e) {

            logger.log(
                    Level.SEVERE,
                    "Failed to load repair details. Repair ID: " + repairId,
                    e
            );

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to load repair details. Please try again."
            );
        }
    }

    private String formatStatus(RepairStatus status) {

        if (status == null) {
            return "";
        }

        return switch (status) {
            case RECEIVED -> "Received";
            case DIAGNOSING -> "Diagnosing";
            case IN_PROGRESS -> "In Progress";
            case READY_FOR_COLLECTION -> "Ready for Collection";
            case COLLECTED -> "Collected";
            case CANCELLED -> "Cancelled";
        };
    }

    private String formatPriority(RepairPriority repairPriority) {

        if (repairPriority == null) {
            return "";
        }

        return switch (repairPriority) {
            case NORMAL -> "Normal";
            case URGENT -> "Urgent";
        };
    }

    private void setLabelValue(String value, Label label) {

        label.setText(Objects.requireNonNullElse(value, "---"));

    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {

        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}