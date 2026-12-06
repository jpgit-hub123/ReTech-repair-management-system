package edu.retech.controller;

import edu.retech.enums.RoleName;
import edu.retech.model.dto.UserCreateDTO;
import edu.retech.service.UserService;
import edu.retech.service.impl.UserServiceImpl;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class UserRegistrationController {

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField usernameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField visiblePasswordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private TextField visibleConfirmPasswordField;

    @FXML
    private CheckBox showPasswordCheckBox;

    @FXML
    private ComboBox<RoleName> roleComboBox;

    @FXML
    private Label messageLabel;

    @FXML
    private Button cancelButton;

    private final UserService userService = new UserServiceImpl();

    @FXML
    private void initialize() {

        roleComboBox.getItems().setAll(
                RoleName.RECEPTIONIST,
                RoleName.TECHNICIAN
        );

    }

    // Show / Hide Password
    @FXML
    public void handleShowPassword() {

        if (showPasswordCheckBox.isSelected()) {

            visiblePasswordField.setText(
                    passwordField.getText()
            );

            passwordField.setVisible(false);
            passwordField.setManaged(false);

            visiblePasswordField.setVisible(true);
            visiblePasswordField.setManaged(true);


            visibleConfirmPasswordField.setText(
                    confirmPasswordField.getText()
            );

            confirmPasswordField.setVisible(false);
            confirmPasswordField.setManaged(false);

            visibleConfirmPasswordField.setVisible(true);
            visibleConfirmPasswordField.setManaged(true);

        } else {

            passwordField.setText(
                    visiblePasswordField.getText()
            );

            visiblePasswordField.setVisible(false);
            visiblePasswordField.setManaged(false);

            passwordField.setVisible(true);
            passwordField.setManaged(true);


            confirmPasswordField.setText(
                    visibleConfirmPasswordField.getText()
            );

            visibleConfirmPasswordField.setVisible(false);
            visibleConfirmPasswordField.setManaged(false);

            confirmPasswordField.setVisible(true);
            confirmPasswordField.setManaged(true);

        }

    }

    // Employee Registration
    @FXML
    public void handleSignUp() {

        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String fullName = firstName + " " + lastName;
        String userName = usernameField.getText().trim();
        String email = emailField.getText().trim();

        String pw = showPasswordCheckBox.isSelected() ? visiblePasswordField.getText() : passwordField.getText();

        String confirmPW = showPasswordCheckBox.isSelected() ? visibleConfirmPasswordField.getText()
                : confirmPasswordField.getText();

        RoleName roleName = roleComboBox.getValue();

        // Required Field Validation
        if (firstName.isBlank()
                || lastName.isBlank()
                || userName.isBlank()
                || email.isBlank()
                || pw.isBlank()
                || confirmPW.isBlank()
                || roleName == null) {

            messageLabel.setText(
                    "Please fill in all required fields."
            );

            return;
        }

        // Password Confirmation
        if (!pw.equals(confirmPW)) {
            messageLabel.setText(
                    "Passwords do not match!"
            );
            return;
        }

        // Create Employee Account
        boolean isCreated = userService.createUser(
                new UserCreateDTO(
                        fullName,
                        userName,
                        email,
                        pw,
                        roleName
                )
        );

        if (isCreated) {
            messageLabel.setText(
                    "Employee account created successfully!"
            );

            // Clear form fields
            firstNameField.clear();
            lastNameField.clear();
            usernameField.clear();
            emailField.clear();
            passwordField.clear();
            visiblePasswordField.clear();
            confirmPasswordField.clear();
            visibleConfirmPasswordField.clear();

            showPasswordCheckBox.setSelected(false);
            roleComboBox.getSelectionModel().clearSelection();

            // Restore password fields
            passwordField.setVisible(true);
            passwordField.setManaged(true);

            visiblePasswordField.setVisible(false);
            visiblePasswordField.setManaged(false);

            confirmPasswordField.setVisible(true);
            confirmPasswordField.setManaged(true);

            visibleConfirmPasswordField.setVisible(false);
            visibleConfirmPasswordField.setManaged(false);

        } else {

            messageLabel.setText(
                    "Unable to create employee account."
            );
        }
    }

    // Navigation back to All Employees
    public void setCancelNavigation(Runnable navigationAction) {
        cancelButton.setOnAction(event ->
                navigationAction.run()
        );
    }
}
