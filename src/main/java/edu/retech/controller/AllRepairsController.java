package edu.retech.controller;

import edu.retech.enums.RepairStatus;
import edu.retech.model.dto.RepairListDTO;
import edu.retech.service.RepairService;
import edu.retech.service.impl.RepairServiceImpl;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class AllRepairsController {

    @FXML
    private Label repairsSectionTitle;

    @FXML
    private Label repairsSectionSubtitle;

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
    private TableView<RepairListDTO> repairsTable;

    @FXML
    private TableColumn<RepairListDTO, Integer> repairIdColumn;

    @FXML
    private TableColumn<RepairListDTO, String> customerColumn;

    @FXML
    private TableColumn<RepairListDTO, String> deviceColumn;

    @FXML
    private TableColumn<RepairListDTO, String> modelColumn;

    @FXML
    private TableColumn<RepairListDTO, String> technicianColumn;

    @FXML
    private TableColumn<RepairListDTO, String> receivedDateColumn;

    @FXML
    private TableColumn<RepairListDTO, LocalDate> expectedDateColumn;

    @FXML
    private TableColumn<RepairListDTO, String> statusColumn;

    @FXML
    private TableColumn<RepairListDTO, RepairListDTO> actionsColumn;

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

    private int currentPage = 1;

    private static final int PAGE_SIZE = 8;

    private static final Logger logger = Logger.getLogger(AllRepairsController.class.getName());

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH);

    private Consumer<RepairListDTO> repairDetailsNavigation;

    private List<RepairListDTO> allRepairsList = new ArrayList<>();

    private List<RepairListDTO> filteredRepairsList = new ArrayList<>();

    private final RepairService repairService = new RepairServiceImpl();

    @FXML
    private void initialize() {

        repairsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        configureTableColumns();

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

        searchField.textProperty().addListener(
                (searchValue,
                 previousValue,
                 currentValue) -> applyFilters()
        );

        statusFilterComboBox.valueProperty().addListener(
                (selectedValue,
                 previousValue,
                 currentValue) -> applyFilters()
        );

        previousPageButton.setOnAction(
                event -> previousPage()
        );

        nextPageButton.setOnAction(
                event -> nextPage()
        );

        clearFiltersButton.setOnAction(
                event -> clearFilters()
        );

        loadRepairs();

    }

    public void setNewRepairNavigation(Runnable navigationOnAction) {
        newRepairButton.setOnAction(
                event -> navigationOnAction.run()
        );
    }

    public void setRepairDetailsNavigation(Consumer<RepairListDTO> navigation) {
        this.repairDetailsNavigation = navigation;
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

    private void configureTableColumns() {

        repairIdColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getRepairId()
                )
        );

        customerColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getCustomerName()
                )
        );

        deviceColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getDeviceType()
                )
        );

        modelColumn.setCellValueFactory(
                data -> {
                    String model = data.getValue().getModel();
                    return new ReadOnlyObjectWrapper<>(
                            model == null ? "-" : model);
                }
        );

        technicianColumn.setCellValueFactory(
                data -> {
                    String technicianName = data.getValue().getTechnicianName();
                    return new ReadOnlyObjectWrapper<>(
                            technicianName == null ? "-" : technicianName);
                }
        );

        receivedDateColumn.setCellValueFactory(
                data ->  new ReadOnlyObjectWrapper<>(
                            String.format(Locale.ENGLISH,
                                    "%1$td %1$tB %1$tY",
                                    data.getValue().getReceivedDate())
                    )
        );

        expectedDateColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getExpectedCompletionDate()
                )
        );

        expectedDateColumn.setCellFactory(column -> new TableCell<>() {

                    @Override
                    protected void updateItem(LocalDate date, boolean empty) {
                        super.updateItem(date, empty);

                        if (empty) {
                            setText(null);
                        } else if (date == null) {
                            setText("-");
                        } else {
                            setText(date.format(formatter));
                        }
                    }
                }
        );

        statusColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        formatStatus(data.getValue().getRepairStatus())
                )
        );

        actionsColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue()
                )
        );

        actionsColumn.setCellFactory(
                column -> new TableCell<>() {

                    private final Button viewButton = new Button("View");

                    {
                        viewButton.getStyleClass().add("view-button");

                        viewButton.setOnAction(event -> {

                            RepairListDTO repair = getItem();

                            if (repair != null && repairDetailsNavigation != null) {

                                repairDetailsNavigation.accept(repair);
                            }
                        });
                    }

                    @Override
                    protected void updateItem(RepairListDTO repair, boolean empty) {

                        super.updateItem(repair, empty);

                        setText(null);
                        setGraphic(null);

                        if (!empty && repair != null) {
                            setGraphic(viewButton);
                        }
                    }

                });
    }

    private void applyFilters() {

        String searchValue = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);

        String selectedStatus = statusFilterComboBox.getValue();

        filteredRepairsList = allRepairsList
                .stream()
                .filter(
                        repairListDTO -> {

                            String repairId = String.valueOf(repairListDTO.getRepairId());
                            String customerName = Objects.toString(
                                    repairListDTO.getCustomerName(), "")
                                    .toLowerCase(Locale.ROOT);
                            String device = Objects.toString(repairListDTO.getDeviceType(), "")
                                    .toLowerCase(Locale.ROOT);
                            String model = Objects.toString(
                                    repairListDTO.getModel(), "")
                                    .toLowerCase(Locale.ROOT);
                            return
                                    searchValue.isBlank()
                                            || repairId.contains(searchValue)
                                            || customerName.contains(searchValue)
                                            || device.contains(searchValue)
                                            || model.contains(searchValue);
                        }
                )
                .filter(
                        repairListDTO -> {

                            if (selectedStatus == null || selectedStatus.equalsIgnoreCase("All Status")) {
                                return true;
                            }

                            return formatStatus(repairListDTO.getRepairStatus()).equalsIgnoreCase(selectedStatus);
                        }
                )
                .collect(Collectors.toList());

        currentPage = 1;
        updateTable();
    }

    private String formatStatus(RepairStatus status) {

        if (status == null) {
            return "";
        }

        return switch (status) {
            case RECEIVED -> "Received";
            case DIAGNOSING -> "Diagnosing";
            case IN_PROGRESS -> "In Progress";
            case READY_FOR_COLLECTION -> "Ready for Collection";
            case COLLECTED -> "Collected";
            case CANCELLED -> "Cancelled";
        };
    }

    private void clearFilters() {
        searchField.clear();
        statusFilterComboBox.setValue("All Status");
    }

    private void previousPage() {
        if (currentPage > 1) {
            currentPage--;
            updateTable();
        }
    }

    private void nextPage() {

        int totalPages = Math.max(1, (int) Math.ceil(filteredRepairsList.size() / (double) PAGE_SIZE));
        if (currentPage < totalPages) {
            currentPage++;
            updateTable();
        }
    }

    private void updateTable() {

        int totalRecords = filteredRepairsList.size();

        int totalPages = Math.max(1, (int) Math.ceil(totalRecords / (double) PAGE_SIZE));

        int fromIndex = (currentPage - 1) * PAGE_SIZE;

        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalRecords);

        List<RepairListDTO> pageRecords = filteredRepairsList.subList(fromIndex, toIndex);

        repairsTable.setItems(FXCollections.observableArrayList(pageRecords));

        showingCountLabel.setText(totalRecords == 0 ? "0 - 0" : (fromIndex + 1) + " - " + toIndex);

        totalCountLabel.setText(String.valueOf(totalRecords));

        currentPageLabel.setText(String.valueOf(currentPage));

        previousPageButton.setDisable(currentPage <= 1);

        nextPageButton.setDisable(currentPage >= totalPages);
    }

    private void loadRepairs() {
        try {
            allRepairsList = repairService.findAllRepairs();
            updateSummaryCards();
            applyFilters();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to load repairs.", e);
            showAlert();
        }
    }

    private void showAlert() {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Database Error");
        alert.setHeaderText(null);
        alert.setContentText("Unable to load Repairs.");
        alert.showAndWait();

    }

    private void updateSummaryCards() {

        int totalRepairs = allRepairsList.size();

        int receivedRepairs = (int) allRepairsList.stream()
                .filter(RepairListDTO ->
                        (RepairStatus.RECEIVED.equals(RepairListDTO.getRepairStatus())))
                .count();

        int inProgressRepairs = (int) allRepairsList.stream()
                .filter(RepairListDTO ->
                        (RepairStatus.IN_PROGRESS.equals(RepairListDTO.getRepairStatus())))
                .count();

        int readyForCollectionRepairs = (int) allRepairsList.stream()
                .filter(RepairListDTO ->
                        (RepairStatus.READY_FOR_COLLECTION.equals(RepairListDTO.getRepairStatus())))
                .count();

        totalRepairsLabel.setText(String.valueOf(totalRepairs));

        receivedRepairsLabel.setText(String.valueOf(receivedRepairs));

        inProgressRepairsLabel.setText(String.valueOf(inProgressRepairs));

        readyRepairsLabel.setText(String.valueOf(readyForCollectionRepairs));
    }
}