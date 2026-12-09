package edu.retech.controller;

import edu.retech.enums.RepairPriority;
import edu.retech.model.dto.CustomerDTO;
import edu.retech.model.dto.RepairDTO;
import edu.retech.model.dto.UserDTO;
import edu.retech.service.CustomerService;
import edu.retech.service.RepairService;
import edu.retech.service.UserService;
import edu.retech.service.impl.CustomerServiceImpl;
import edu.retech.service.impl.RepairServiceImpl;
import edu.retech.service.impl.UserServiceImpl;
import edu.retech.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public class NewRepairController {

    @FXML
    private Button cancelButton;

    @FXML
    private Button registerRepairButton;

    @FXML
    private ComboBox<CustomerDTO> customerComboBox;

    @FXML
    private ComboBox<String> deviceTypeComboBox;

    @FXML
    private TextField brandField;

    @FXML
    private TextField modelField;

    @FXML
    private TextField serialNumberField;

    @FXML
    private TextArea reportedIssueArea;

    @FXML
    private TextField accessoriesField;

    @FXML
    private DatePicker receivedDatePicker;

    @FXML
    private DatePicker expectedDatePicker;

    @FXML
    private ComboBox<String> priorityComboBox;

    @FXML
    private ComboBox<UserDTO> technicianComboBox;

    private final CustomerService customerService = new CustomerServiceImpl();

    private final UserService userService = new UserServiceImpl();

    private final RepairService repairService = new RepairServiceImpl();

    private Runnable cancelNavigation;

    private Runnable successNavigation;

    private static final Logger logger = Logger.getLogger(NewRepairController.class.getName());

    @FXML
    private void initialize() {

        loadActiveCustomers();

        loadActiveTechnicians();

        deviceTypeComboBox.getItems().addAll(
                "Smart Phone",
                "Laptop",
                "Desktop Computer",
                "Tablet",
                "Other"
        );

        priorityComboBox.getItems().addAll(
                "Normal",
                "Urgent"
        );
        priorityComboBox.setValue("Normal");

        receivedDatePicker.setValue(LocalDate.now());
        receivedDatePicker.setDisable(true);
    }

    private void loadActiveCustomers() {

        try {

            List<CustomerDTO> activeCustomers = customerService.findAllCustomers()
                    .stream()
                    .filter(
                            customerDTO ->
                                    Boolean.TRUE.equals(customerDTO.getActive())
                    ).toList();

            customerComboBox.getItems().addAll(
                    FXCollections.observableArrayList(activeCustomers)
            );

            customerComboBox.setPromptText("Select a customer");

            customerComboBox.setCellFactory(comboBox -> new ListCell<>() {

                @Override
                protected void updateItem(CustomerDTO customer, boolean empty) {

                    super.updateItem(customer, empty);
                    setText(empty || customer == null ? null : customer.getFullName());
                }

            });

            customerComboBox.setButtonCell(new ListCell<>() {

                @Override
                protected void updateItem(CustomerDTO customer, boolean empty) {

                    super.updateItem(customer, empty);
                    setText(empty || customer == null ? null : customer.getFullName());
                }

            });

        } catch (SQLException e) {
            showError("Unable to load customers from database.");
        }
    }

    private void loadActiveTechnicians() {

        try {

            List<UserDTO> activeTechnicians = userService.findActiveTechnicians();

            technicianComboBox.getItems().addAll(
                    FXCollections.observableArrayList(activeTechnicians)
            );

            technicianComboBox.setPromptText("Unassigned (Optional)");

            technicianComboBox.setCellFactory(comboBox -> new ListCell<>() {

                @Override
                protected void updateItem(UserDTO technician, boolean empty) {

                    super.updateItem(technician, empty);
                    setText(empty || technician == null ? null : technician.getFullName());
                }
            });

            technicianComboBox.setButtonCell(new ListCell<>() {

                @Override
                protected void updateItem(UserDTO technician, boolean empty) {
                    super.updateItem(technician, empty);

                    setText(empty || technician == null
                            ? null
                            : technician.getFullName());
                }
            });

        } catch (RuntimeException e) {
            showError("Unable to load technicians from database.");
        }
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleRegisterRepair() {

        try {

            CustomerDTO selectedCustomer = customerComboBox.getValue();

            if (selectedCustomer == null) {
                throw new IllegalArgumentException(
                        "Please select a customer."
                );
            }

            UserDTO currentUser = SessionManager.getCurrentUser();

            if (currentUser == null) {
                throw new IllegalStateException(
                        "Your session has expired. Please login again."
                );
            }

            UserDTO selectedTechnician = technicianComboBox.getValue();

            Integer technicianId = selectedTechnician == null ? null : selectedTechnician.getUserId();

            String selectedPriority = priorityComboBox.getValue();

            if (selectedPriority == null) {
                throw new IllegalArgumentException(
                        "Please select a repair priority."
                );
            }

            RepairPriority priority = RepairPriority.valueOf(
                    selectedPriority.toUpperCase(Locale.ROOT)
            );

            RepairDTO repairDTO = new RepairDTO(
                    selectedCustomer.getId(),
                    technicianId,
                    deviceTypeComboBox.getValue(),
                    brandField.getText(),
                    modelField.getText(),
                    serialNumberField.getText(),
                    reportedIssueArea.getText(),
                    null,
                    accessoriesField.getText(),
                    expectedDatePicker.getValue(),
                    priority
            );

            int changedBy = currentUser.getUserId();

            boolean isRegistered = repairService.registerRepair(
                    repairDTO,
                    changedBy
            );

            if (isRegistered) {

                showSuccess();

                if (successNavigation != null) {
                    successNavigation.run();
                }

            } else {

                showError("Failed to register repair. Please try again.");
            }

        } catch (IllegalArgumentException | IllegalStateException e) {

            showError(e.getMessage());

        } catch (SQLException e) {

            showError(
                    "A database error occurred while registering the repair."
            );

            logger.log(Level.SEVERE, "Failed to register repair.", e);

        }

    }

    public void setCancelNavigation(Runnable navigationAction) {
        this.cancelNavigation = navigationAction;
    }

    public void setSuccessNavigation(Runnable navigationAction) {
        this.successNavigation = navigationAction;
    }

    @FXML
    private void handleCancel() {

        if (cancelNavigation != null) {
            cancelNavigation.run();
        }
    }

    private void showSuccess() {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText("Repair registered successfully.");
        alert.showAndWait();
    }
}
