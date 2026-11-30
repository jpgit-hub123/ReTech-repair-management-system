package edu.retech.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class WelcomeController {

    @FXML
    private void handleGetStarted(ActionEvent event) {

        try {

            Parent root = FXMLLoader.load(
                    Objects.requireNonNull(getClass().getResource("/edu/retech/view/Login.fxml"))
            );

            final Object source = event.getSource();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setWidth(1200);
            stage.setHeight(750);
            stage.setScene(new Scene(root));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
