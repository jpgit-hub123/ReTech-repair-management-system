package edu.retech.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class AllCustomersController {

    @FXML
    private Label totalCustomersLabel;

    @FXML
    private Label newCustomersLabel;

    @FXML
    private Label activeCustomersLabel;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> statusFilterComboBox;

    @FXML
    private TableView<?> customersTable;

    @FXML
    private TableColumn<?, ?> customerIdColumn;

    @FXML
    private TableColumn<?, ?> customerNameColumn;

    @FXML
    private TableColumn<?, ?> phoneColumn;

    @FXML
    private TableColumn<?, ?> emailColumn;

    @FXML
    private TableColumn<?, ?> addressColumn;

    @FXML
    private TableColumn<?, ?> statusColumn;

    @FXML
    private TableColumn<?, ?> actionsColumn;

    @FXML
    private Label showingCountLabel;

    @FXML
    private Label totalCountLabel;

    @FXML
    private Button previousPageButton;

    @FXML
    private Button nextPageButton;

    @FXML
    private Label currentPageLabel;

    @FXML
    private Button addCustomerButton;

    @FXML
    private Button clearFiltersButton;

    @FXML
    private void initialize() {

        customersTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        totalCustomersLabel.setText("0");
        newCustomersLabel.setText("0");
        activeCustomersLabel.setText("0");

        showingCountLabel.setText("0 - 0");
        totalCountLabel.setText("0");
        currentPageLabel.setText("1");

        statusFilterComboBox.getItems().addAll(
                "All Status",
                "Active",
                "Inactive"
        );

        statusFilterComboBox.setValue("All Status");

        previousPageButton.setDisable(true);
        nextPageButton.setDisable(true);
    }
}
