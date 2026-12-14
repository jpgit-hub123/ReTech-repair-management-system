package edu.retech.controller;

import edu.retech.enums.RepairStatus;
import edu.retech.model.dto.UpdateRepairStatusDTO;
import edu.retech.service.RepairStatusHistoryService;
import edu.retech.service.impl.RepairStatusHistoryServiceImpl;
import edu.retech.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UpdateRepairStatusController {

    @FXML
    private Label currentStatusLabel;

    @FXML
    private ComboBox<RepairStatus> statusComboBox;

    @FXML
    private TextArea remarksTextArea;

    @FXML
    private Button updateButton;

    @FXML
    private Button cancelButton;

    private int repairId;

    private RepairStatus currentStatus;

    private static final Logger logger = Logger.getLogger(UpdateRepairStatusController.class.getName());

    private Runnable onStatusUpdated;

    private final RepairStatusHistoryService repairStatusHistoryService = new RepairStatusHistoryServiceImpl();

    @FXML
    private void initialize() {

        statusComboBox.setItems(FXCollections.observableArrayList(RepairStatus.values()));

        statusComboBox.setConverter(new StringConverter<>() {

            @Override
            public String toString(RepairStatus status) {
                if (status == null) {
                    return "";
                }

                String text = status.name()
                        .toLowerCase(Locale.ROOT)
                        .replace('_', ' ');

                return Character.toUpperCase(text.charAt(0))
                        + text.substring(1);
            }

            @Override
            public RepairStatus fromString(String string) {
                return null;
            }
        });
    }

    public void setRepairData(int repairId, RepairStatus currentStatus) {

        this.repairId = repairId;
        this.currentStatus = currentStatus;

        currentStatusLabel.setText(statusComboBox.getConverter().toString(currentStatus));

        statusComboBox.getItems().remove(currentStatus);
    }

    @FXML
    private void handleCancel() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleUpdate() {

        RepairStatus newStatus = statusComboBox.getValue();

        if (newStatus == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select a new repair status."
            );
            return;
        }

        if (SessionManager.getCurrentUser() == null) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Session Error",
                    "Unable to identify the current user."
            );
            return;
        }

        int changedBy = SessionManager.getCurrentUser().getUserId();

        String remarks = remarksTextArea.getText();

        UpdateRepairStatusDTO updateRepairStatusDTO = new UpdateRepairStatusDTO(
                repairId,
                currentStatus,
                newStatus,
                changedBy,
                remarks
        );

        try {

            int result = repairStatusHistoryService.updateRepairStatus(updateRepairStatusDTO);

            if (result == 1) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Status Updated",
                        "Repair status has been updated successfully."
                );

                if (onStatusUpdated != null) {
                    onStatusUpdated.run();
                }

                closeDialog();

            } else {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Repair Not Found",
                        "The selected repair could not be found."
                );
            }

        } catch (IllegalArgumentException e) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Status Change",
                    e.getMessage()
            );

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to update repair status.", e);

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Failed to update repair status. Please try again."
            );
        }
    }

    public void setOnStatusUpdated(Runnable onStatusUpdated) {
        this.onStatusUpdated = onStatusUpdated;
    }

    private void closeDialog() {
        Stage stage = (Stage) updateButton.getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
