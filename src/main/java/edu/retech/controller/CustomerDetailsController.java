package edu.retech.controller;

import edu.retech.model.dto.CustomerDTO;

import edu.retech.service.CustomerService;
import edu.retech.service.impl.CustomerServiceImpl;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CustomerDetailsController {

    @FXML
    private Label customerNameLabel;

    @FXML
    private Label customerIdLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Label fullNameLabel;

    @FXML
    private Label phoneLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label addressLabel;

    @FXML
    private Label createdAtLabel;

    @FXML
    private Button backButton;

    @FXML
    private Button statusToggleButton;

    private Runnable backNavigation;

    private CustomerDTO customer;

    private Consumer<CustomerDTO> editNavigation;

    private static final Logger logger = Logger.getLogger(CustomerDetailsController.class.getName());

    private final CustomerService customerService = new CustomerServiceImpl();

    public void setCustomer(CustomerDTO customer) {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer information cannot be null."
            );
        }

        this.customer = customer;

        customerNameLabel.setText(customer.getFullName());
        customerIdLabel.setText("Customer ID: " + customer.getId());
        fullNameLabel.setText(customer.getFullName());
        phoneLabel.setText(customer.getPhoneNumber());
        emailLabel.setText(displayValue(customer.getEmail()));
        addressLabel.setText(displayValue(customer.getAddress()));
        updateStatusDisplay();

        if (customer.getCreatedAt() != null) {
            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern(
                            "dd MMM yyyy, hh:mm a",
                            Locale.ENGLISH
                    );
            createdAtLabel.setText(customer.getCreatedAt().format(formatter));
        } else {
            createdAtLabel.setText("—");
        }
    }
    private String displayValue(String value) {
        return value == null || value.isBlank() ? "Not provided" : value;
    }

    public void setBackNavigation(Runnable navigationAction) {
        this.backNavigation = navigationAction;
    }

    @FXML
    private void handleBack() {
        if (backNavigation != null) {
            backNavigation.run();
        }
    }

    public void setEditNavigation(Consumer<CustomerDTO> navigation) {
        this.editNavigation = navigation;
    }


    @FXML
    private void handleEdit() {
        if (customer != null && editNavigation != null) {
            editNavigation.accept(customer);
        }
    }

    private void updateStatusDisplay() {

        if (customer.getActive()) {

            statusLabel.setText("Active");
            statusLabel.getStyleClass().remove("inactive-status-badge");

            if (!statusLabel.getStyleClass().contains("status-badge")) {
                statusLabel.getStyleClass().add("status-badge");
            }

            statusToggleButton.setText("Deactivate");
            statusToggleButton.getStyleClass().remove("success-button");

            if (!statusToggleButton.getStyleClass().contains("danger-button")) {
                statusToggleButton.getStyleClass().add("danger-button");
            }

        } else {

            statusLabel.setText("Inactive");

            statusLabel.getStyleClass().remove("status-badge");
            if (!statusLabel.getStyleClass().contains("inactive-status-badge")) {
                statusLabel.getStyleClass().add("inactive-status-badge");
            }

            statusToggleButton.setText("Activate");

            statusToggleButton.getStyleClass().remove("danger-button");
            if (!statusToggleButton.getStyleClass().contains("success-button")) {
                statusToggleButton.getStyleClass().add("success-button");
            }
        }
    }

    @FXML
    private void handleToggleStatus() {

        if (customer == null) {
            return;
        }

        boolean newStatus = !customer.getActive();
        String action = newStatus ? "Activate" : "Deactivate";

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Status Change");
        confirmation.setHeaderText(
                newStatus ? "Activate Customer?" : "Deactivate Customer?"
        );
        confirmation.setContentText(
                "Are you sure you want to " + action
                        + " " + customer.getFullName() + "?"
        );
        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }

        try {
            boolean updated = customerService.updateCustomerStatus(customer.getId(), newStatus);

            if (updated) {
                customer.setActive(newStatus);
                updateStatusDisplay();
                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        "Customer has been " + action + "d successfully."
                );
            } else {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Update Failed",
                        "Customer record could not be found."
                );
            }
        } catch (IllegalArgumentException e) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Request",
                    e.getMessage()
            );
        } catch (SQLException e) {
            logger.log(
                    Level.SEVERE,
                    "Failed to update customer status.",
                    e
            );

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to update customer status. Please try again."
            );
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
