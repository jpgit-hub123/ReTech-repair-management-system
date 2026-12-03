package edu.retech.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.logging.Level;
import java.util.logging.Logger;
import java.io.IOException;
import java.util.Objects;

public class WelcomeController {

    private static final Logger logger = Logger.getLogger(WelcomeController.class.getName());

    @FXML
    private void handleGetStarted(ActionEvent event) {

        try {

            Parent root = FXMLLoader.load(
                    Objects.requireNonNull(getClass().getResource("/edu/retech/view/Login.fxml"))
            );

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setWidth(1200);
            stage.setHeight(750);
            stage.setScene(new Scene(root));

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }
}