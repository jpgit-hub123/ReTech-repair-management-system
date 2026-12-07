package edu.retech.controller;

import edu.retech.model.dto.CustomerDTO;

import edu.retech.service.CustomerService;
import edu.retech.service.impl.CustomerServiceImpl;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EditCustomerController {

    @FXML
    private Label customerIdLabel;

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField phoneNumberField;

    @FXML
    private TextField emailField;

    @FXML
    private TextArea addressField;

    private CustomerDTO customer;

    private Runnable cancelNavigation;

    private static final Logger logger = Logger.getLogger(EditCustomerController.class.getName());

    private final CustomerService customerService = new CustomerServiceImpl();

    private Consumer<CustomerDTO> customerDetailsNavigation;

    public void setCustomer(CustomerDTO customer) {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer information cannot be null."
            );
        }

        this.customer = customer;

        customerIdLabel.setText("Customer ID: " + customer.getId());
        fullNameField.setText(customer.getFullName());
        phoneNumberField.setText(customer.getPhoneNumber());
        emailField.setText(customer.getEmail() == null ? "" : customer.getEmail());
        addressField.setText(customer.getAddress() == null ? "" : customer.getAddress());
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

    @FXML
    private void handleSave() {

        if (customer == null) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    "Customer information is not available."
            );
            return;
        }

        CustomerDTO updatedCustomer = new CustomerDTO(
                customer.getId(),
                fullNameField.getText(),
                phoneNumberField.getText(),
                emailField.getText(),
                addressField.getText()
        );

        updatedCustomer.setActive(customer.getActive());
        updatedCustomer.setCreatedAt(customer.getCreatedAt());

        try {
            boolean updated = customerService.updateCustomer(updatedCustomer);
            if (updated) {
                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        "Customer details updated successfully."
                );
                if (customerDetailsNavigation != null) {
                    customerDetailsNavigation.accept(updatedCustomer);
                }

            } else {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Update Failed",
                        "Unable to update customer details."
                );
            }

        } catch (IllegalArgumentException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Customer Details",
                    e.getMessage()
            );

        } catch (SQLException e) {

            logger.log(
                    Level.SEVERE,
                    "Failed to update customer.",
                    e
            );

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to update customer. Please try again."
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

    public void setCustomerDetailsNavigation(Consumer<CustomerDTO> navigationAction) {
        this.customerDetailsNavigation = navigationAction;
    }
}
