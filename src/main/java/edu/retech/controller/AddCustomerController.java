package edu.retech.controller;

import edu.retech.model.dto.CustomerDTO;
import edu.retech.service.CustomerService;
import edu.retech.service.impl.CustomerServiceImpl;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AddCustomerController {

    @FXML
    private TextField customerNameField;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField emailField;

    @FXML
    private TextArea addressField;

    private Runnable cancelNavigation;

    private static final Logger logger = Logger.getLogger(AddCustomerController.class.getName());

    private final CustomerService customerService = new CustomerServiceImpl();

    @FXML
    private void handleSave() {

        String fullName = customerNameField.getText();
        String phone = phoneField.getText();
        String email = emailField.getText();
        String address = addressField.getText();

        CustomerDTO customerDTO = new CustomerDTO(fullName, phone, email, address);

        try {
            boolean saved = customerService.saveCustomer(customerDTO);
            if (saved) {
                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        "Customer registered successfully."
                );
                clearForm();
            } else {
                showAlert(
                        Alert.AlertType.ERROR,
                        "Registration Failed",
                        "Unable to register customer."
                );
            }

        } catch (IllegalArgumentException e) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Customer Details",
                    e.getMessage()
            );
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to save customer.", e);
            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to save customer. Please try again."
            );
        }
    }

    private void clearForm() {
        customerNameField.clear();
        phoneField.clear();
        emailField.clear();
        addressField.clear();
        customerNameField.requestFocus();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setCancelNavigation(Runnable navigationOnAction) {
        this.cancelNavigation = navigationOnAction;
    }

    @FXML
    private void handleCancel() {
        if (cancelNavigation != null) {
            cancelNavigation.run();
        }
    }

}
