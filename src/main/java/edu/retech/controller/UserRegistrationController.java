package edu.retech.controller;

import edu.retech.enums.RoleName;
import edu.retech.model.dto.UserCreateDTO;
import edu.retech.service.UserService;
import edu.retech.service.impl.UserServiceImpl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UserRegistrationController {

    private static final Logger logger = Logger.getLogger(UserRegistrationController.class.getName());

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

    private final UserService userService = new UserServiceImpl();

    @FXML
    private void initialize() {

        roleComboBox.getItems().setAll(
                RoleName.RECEPTIONIST,
                RoleName.TECHNICIAN
        );

    }

    @FXML
    public void handleShowPassword() {
        if (showPasswordCheckBox.isSelected()) {
            visiblePasswordField.setText(passwordField.getText());
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            visiblePasswordField.setVisible(true);
            visiblePasswordField.setManaged(true);
            visibleConfirmPasswordField.setText(confirmPasswordField.getText());
            confirmPasswordField.setVisible(false);
            confirmPasswordField.setManaged(false);
            visibleConfirmPasswordField.setVisible(true);
            visibleConfirmPasswordField.setManaged(true);
        } else {
            passwordField.setText(visiblePasswordField.getText());
            visiblePasswordField.setVisible(false);
            visiblePasswordField.setManaged(false);
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            confirmPasswordField.setText(visibleConfirmPasswordField.getText());
            visibleConfirmPasswordField.setVisible(false);
            visibleConfirmPasswordField.setManaged(false);
            confirmPasswordField.setVisible(true);
            confirmPasswordField.setManaged(true);
        }
    }

    @FXML
    public void handleSignUp() {
        String fullName = firstNameField.getText().trim() + " " + lastNameField.getText().trim();
        String userName = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String pw = showPasswordCheckBox.isSelected() ? visiblePasswordField.getText() : passwordField.getText();
        String confirmPW = showPasswordCheckBox.isSelected() ? visibleConfirmPasswordField.getText() : confirmPasswordField.getText();
        RoleName roleName = roleComboBox.getValue();
        if (fullName.isBlank() || userName.isBlank() || email.isBlank() || pw.isBlank() || confirmPW.isBlank() ||
                roleName == null) {
            messageLabel.setText("Please fill in all fields with your details!");
            return;
        }
        if (!pw.equals(confirmPW)) {
            messageLabel.setText("Passwords do not match!");
            return;
        }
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
            messageLabel.setText("Your ReTech Account is created successfully!");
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
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            visiblePasswordField.setVisible(false);
            visiblePasswordField.setManaged(false);
            confirmPasswordField.setVisible(true);
            confirmPasswordField.setManaged(true);
            visibleConfirmPasswordField.setVisible(false);
            visibleConfirmPasswordField.setManaged(false);
        } else {
            messageLabel.setText("No current user!");
        }
    }

    public void handleBackToLogin(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(
                    Objects.requireNonNull(getClass().getResource("/edu/retech/view/Login.fxml"))
            );
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setWidth(1200);
            stage.setHeight(750);
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }
}
