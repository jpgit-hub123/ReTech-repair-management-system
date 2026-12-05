package edu.retech.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;

public class NewRepairController {

    @FXML
    public Button cancelButton;

    @FXML
    public Button registerRepairButton;

    @FXML
    private ComboBox<String> customerComboBox;

    @FXML
    private ComboBox<String> deviceTypeComboBox;

    @FXML
    private TextField brandField;

    @FXML
    private TextField modelField;

    @FXML
    private TextField serialNumberField;

    @FXML
    private TextArea reportedIssueArea;

    @FXML
    private TextField accessoriesField;

    @FXML
    private DatePicker receivedDatePicker;

    @FXML
    private DatePicker expectedDatePicker;

    @FXML
    private ComboBox<String> priorityComboBox;

    @FXML
    private ComboBox<String> technicianComboBox;


    @FXML
    private void initialize() {

        // Temporary customer options for UI testing
        customerComboBox.getItems().addAll(
                "CUS-001 - Nimal Perera",
                "CUS-002 - Kasun Silva",
                "CUS-003 - Ayesha Fernando"
        );

        // Device types
        deviceTypeComboBox.getItems().addAll(
                "Smart Phone",
                "Laptop",
                "Desktop Computer",
                "Tablet",
                "Other"
        );

        // Priority options
        priorityComboBox.getItems().addAll(
                "Normal",
                "Urgent"
        );
        priorityComboBox.setValue("Normal");

        // Temporary technician options
        technicianComboBox.getItems().addAll(
                "Unassigned",
                "Technician A",
                "Technician B"
        );

        technicianComboBox.setValue("Unassigned");

        // Default received date
        receivedDatePicker.setValue(LocalDate.now());
    }
}
