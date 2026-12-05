package edu.retech.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class AllSparePartsController {

    @FXML
    private Label totalPartsLabel;

    @FXML
    private Label inStockLabel;

    @FXML
    private Label lowStockLabel;

    @FXML
    private Label outOfStockLabel;

    @FXML
    private Label partsSectionTitle;

    @FXML
    private Label partsSectionSubtitle;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> categoryFilterComboBox;

    @FXML
    private ComboBox<String> stockFilterComboBox;

    @FXML
    private TableView<?> sparePartsTable;

    @FXML
    private TableColumn<?, ?> partIdColumn;

    @FXML
    private TableColumn<?, ?> partNameColumn;

    @FXML
    private TableColumn<?, ?> categoryColumn;

    @FXML
    private TableColumn<?, ?> brandColumn;

    @FXML
    private TableColumn<?, ?> unitPriceColumn;

    @FXML
    private TableColumn<?, ?> availableQtyColumn;

    @FXML
    private TableColumn<?, ?> reorderLevelColumn;

    @FXML
    private TableColumn<?, ?> stockStatusColumn;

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
    private Button addPartButton;

    @FXML
    private Button clearFiltersButton;

    @FXML
    private void initialize() {

        // Temporary summary values
        totalPartsLabel.setText("0");
        inStockLabel.setText("0");
        lowStockLabel.setText("0");
        outOfStockLabel.setText("0");

        // Category options
        categoryFilterComboBox.getItems().addAll(
                "All Categories",
                "Displays",
                "Batteries",
                "Charging Parts",
                "Cameras",
                "Accessories",
                "Other"
        );
        categoryFilterComboBox.setValue("All Categories");

        // Stock status options
        stockFilterComboBox.getItems().addAll(
                "All Stock",
                "In Stock",
                "Low Stock",
                "Out of Stock"
        );
        stockFilterComboBox.setValue("All Stock");

        // Temporary pagination values
        showingCountLabel.setText("0 - 0");
        totalCountLabel.setText("0");
        currentPageLabel.setText("1");

        previousPageButton.setDisable(true);
        nextPageButton.setDisable(true);

        sparePartsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

    }

    // Used by DashboardController to display stock status screens
    public void setStockFilter(String stockStatus) {
        stockFilterComboBox.setValue(stockStatus);
        if (stockStatus.equals("All Stock")) {
            partsSectionTitle.setText("All Spare Parts");
            partsSectionSubtitle.setText(
                    "View and manage your spare parts inventory."
            );
        } else {
            partsSectionTitle.setText(stockStatus + " Parts");
            partsSectionSubtitle.setText(
                    "View spare parts with " + stockStatus.toLowerCase() + " status."
            );
        }
    }

    public void setAddPartNavigation(Runnable navigationAction) {
        addPartButton.setOnAction(event ->
                navigationAction.run()
        );
    }

}
