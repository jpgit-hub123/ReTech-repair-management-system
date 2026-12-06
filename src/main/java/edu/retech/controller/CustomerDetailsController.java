package edu.retech.controller;

import edu.retech.model.dto.CustomerDTO;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;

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

    private Runnable backNavigation;

    private CustomerDTO customer;

    private Consumer<CustomerDTO> editNavigation;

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
        statusLabel.setText(customer.getActive() ? "Active" : "Inactive");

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
}
