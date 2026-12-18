package edu.retech.controller;

import edu.retech.model.dto.InvoiceDTO;
import edu.retech.service.InvoiceService;
import edu.retech.service.impl.InvoiceServiceImpl;

import edu.retech.util.CurrencyFormatter;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class AllInvoicesController {

    private static final Logger logger = Logger.getLogger(AllInvoicesController.class.getName());

    private static final int ROWS_PER_PAGE = 10;

    private final InvoiceService invoiceService = new InvoiceServiceImpl();

    private final ObservableList<InvoiceDTO> invoiceList = FXCollections.observableArrayList();

    private List<InvoiceDTO> filteredInvoices = new ArrayList<>();

    private int currentPage = 1;

    private Runnable createInvoiceNavigation;

    private Consumer<InvoiceDTO> invoiceDetailsNavigation;

    @FXML
    private Label totalInvoicesLabel;

    @FXML
    private Label paidInvoicesLabel;

    @FXML
    private Label unpaidInvoicesLabel;

    @FXML
    private Label totalRevenueLabel;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> paymentStatusComboBox;

    @FXML
    private DatePicker invoiceDatePicker;

    @FXML
    private Button clearFiltersButton;

    @FXML
    private Button createInvoiceButton;

    @FXML
    private Button previewDetailsButton;

    @FXML
    private TableView<InvoiceDTO> invoicesTable;

    @FXML
    private TableColumn<InvoiceDTO, Integer> invoiceIdColumn;

    @FXML
    private TableColumn<InvoiceDTO, Integer> repairIdColumn;

    @FXML
    private TableColumn<InvoiceDTO, String> customerColumn;

    @FXML
    private TableColumn<InvoiceDTO, LocalDateTime> invoiceDateColumn;

    @FXML
    private TableColumn<InvoiceDTO, String> totalAmountColumn;

    @FXML
    private TableColumn<InvoiceDTO, String> paymentStatusColumn;

    @FXML
    private TableColumn<InvoiceDTO, InvoiceDTO> actionsColumn;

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
    private void initialize() {

        initializePaymentStatusFilter();

        initializeTableColumns();

        initializeTableActions();

        initializeListeners();

        loadInvoices();
    }

    private void initializePaymentStatusFilter() {

        paymentStatusComboBox.setItems(
                FXCollections.observableArrayList(
                        "All Status",
                        "Paid",
                        "Unpaid"
                )
        );
        paymentStatusComboBox.setValue("All Status");
    }

    private void initializeTableColumns() {

        invoiceIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("invoiceId")
        );

        repairIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("repairId")
        );

        customerColumn.setCellValueFactory(
                new PropertyValueFactory<>("customerName")
        );

        invoiceDateColumn.setCellValueFactory(
                new PropertyValueFactory<>("invoiceDate")
        );

        totalAmountColumn.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        CurrencyFormatter.format(cellData.getValue().getTotalAmount())
                )
        );

        paymentStatusColumn.setCellValueFactory(cellData -> {

            boolean paid = cellData.getValue().isPaid();

            return new SimpleStringProperty(
                    paid ? "Paid" : "Unpaid"
            );
        });

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

        invoiceDateColumn.setCellFactory(column ->
                new TableCell<>() {

                    @Override
                    protected void updateItem(LocalDateTime date, boolean empty) {

                        super.updateItem(date, empty);

                        if (empty || date == null) {
                            setText(null);
                        } else {
                            setText(dateFormatter.format(date));
                        }
                    }
                }
        );

        totalAmountColumn.setCellFactory(column ->
                new TableCell<>() {

                    @Override
                    protected void updateItem(String amount, boolean empty) {

                        super.updateItem(amount, empty);

                        if (empty || amount == null) {
                            setText(null);
                        } else {
                            setText(amount);
                        }
                    }
                }
        );

        invoicesTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
    }

    private void initializeTableActions() {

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

                            InvoiceDTO invoiceDTO = getItem();

                            if (invoiceDTO != null && invoiceDetailsNavigation != null) {

                                invoiceDetailsNavigation.accept(invoiceDTO);
                            }
                        });
                    }

                    @Override
                    protected void updateItem(InvoiceDTO invoiceDTO, boolean empty) {

                        super.updateItem(invoiceDTO, empty);

                        setText(null);
                        setAlignment(Pos.CENTER);
                        setGraphic(null);

                        if (!empty && invoiceDTO != null) {
                            setGraphic(viewButton);
                        }
                    }

                });
    }


    private void initializeListeners() {

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> applyFilters()
        );

        paymentStatusComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> applyFilters()
        );

        invoiceDatePicker.valueProperty().addListener(
                (observable, oldValue, newValue) -> applyFilters()
        );

        clearFiltersButton.setOnAction(
                event -> clearFilters()
        );

        previousPageButton.setOnAction(
                event -> goToPreviousPage()
        );

        nextPageButton.setOnAction(
                event -> goToNextPage()
        );

        createInvoiceButton.setOnAction(event -> {

            if (createInvoiceNavigation != null) {
                createInvoiceNavigation.run();
            }
        });

        previewDetailsButton.setOnAction(event -> {

            InvoiceDTO selectedInvoice =
                    invoicesTable.getSelectionModel().getSelectedItem();

            if (selectedInvoice == null) {
                showAlert("Please select an invoice first.");
                return;
            }

            openInvoiceDetails(selectedInvoice);
        });
    }

    private void loadInvoices() {

        try {

            List<InvoiceDTO> invoices = invoiceService.findAllInvoices();

            invoiceList.setAll(invoices);

            calculateSummary();

            applyFilters();

        } catch (Exception e) {

            logger.log(
                    Level.SEVERE,
                    "Failed to load invoices.",
                    e
            );

            showAlert("Unable to load invoices. Please try again.");
        }
    }

    private void calculateSummary() {

        int totalInvoices = invoiceList.size();

        int paidInvoices = 0;

        BigDecimal totalCollected = BigDecimal.ZERO;

        for (InvoiceDTO invoice : invoiceList) {

            if (invoice.isPaid()) {

                paidInvoices++;

                totalCollected = totalCollected.add(invoice.getTotalAmount());
            }
        }

        int unpaidInvoices = totalInvoices - paidInvoices;

        totalInvoicesLabel.setText(String.valueOf(totalInvoices));

        paidInvoicesLabel.setText(String.valueOf(paidInvoices));

        unpaidInvoicesLabel.setText(String.valueOf(unpaidInvoices));

        totalRevenueLabel.setText(CurrencyFormatter.format(totalCollected));
    }

    private void applyFilters() {

        String searchText = searchField.getText();

        String searchValue = searchText == null ? "" : searchText.trim().toLowerCase();

        String paymentStatus = paymentStatusComboBox.getValue();

        LocalDate selectedDate = invoiceDatePicker.getValue();

        filteredInvoices = invoiceList.stream()

                .filter(invoice -> {

                    if (searchValue.isEmpty()) {
                        return true;
                    }

                    boolean matchesInvoiceId = String.valueOf(invoice.getInvoiceId()).contains(searchValue);

                    boolean matchesRepairId = String.valueOf(invoice.getRepairId()).contains(searchValue);

                    String customerName = invoice.getCustomerName();

                    boolean matchesCustomer = customerName != null && customerName.toLowerCase().contains(searchValue);

                    return matchesInvoiceId || matchesRepairId || matchesCustomer;
                })

                .filter(invoice -> {

                    if (paymentStatus == null || paymentStatus.equals("All Status")) {

                        return true;
                    }

                    if (paymentStatus.equals("Paid")) {
                        return invoice.isPaid();
                    }

                    if (paymentStatus.equals("Unpaid")) {
                        return !invoice.isPaid();
                    }

                    return true;
                })


                .filter(invoice -> {

                    if (selectedDate == null) {
                        return true;
                    }

                    LocalDateTime invoiceDate = invoice.getInvoiceDate();

                    return invoiceDate != null && invoiceDate.toLocalDate().equals(selectedDate);
                })

                .collect(Collectors.toList());

        currentPage = 1;

        updateTable();
    }


    private void clearFilters() {

        searchField.clear();

        paymentStatusComboBox.setValue("All Status");

        invoiceDatePicker.setValue(null);

        applyFilters();
    }

    private void updateTable() {

        int totalRecords = filteredInvoices.size();

        int totalPages = (int) Math.ceil((double) totalRecords / ROWS_PER_PAGE);

        if (totalRecords == 0) {

            invoicesTable.setItems(FXCollections.observableArrayList());

            showingCountLabel.setText("0 - 0");

            totalCountLabel.setText("0");

            currentPageLabel.setText("Page 0 of 0");

            previousPageButton.setDisable(true);

            nextPageButton.setDisable(true);

            return;
        }


        if (currentPage > totalPages) {
            currentPage = totalPages;
        }

        int fromIndex = (currentPage - 1) * ROWS_PER_PAGE;

        int toIndex = Math.min(fromIndex + ROWS_PER_PAGE, totalRecords);

        List<InvoiceDTO> currentPageInvoices = filteredInvoices.subList(fromIndex, toIndex);

        invoicesTable.setItems(FXCollections.observableArrayList(currentPageInvoices));

        showingCountLabel.setText((fromIndex + 1) + " - " + toIndex);

        totalCountLabel.setText(String.valueOf(totalRecords));

        currentPageLabel.setText("Page " + currentPage + " of " + totalPages);

        previousPageButton.setDisable(currentPage == 1);

        nextPageButton.setDisable(currentPage >= totalPages);
    }

    private void goToPreviousPage() {

        if (currentPage > 1) {

            currentPage--;
            updateTable();
        }
    }

    private void goToNextPage() {

        int totalPages = (int) Math.ceil((double) filteredInvoices.size() / ROWS_PER_PAGE);

        if (currentPage < totalPages) {

            currentPage++;
            updateTable();
        }
    }

    private void openInvoiceDetails(InvoiceDTO invoiceDTO) {

        if (invoiceDetailsNavigation != null) {
            invoiceDetailsNavigation.accept(invoiceDTO);
        }
    }

    public void setCreateInvoiceNavigation(Runnable navigationAction) {

        this.createInvoiceNavigation = navigationAction;
    }

    public void setInvoiceDetailsNavigation(Consumer<InvoiceDTO> navigationAction) {

        this.invoiceDetailsNavigation = navigationAction;
    }

    private void showAlert(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle("Warning");

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }

}
