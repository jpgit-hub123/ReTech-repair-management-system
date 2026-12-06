package edu.retech.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class AllPaymentsController {

    @FXML
    private Label totalPaymentsLabel;

    @FXML
    private Label cashPaymentsLabel;

    @FXML
    private Label cardPaymentsLabel;

    @FXML
    private Label totalCollectedLabel;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> paymentMethodComboBox;

    @FXML
    private DatePicker paymentDatePicker;

    @FXML
    private TableView<?> paymentsTable;

    @FXML
    private TableColumn<?, ?> paymentIdColumn;

    @FXML
    private TableColumn<?, ?> invoiceIdColumn;

    @FXML
    private TableColumn<?, ?> customerColumn;

    @FXML
    private TableColumn<?, ?> paymentDateColumn;

    @FXML
    private TableColumn<?, ?> paymentMethodColumn;

    @FXML
    private TableColumn<?, ?> amountColumn;

    @FXML
    private TableColumn<?, ?> receivedByColumn;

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
    private Button clearFiltersButton;


    @FXML
    private void initialize() {

        // Temporary summary values
        totalPaymentsLabel.setText("0");
        cashPaymentsLabel.setText("0");
        cardPaymentsLabel.setText("0");
        totalCollectedLabel.setText("Rs. 0.00");

        // Payment method options
        paymentMethodComboBox.getItems().addAll(
                "All Methods",
                "Cash",
                "Card"
        );
        paymentMethodComboBox.setValue("All Methods");

        // Temporary pagination values
        showingCountLabel.setText("0 - 0");
        totalCountLabel.setText("0");
        currentPageLabel.setText("1");

        previousPageButton.setDisable(true);
        nextPageButton.setDisable(true);

        paymentsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
    }
}
