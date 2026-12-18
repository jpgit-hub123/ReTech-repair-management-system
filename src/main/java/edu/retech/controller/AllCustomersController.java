package edu.retech.controller;

import edu.retech.model.dto.CustomerDTO;
import edu.retech.service.CustomerService;
import edu.retech.service.impl.CustomerServiceImpl;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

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
    private TableView<CustomerDTO> customersTable;

    @FXML
    private TableColumn<CustomerDTO, Number> customerIdColumn;

    @FXML
    private TableColumn<CustomerDTO, String> customerNameColumn;

    @FXML
    private TableColumn<CustomerDTO, String> phoneColumn;

    @FXML
    private TableColumn<CustomerDTO, String> emailColumn;

    @FXML
    private TableColumn<CustomerDTO, String> addressColumn;

    @FXML
    private TableColumn<CustomerDTO, String> statusColumn;

    @FXML
    private TableColumn<CustomerDTO, CustomerDTO> actionsColumn;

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

    private static final Logger logger = Logger.getLogger(AllCustomersController.class.getName());

    private static final int PAGE_SIZE = 10;

    private List<CustomerDTO> allCustomers = new ArrayList<>();

    private List<CustomerDTO> filteredCustomers = new ArrayList<>();

    private int currentPage = 1;

    private Runnable addCustomerNavigation;

    private Consumer<CustomerDTO> customerDetailsNavigation;

    private final CustomerService customerService = new CustomerServiceImpl();

    @FXML
    private void initialize() {

        customersTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        configureTableColumns();

        statusFilterComboBox.getItems().addAll(
                "All Status",
                "Active",
                "Inactive"
        );

        statusFilterComboBox.setValue("All Status");

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> applyFilters()
        );

        statusFilterComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> applyFilters()
        );

        previousPageButton.setOnAction(event -> previousPage());

        nextPageButton.setOnAction(event -> nextPage());

        clearFiltersButton.setOnAction(
                event -> clearFilters()
        );

        addCustomerButton.setOnAction(event -> {
            if (addCustomerNavigation != null) {
                addCustomerNavigation.run();
            }
        });

        loadCustomers();
    }

    private void configureTableColumns() {

        customerIdColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getId()
                )
        );

        customerNameColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        data.getValue().getFullName()
                )
        );

        phoneColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        data.getValue().getPhoneNumber()
                )
        );

        emailColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        displayValue(data.getValue().getEmail())
                )
        );

        addressColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        displayValue(data.getValue().getAddress())
                )
        );

        statusColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        data.getValue().getActive() ? "Active" : "Inactive"
                )
        );

        actionsColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(
                data.getValue()
        ));

        actionsColumn.setCellFactory(column -> new TableCell<>() {

            private final Button viewButton = new Button("View");

            {
                viewButton.getStyleClass().add("view-button");

                viewButton.setOnAction(event -> {

                    CustomerDTO customer = getItem();

                    if (customer != null && customerDetailsNavigation != null) {
                        customerDetailsNavigation.accept(customer);
                    }
                });
            }

            @Override
            protected void updateItem(CustomerDTO customerDTO, boolean empty) {

                super.updateItem(customerDTO, empty);

                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(viewButton);
                }
            }
        });
    }

    public void setCustomerDetailsNavigation(Consumer<CustomerDTO> navigation) {
        this.customerDetailsNavigation = navigation;
    }

    private String displayValue(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private void applyFilters() {

        String searchText = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();

        String selectedStatus = statusFilterComboBox.getValue();

        filteredCustomers = allCustomers.stream()

                .filter(customer -> {

                    String id = String.valueOf(customer.getId());
                    String name = customer.getFullName().toLowerCase();
                    String phone = customer.getPhoneNumber().toLowerCase();
                    return searchText.isEmpty() || id.contains(searchText) || name.contains(searchText)
                            || phone.contains(searchText);
                })

                .filter(customer -> {

                    if ("Active".equals(selectedStatus)) {
                        return customer.getActive();
                    }

                    if ("Inactive".equals(selectedStatus)) {
                        return !customer.getActive();
                    }
                    return true;
                })
                .collect(Collectors.toList());

        currentPage = 1;
        updateTable();
    }

    private void updateTable() {

        int totalRecords = filteredCustomers.size();

        int totalPages = Math.max(1, (int) Math.ceil(totalRecords / (double) PAGE_SIZE));

        int fromIndex = (currentPage - 1) * PAGE_SIZE;

        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalRecords);

        List<CustomerDTO> pageRecords = filteredCustomers.subList(fromIndex, toIndex);

        customersTable.setItems(FXCollections.observableArrayList(pageRecords));

        showingCountLabel.setText(totalRecords == 0 ? "0 - 0" : (fromIndex + 1) + " - " + toIndex);

        totalCountLabel.setText(String.valueOf(totalRecords));

        currentPageLabel.setText(String.valueOf(currentPage));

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
        int totalPages = Math.max(1, (int) Math.ceil(filteredCustomers.size() / (double) PAGE_SIZE));

        if (currentPage < totalPages) {
            currentPage++;
            updateTable();
        }
    }

    private void clearFilters() {
        searchField.clear();
        statusFilterComboBox.setValue("All Status");
        applyFilters();
    }

    private void loadCustomers() {
        try {
            allCustomers = customerService.findAllCustomers();
            updateSummaryCards();
            applyFilters();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to load customers.", e);
            showAlert();
        }
    }

    private void updateSummaryCards() {

        int totalCustomers = allCustomers.size();

        int activeCustomers = (int) allCustomers.stream()
                .filter(CustomerDTO::getActive)
                .count();

        LocalDate now = LocalDate.now();

        int newCustomers = (int) allCustomers.stream()
                .filter(customer ->
                        customer.getCreatedAt() != null
                                && customer.getCreatedAt().getMonth() == now.getMonth()
                                && customer.getCreatedAt().getYear() == now.getYear()
                )
                .count();

        totalCustomersLabel.setText(
                String.valueOf(totalCustomers)
        );

        newCustomersLabel.setText(
                String.valueOf(newCustomers)
        );

        activeCustomersLabel.setText(
                String.valueOf(activeCustomers)
        );
    }

    private void showAlert() {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Database Error");
        alert.setHeaderText(null);
        alert.setContentText("Unable to load customers.");
        alert.showAndWait();

    }

    public void setAddCustomerNavigation(Runnable navigation) {
        this.addCustomerNavigation = navigation;
    }
}
