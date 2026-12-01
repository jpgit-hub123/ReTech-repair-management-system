package edu.retech.controller;

import edu.retech.model.dto.AuthenticationResultDTO;
import edu.retech.model.dto.LoginDTO;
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

public class LoginController {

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

    @FXML
    private final UserService userService = new UserServiceImpl();

    @FXML
    private void handleShowPassword(ActionEvent event) {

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
    private void handleLogin(ActionEvent event) {

        String username = usernameField.getText().trim();
        String password = showPasswordCheckBox.isSelected() ? visiblePasswordField.getText() : passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter your username and password.");
            return;
        }

        final AuthenticationResultDTO authenticate = userService.authenticate(new LoginDTO(username, password));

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
            e.printStackTrace();
        }
    }

    @FXML
    public void handleJoinNow(ActionEvent event) {
        try {

            Parent root = FXMLLoader.load(
                    Objects.requireNonNull(getClass().getResource("/edu/retech/view/UserRegistration.fxml"))
            );

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setWidth(1200);
            stage.setHeight(750);
            stage.setScene(new Scene(root));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
