package edu.retech.controller;

import edu.retech.enums.RepairPriority;
import edu.retech.model.dto.RepairDetailsDTO;
import edu.retech.model.dto.UpdateRepairDTO;
import edu.retech.model.dto.UserDTO;
import edu.retech.service.RepairService;
import edu.retech.service.UserService;
import edu.retech.service.impl.RepairServiceImpl;
import edu.retech.service.impl.UserServiceImpl;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EditRepairController {

    @FXML
    private Button saveChangesButton;

    @FXML
    private ComboBox<RepairPriority> priorityComboBox;

    @FXML
    private ComboBox<UserDTO> technicianComboBox;

    @FXML
    private TextField brandField;

    @FXML
    private TextField modelField;

    @FXML
    private TextField serialNumberField;

    @FXML
    private TextArea reportedIssueArea;

    @FXML
    private TextArea diagnosisArea;

    @FXML
    private TextField accessoriesField;

    @FXML
    private Label receivedDateLabel;

    @FXML
    private DatePicker expectedDatePicker;

    @FXML
    private Label repairIdLabel;

    @FXML
    private Label currentStatusLabel;

    @FXML
    private Label customerNameLabel;

    @FXML
    private Label customerPhoneLabel;

    @FXML
    private ComboBox<String> deviceTypeComboBox;

    private int repairId;

    private Runnable backAndCancelNavigation;

    private static final Logger logger = Logger.getLogger(EditRepairController.class.getName());

    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US);

    private final RepairService repairService = new RepairServiceImpl();

    private final UserService userService = new UserServiceImpl();

    @FXML
    public void handleCancel() {
        if (backAndCancelNavigation != null) {
            backAndCancelNavigation.run();
        }
    }

    @FXML
    public void handleSaveChanges() {

        try {
            UserDTO selectedTechnician = technicianComboBox.getValue();

            UpdateRepairDTO updateRepairDTO = new UpdateRepairDTO(
                    repairId,
                    deviceTypeComboBox.getValue(),
                    emptyToNull(brandField.getText()),
                    emptyToNull(modelField.getText()),
                    emptyToNull(serialNumberField.getText()),
                    emptyToNull(reportedIssueArea.getText()),
                    emptyToNull(diagnosisArea.getText()),
                    emptyToNull(accessoriesField.getText()),
                    expectedDatePicker.getValue(),
                    priorityComboBox.getValue(),
                    selectedTechnician == null ? null : selectedTechnician.getUserId()
            );

            boolean isUpdated = repairService.updateRepair(updateRepairDTO);

            if (isUpdated) {
                showSaveAlert(
                        Alert.AlertType.INFORMATION,
                        "Repair Updated",
                        "Repair details have been updated successfully."
                );
                if (backAndCancelNavigation != null) {
                    backAndCancelNavigation.run();
                }

            } else {
                showSaveAlert(
                        Alert.AlertType.WARNING,
                        "Update Failed",
                        "Unable to update the repair. The repair record may no longer exist."
                );
            }

        } catch (IllegalArgumentException e) {
            showSaveAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Input",
                    e.getMessage()
            );

        } catch (IllegalStateException e) {
            logger.log(Level.SEVERE, "Failed to update repair.", e);

            showSaveAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "An unexpected error occurred while updating the repair."
            );
        }
    }

    private String emptyToNull(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private void showSaveAlert(Alert.AlertType alertType, String title, String message) {

        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setBackAndCancelButtonNavigation(Runnable navigationAction) {
        this.backAndCancelNavigation = navigationAction;
    }

    public void setRepairId(int repairId) {
        this.repairId = repairId;
        loadRepairDetails();
    }

    private void loadRepairDetails() {
        try {

            RepairDetailsDTO repairDTO = repairService.findRepairById(repairId);

            if (repairDTO != null) {
                populateFields(repairDTO);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to load repair details.", e);
        }
    }

    private void populateFields(RepairDetailsDTO repairDTO) throws SQLException {

        repairIdLabel.setText("REPAIR ID: " + repairDTO.getRepairId());

        currentStatusLabel.setText(repairDTO.getRepairStatus().name());

        customerNameLabel.setText(repairDTO.getCustomerName());

        customerPhoneLabel.setText(repairDTO.getCustomerPhone());

        deviceTypeComboBox.getItems().addAll(
                "Smart Phone",
                "Laptop",
                "Desktop Computer",
                "Tablet",
                "Other"
        );

        deviceTypeComboBox.setValue(repairDTO.getDeviceType());

        brandField.setText(repairDTO.getBrand());

        modelField.setText(checkNullOrHoldValue(repairDTO.getModel()));

        serialNumberField.setText(checkNullOrHoldValue(repairDTO.getSerialNumber()));

        reportedIssueArea.setText(repairDTO.getReportedIssue());

        diagnosisArea.setText(checkNullOrHoldValue(repairDTO.getDiagnosis()));

        accessoriesField.setText(checkNullOrHoldValue(repairDTO.getAccessories()));

        receivedDateLabel.setText(repairDTO.getReceivedDate().format(dateFormatter));

        expectedDatePicker.setValue(repairDTO.getExpectedCompletionDate());

        priorityComboBox.getItems().addAll(
                RepairPriority.NORMAL,
                RepairPriority.URGENT
        );

        priorityComboBox.setValue(repairDTO.getRepairPriority());

        populateTechnicianComboBox(repairDTO.getTechnicianId());

    }

    private String checkNullOrHoldValue(String value) {
        if (value == null) {
            return "Not provided";
        }
        return value;
    }

    private void populateTechnicianComboBox(Integer currentTechnicianId) {

        try {
            List<UserDTO> activeTechnicians =  new ArrayList<>(userService.findActiveTechnicians());

            UserDTO assignedTechnician = null;

            if (currentTechnicianId != null && currentTechnicianId > 0) {

                assignedTechnician = activeTechnicians.stream().
                        filter(
                                technician ->
                                        Objects.equals(
                                                technician.getUserId(), currentTechnicianId
                                        )
                        )
                        .findFirst()
                        .orElse(null);

                if (assignedTechnician == null) {

                    assignedTechnician = userService.findById(currentTechnicianId)
                            .filter(user ->
                                    "TECHNICIAN".equalsIgnoreCase(user.getRoleName().name()))
                            .orElse(null);

                    if (assignedTechnician != null) {
                        activeTechnicians.add(assignedTechnician);
                    }
                }
            }

            activeTechnicians.sort(
                    Comparator.comparing(
                            UserDTO::getFullName,
                            String.CASE_INSENSITIVE_ORDER
                    )
            );

            technicianComboBox.setItems(
                    FXCollections.observableArrayList(activeTechnicians)
            );

            technicianComboBox.setConverter(new StringConverter<>() {

                @Override
                public String toString(UserDTO user) {

                    if (user == null) {
                        return "";
                    }

                    return user.isActive()
                            ? user.getFullName()
                            : user.getFullName() + " (Inactive)";
                }

                @Override
                public UserDTO fromString(String value) {
                    return null;
                }
            });

            if (assignedTechnician != null) {
                technicianComboBox.setValue(assignedTechnician);
            } else {
                technicianComboBox.getSelectionModel().clearSelection();
            }

        } catch (Exception e) {
            logger.log(
                    Level.SEVERE,
                    "Failed to load technicians.",
                    e
            );
        }
    }

}
