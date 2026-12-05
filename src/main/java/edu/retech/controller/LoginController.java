package edu.retech.controller;

import edu.retech.enums.AuthenticationStatus;
import edu.retech.model.dto.AuthenticationResultDTO;
import edu.retech.model.dto.LoginDTO;
import edu.retech.model.dto.UserDTO;
import edu.retech.service.UserService;
import edu.retech.service.impl.UserServiceImpl;
import edu.retech.util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.util.prefs.Preferences;
import java.io.IOException;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LoginController {

    private static final Logger logger = Logger.getLogger(LoginController.class.getName());
    private final Preferences preferences = Preferences.userNodeForPackage(LoginController.class);

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField visiblePasswordField;

    @FXML
    private CheckBox showPasswordCheckBox;

    @FXML
    private CheckBox rememberMeCheckBox;

    @FXML
    private Label messageLabel;

    private final UserService userService = new UserServiceImpl();

    @FXML
    private void initialize() {
        String savedUsername = preferences.get("remembered_username", "");
        if (!savedUsername.isEmpty()) {
            usernameField.setText(savedUsername);
            rememberMeCheckBox.setSelected(true);
        }
    }

    @FXML
    private void handleShowPassword() {
        if (showPasswordCheckBox.isSelected()) {
            visiblePasswordField.setText(passwordField.getText());
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            visiblePasswordField.setVisible(true);
            visiblePasswordField.setManaged(true);
        } else {
            passwordField.setText(visiblePasswordField.getText());
            visiblePasswordField.setVisible(false);
            visiblePasswordField.setManaged(false);
            passwordField.setVisible(true);
            passwordField.setManaged(true);
        }
    }

    @FXML
    private void handleLogin() {
        messageLabel.setText("");
        String username = usernameField.getText().trim();
        String password = showPasswordCheckBox.isSelected() ? visiblePasswordField.getText() : passwordField.getText();
        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter your username and password.");
            return;
        }
        final AuthenticationResultDTO authenticationResult = userService.authenticate(new LoginDTO(username, password));
        AuthenticationStatus status = authenticationResult.getStatus();
        if (status == AuthenticationStatus.SUCCESS) {
            UserDTO loggedUser = authenticationResult.getUser();
            SessionManager.setCurrentUser(loggedUser);
            messageLabel.setText(authenticationResult.getMessage());
            if (rememberMeCheckBox.isSelected()) {
                preferences.put("remembered_username", username);
            } else {
                preferences.remove("remembered_username");
            }
            loadDashboard();
        } else {
            messageLabel.setText(authenticationResult.getMessage());
        }
    }

    private void loadDashboard() {
        try {
            Parent root = FXMLLoader.load(
                    Objects.requireNonNull(
                            getClass().getResource("/edu/retech/view/Dashboard.fxml")
                    )
            );
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setWidth(1300);
            stage.setHeight(750);
            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    Objects.requireNonNull(
                            getClass().getResource("/edu/retech/css/Dashboard.css")
                    ).toExternalForm()
            );
            stage.setScene(scene);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load dashboard.", e);
        }
    }

    @FXML
    private void handleBackToWelcome(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(
                    Objects.requireNonNull(getClass().getResource("/edu/retech/view/Welcome.fxml"))
            );
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setWidth(1000);
            stage.setHeight(650);
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }
}
