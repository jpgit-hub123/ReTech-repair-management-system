package edu.retech.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class AllRepairsController {

    @FXML
    public Button previewDetailsButton;

    @FXML
    public Label repairsSectionTitle;

    @FXML
    public Label repairsSectionSubtitle;

    @FXML
    private Label totalRepairsLabel;

    @FXML
    private Label receivedRepairsLabel;

    @FXML
    private Label inProgressRepairsLabel;

    @FXML
    private Label readyRepairsLabel;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> statusFilterComboBox;

    @FXML
    private TableView<?> repairsTable;

    @FXML
    private TableColumn<?, ?> repairIdColumn;

    @FXML
    private TableColumn<?, ?> customerColumn;

    @FXML
    private TableColumn<?, ?> deviceColumn;

    @FXML
    private TableColumn<?, ?> modelColumn;

    @FXML
    private TableColumn<?, ?> technicianColumn;

    @FXML
    private TableColumn<?, ?> receivedDateColumn;

    @FXML
    private TableColumn<?, ?> expectedDateColumn;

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
    private Button newRepairButton;

    @FXML
    private Button clearFiltersButton;

    @FXML
    private void initialize() {

        // Temporary summary values
        totalRepairsLabel.setText("0");
        receivedRepairsLabel.setText("0");
        inProgressRepairsLabel.setText("0");
        readyRepairsLabel.setText("0");

        // Temporary filter options
        statusFilterComboBox.getItems().addAll(
                "All Status",
                "Received",
                "Diagnosing",
                "In Progress",
                "Ready for Collection",
                "Collected",
                "Cancelled"
        );

        statusFilterComboBox.setValue("All Status");

        // Temporary pagination values
        showingCountLabel.setText("0 - 0");
        totalCountLabel.setText("0");
        currentPageLabel.setText("1");

        previousPageButton.setDisable(true);
        nextPageButton.setDisable(true);

        repairsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
    }

    public void setNewRepairNavigation(Runnable navigationOnAction) {
        newRepairButton.setOnAction(event ->
        {
            navigationOnAction.run();
        });
    }

    public void setRepairDetailsNavigation(Runnable navigationOnAction) {
        previewDetailsButton.setOnAction(event ->
        {
            navigationOnAction.run();
        });
    }

    public void setStatusFilter(String status) {
        statusFilterComboBox.setValue(status);
        if (status.equals("All Status")) {
            repairsSectionTitle.setText("All Repair Requests");
            repairsSectionSubtitle.setText(
                    "View and manage all registered repairs."
            );
        } else {
            repairsSectionTitle.setText(status + " Repairs");
            repairsSectionSubtitle.setText(
                    "View repair requests with " + status + " status."
            );
        }
    }

}
