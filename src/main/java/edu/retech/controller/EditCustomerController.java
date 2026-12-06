package edu.retech.controller;

import edu.retech.model.dto.CustomerDTO;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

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

}
