package edu.retech.controller;

import edu.retech.model.dto.SparePartDTO;
import edu.retech.service.SparePartService;
import edu.retech.service.impl.SparePartServiceImpl;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class AllSparePartsController {

    private static final Logger logger = Logger.getLogger(AllSparePartsController.class.getName());

    private static final int PAGE_SIZE = 10;

    private final SparePartService sparePartService = new SparePartServiceImpl();

    private List<SparePartDTO> allSpareParts = new ArrayList<>();

    private List<SparePartDTO> filteredSpareParts = new ArrayList<>();

    private int currentPage = 1;

    private Runnable addPartNavigation;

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
    private TableView<SparePartDTO> sparePartsTable;

    @FXML
    private TableColumn<SparePartDTO, Integer> partIdColumn;

    @FXML
    private TableColumn<SparePartDTO, String> partNameColumn;

    @FXML
    private TableColumn<SparePartDTO, String> categoryColumn;

    @FXML
    private TableColumn<SparePartDTO, String> brandColumn;

    @FXML
    private TableColumn<SparePartDTO, String> unitPriceColumn;

    @FXML
    private TableColumn<SparePartDTO, Integer> availableQtyColumn;

    @FXML
    private TableColumn<SparePartDTO, Integer> reorderLevelColumn;

    @FXML
    private TableColumn<SparePartDTO, String> stockStatusColumn;

    @FXML
    private TableColumn<SparePartDTO, SparePartDTO> actionsColumn;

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

    private Consumer<SparePartDTO> editPartNavigation;

    @FXML
    private void initialize() {

        sparePartsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        configureTableColumns();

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

        stockFilterComboBox.getItems().addAll(
                "All Stock",
                "In Stock",
                "Low Stock",
                "Out of Stock"
        );

        stockFilterComboBox.setValue("All Stock");

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> applyFilters()
        );

        categoryFilterComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> applyFilters()
        );

        stockFilterComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> applyFilters()
        );

        previousPageButton.setOnAction(event -> previousPage());

        nextPageButton.setOnAction(event -> nextPage());

        clearFiltersButton.setOnAction(
                event -> clearFilters()
        );

        addPartButton.setOnAction(event -> {

            if (addPartNavigation != null) {
                addPartNavigation.run();
            }
        });

        showingCountLabel.setText("0 - 0");
        totalCountLabel.setText("0");
        currentPageLabel.setText("1");

        loadSpareParts();
    }

    private void configureTableColumns() {
        partIdColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getPartId()
                )
        );
        partNameColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        data.getValue().getPartName()
                )
        );
        categoryColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        data.getValue().getCategory()
                )
        );
        brandColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        displayValue(data.getValue().getBrand())
                )
        );
        unitPriceColumn.setCellValueFactory(data -> {
            BigDecimal price = data.getValue().getUnitPrice();
            String formattedPrice = price == null
                    ? "—"
                    : String.format(Locale.US, "LKR %,.2f", price);
            return new ReadOnlyStringWrapper(formattedPrice);
        });
        availableQtyColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getQuantity()
                )
        );
        reorderLevelColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getReorderLevel()
                )
        );
        stockStatusColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        getStockStatus(data.getValue())
                )
        );
        actionsColumn.setMinWidth(150);
        actionsColumn.setPrefWidth(170);
        actionsColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(
                data.getValue()
        ));
        actionsColumn.setCellFactory(
                column -> new TableCell<>() {
                    private final Button editButton = new Button("Edit");
                    private final Button deleteButton = new Button("Delete");
                    private final HBox actionButtons = new HBox(
                            8,
                            editButton,
                            deleteButton
                    );
                    {
                        actionButtons.setAlignment(Pos.CENTER);
                    }
                    {
                        editButton.getStyleClass().add("edit-button");
                        editButton.setOnAction(
                                event -> {
                                    SparePartDTO selectedSparePart = getItem();
                                    if (selectedSparePart != null && editPartNavigation != null) {
                                        editPartNavigation.accept(selectedSparePart);
                                    }
                                }
                        );

                        deleteButton.getStyleClass().add("delete-button");
                        deleteButton.setOnAction(event -> {
                            SparePartDTO selectedSparePart = getItem();
                            if (selectedSparePart != null) {
                                handleDeleteSparePart(selectedSparePart);
                            }
                        });
                    }
                    @Override
                    protected void updateItem(SparePartDTO sparePartDTO, boolean empty) {
                        super.updateItem(sparePartDTO, empty);

                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(actionButtons);
                        }
                    }
                }
        );
    }

    private void handleDeleteSparePart(SparePartDTO selectedSparePart) {

        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Confirm Deletion");
        confirmationAlert.setHeaderText("Delete Spare Part?");
        confirmationAlert.setContentText(
                "Are you sure you want to delete \"" + selectedSparePart.getPartName() + " [ID:" +
                        selectedSparePart.getPartId() + "]\"?\n\nThis action cannot be undone."
        );
        ButtonType buttonType = confirmationAlert.showAndWait().orElse(ButtonType.CANCEL);

        if (buttonType == ButtonType.OK) {
            try {
                boolean isDeleted = sparePartService.deleteSparePart(selectedSparePart.getPartId());

                if (isDeleted) {
                    showAlert(
                            Alert.AlertType.INFORMATION,
                            "Deletion Successful",
                            "Spare part deleted successfully."
                    );
                    loadSpareParts();
                } else {
                    showAlert(
                            Alert.AlertType.WARNING,
                            "Spare Part Not Found",
                            "The selected spare part could not be found."
                    );
                }
            } catch (SQLException e) {
                logger.log(
                        Level.SEVERE,
                        "Failed to delete spare part.",
                        e
                );
                showAlert(
                        Alert.AlertType.ERROR,
                        "Database Error",
                        "Unable to delete the spare part. Please try again."
                );
            }
        }
    }

    private void loadSpareParts() {
        try {
            allSpareParts = sparePartService.findAllSpareParts();
            updateSummaryCards();
            applyFilters();
        } catch (SQLException e) {
            logger.log(
                    Level.SEVERE,
                    "Failed to load spare parts.",
                    e
            );
            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to load spare parts. Please try again."
            );
        }
    }

    private void updateSummaryCards() {
        int totalParts = allSpareParts.size();
        int inStock = (int) allSpareParts.stream()
                .filter(part -> getStockStatus(part).equals("In Stock"))
                .count();
        int lowStock = (int) allSpareParts.stream()
                .filter(part -> getStockStatus(part).equals("Low Stock"))
                .count();
        int outOfStock = (int) allSpareParts.stream()
                .filter(part -> getStockStatus(part).equals("Out of Stock"))
                .count();
        totalPartsLabel.setText(String.valueOf(totalParts));
        inStockLabel.setText(String.valueOf(inStock));
        lowStockLabel.setText(String.valueOf(lowStock));
        outOfStockLabel.setText(String.valueOf(outOfStock));
    }

    private String getStockStatus(SparePartDTO sparePart) {
        int quantity = sparePart.getQuantity();
        int reorderLevel = sparePart.getReorderLevel();
        if (quantity == 0) {
            return "Out of Stock";
        }
        if (quantity <= reorderLevel) {
            return "Low Stock";
        }
        return "In Stock";
    }

    private void applyFilters() {
        String searchText = searchField.getText() == null
                ? ""
                : searchField.getText().trim().toLowerCase(Locale.ROOT);
        String selectedCategory = categoryFilterComboBox.getValue();
        String selectedStock = stockFilterComboBox.getValue();
        filteredSpareParts = allSpareParts.stream()
                .filter(part -> {
                    String partId = String.valueOf(part.getPartId());
                    String partName = safeText(part.getPartName());
                    String category = safeText(part.getCategory());
                    String brand = safeText(part.getBrand());
                    return searchText.isEmpty()
                            || partId.contains(searchText)
                            || partName.toLowerCase(Locale.ROOT).contains(searchText)
                            || category.toLowerCase(Locale.ROOT).contains(searchText)
                            || brand.toLowerCase(Locale.ROOT).contains(searchText);
                })
                .filter(part -> {
                    if (selectedCategory == null
                            || selectedCategory.equals("All Categories")) {
                        return true;
                    }
                    return selectedCategory.equalsIgnoreCase(
                            part.getCategory()
                    );
                })
                .filter(part -> {
                    if (selectedStock == null
                            || selectedStock.equals("All Stock")) {
                        return true;
                    }
                    return selectedStock.equals(
                            getStockStatus(part)
                    );
                })
                .collect(Collectors.toList());
        currentPage = 1;
        updateTable();
    }

    private void updateTable() {
        int totalRecords = filteredSpareParts.size();
        int totalPages = Math.max(
                1,
                (int) Math.ceil(totalRecords / (double) PAGE_SIZE)
        );
        int fromIndex = (currentPage - 1) * PAGE_SIZE;
        int toIndex = Math.min(
                fromIndex + PAGE_SIZE,
                totalRecords
        );
        List<SparePartDTO> pageRecords =
                filteredSpareParts.subList(fromIndex, toIndex);

        sparePartsTable.setItems(
                FXCollections.observableArrayList(pageRecords)
        );
        showingCountLabel.setText(
                totalRecords == 0
                        ? "0 - 0"
                        : (fromIndex + 1) + " - " + toIndex
        );
        totalCountLabel.setText(
                String.valueOf(totalRecords)
        );
        currentPageLabel.setText(
                String.valueOf(currentPage)
        );
        previousPageButton.setDisable(currentPage <= 1);
        nextPageButton.setDisable(currentPage >= totalPages);
    }

    private void previousPage() {
        if (currentPage > 1) {
            currentPage--;
            updateTable();
        }
    }

    private void nextPage() {
        int totalPages = Math.max(
                1,
                (int) Math.ceil(
                        filteredSpareParts.size() / (double) PAGE_SIZE
                )
        );
        if (currentPage < totalPages) {
            currentPage++;
            updateTable();
        }
    }

    private void clearFilters() {
        searchField.clear();
        categoryFilterComboBox.setValue("All Categories");
        stockFilterComboBox.setValue("All Stock");
        applyFilters();
    }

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
                    "View spare parts with "
                            + stockStatus.toLowerCase(Locale.ROOT)
                            + " status."
            );
        }
    }

    public void setAddPartNavigation(Runnable navigationAction) {
        this.addPartNavigation = navigationAction;
    }

    public void setEditPartNavigation(Consumer<SparePartDTO> navigationAction) {
        this.editPartNavigation = navigationAction;
    }

    private String displayValue(String value) {
        return value == null || value.isBlank()
                ? "—"
                : value;
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
