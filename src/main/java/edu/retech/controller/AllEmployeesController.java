package edu.retech.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class AllEmployeesController {

    @FXML
    public Button previewDetailsButton;

    @FXML
    private Label totalEmployeesLabel;

    @FXML
    private Label administratorsLabel;

    @FXML
    private Label receptionistsLabel;

    @FXML
    private Label techniciansLabel;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> roleFilterComboBox;

    @FXML
    private ComboBox<String> statusFilterComboBox;

    @FXML
    private TableView<?> employeesTable;

    @FXML
    private TableColumn<?, ?> employeeIdColumn;

    @FXML
    private TableColumn<?, ?> employeeNameColumn;

    @FXML
    private TableColumn<?, ?> usernameColumn;

    @FXML
    private TableColumn<?, ?> emailColumn;

    @FXML
    private TableColumn<?, ?> roleColumn;

    @FXML
    private TableColumn<?, ?> statusColumn;

    @FXML
    private TableColumn<?, ?> actionsColumn;

    @FXML
    private Label showingCountLabel;

    @FXML
    private Label totalCountLabel;

    @FXML
    private Label currentPageLabel;

    @FXML
    private Button previousPageButton;

    @FXML
    private Button nextPageButton;

    @FXML
    private Button addEmployeePageButton;

    @FXML
    private Button clearFiltersButton;

    @FXML
    private void initialize() {

        // Temporary summary values
        totalEmployeesLabel.setText("0");
        administratorsLabel.setText("0");
        receptionistsLabel.setText("0");
        techniciansLabel.setText("0");

        // Role options
        roleFilterComboBox.getItems().addAll(
                "All Roles",
                "ADMIN",
                "RECEPTIONIST",
                "TECHNICIAN"
        );
        roleFilterComboBox.setValue("All Roles");

        // Account status options
        statusFilterComboBox.getItems().addAll(
                "All Status",
                "Active",
                "Inactive"
        );
        statusFilterComboBox.setValue("All Status");

        // Pagination
        showingCountLabel.setText("0 - 0");
        totalCountLabel.setText("0");
        currentPageLabel.setText("1");

        previousPageButton.setDisable(true);
        nextPageButton.setDisable(true);

        employeesTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
    }

    public void setAddEmployeeNavigation(Runnable navigationAction) {
        addEmployeePageButton.setOnAction(event ->
                navigationAction.run()
        );
    }

    public void setEmployeeDetailsNavigation(Runnable navigationAction) {
        previewDetailsButton.setOnAction(event ->
                navigationAction.run()
        );

    }
}
