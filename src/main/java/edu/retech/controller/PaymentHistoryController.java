package edu.retech.controller;

import edu.retech.enums.PaymentMethod;
import edu.retech.model.dto.PaymentDTO;
import edu.retech.service.PaymentService;
import edu.retech.service.impl.PaymentServiceImpl;
import edu.retech.util.CurrencyFormatter;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class PaymentHistoryController {

    @FXML
    private TableColumn<PaymentDTO, Void> actionsColumn;

    @FXML
    private Button backToPaymentsButton;

    @FXML
    private Label totalTransactionsLabel;

    @FXML
    private Label todayTransactionsLabel;

    @FXML
    private Label cashReceivedLabel;

    @FXML
    private Label cardReceivedLabel;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> paymentMethodComboBox;

    @FXML
    private DatePicker fromDatePicker;

    @FXML
    private DatePicker toDatePicker;

    @FXML
    private Button clearFiltersButton;

    @FXML
    private TableView<PaymentDTO> paymentHistoryTable;

    @FXML
    private TableColumn<PaymentDTO, Integer> paymentIdColumn;

    @FXML
    private TableColumn<PaymentDTO, Integer> invoiceIdColumn;

    @FXML
    private TableColumn<PaymentDTO, String> customerColumn;

    @FXML
    private TableColumn<PaymentDTO, LocalDateTime> paymentDateColumn;

    @FXML
    private TableColumn<PaymentDTO, LocalDateTime> paymentTimeColumn;

    @FXML
    private TableColumn<PaymentDTO, PaymentMethod> paymentMethodColumn;

    @FXML
    private TableColumn<PaymentDTO, BigDecimal> amountColumn;

    @FXML
    private TableColumn<PaymentDTO, String> receivedByColumn;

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

    private final PaymentService paymentService = new PaymentServiceImpl();

    private final ObservableList<PaymentDTO> paymentList = FXCollections.observableArrayList();

    private FilteredList<PaymentDTO> filteredPayments;

    private static final int PAGE_SIZE = 10;

    private int currentPage = 0;

    private Consumer<PaymentDTO> paymentDetailsNavigation;

    private ObservableList<PaymentDTO> currentPagePayments = FXCollections.observableArrayList();

    @FXML
    private void initialize() throws SQLException {

        loadPaymentHistory();

        paymentMethodComboBox.getItems().addAll(
                "All Methods",
                "Cash",
                "Card"
        );

        paymentMethodComboBox.setValue("All Methods");

        previousPageButton.setDisable(true);
        nextPageButton.setDisable(true);

        paymentHistoryTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

    }

    public void setBackNavigation(Runnable navigationAction) {
        backToPaymentsButton.setOnAction(event ->
                navigationAction.run()
        );
    }

    private void loadPaymentHistory() throws SQLException {

        paymentList.setAll(paymentService.findAllPayments());

        paymentIdColumn.setCellValueFactory(new PropertyValueFactory<>("paymentId"));

        invoiceIdColumn.setCellValueFactory(new PropertyValueFactory<>("invoiceId"));

        customerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));

        paymentDateColumn.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));

        paymentTimeColumn.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));

        paymentMethodColumn.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));

        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amountPaid"));

        receivedByColumn.setCellValueFactory(new PropertyValueFactory<>("receivedByName"));

        setupActionsColumn();

        paymentDateColumn.setCellFactory(column -> new TableCell<>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            @Override
            protected void updateItem(LocalDateTime date, boolean empty) {
                super.updateItem(date, empty);

                setText(empty || date == null
                        ? null
                        : date.format(formatter));
            }
        });

        paymentTimeColumn.setCellFactory(column -> new TableCell<>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");

            @Override
            protected void updateItem(LocalDateTime date, boolean empty) {
                super.updateItem(date, empty);

                setText(empty || date == null
                        ? null
                        : date.format(formatter));
            }
        });

        loadPaymentSummary();

        filteredPayments = new FilteredList<>(paymentList, p -> true);

        setupPagination();

        loadCurrentPage();

        loadPaymentSummary();

        setupFilters();
    }

    private void loadPaymentSummary() {

        LocalDate today = LocalDate.now();

        long totalTransactions = paymentList.size();

        long todayTransactions = paymentList.stream()
                .filter(payment -> payment.getPaymentDate()
                        .toLocalDate().equals(today))
                .count();

        BigDecimal cashReceived = paymentList.stream()
                .filter(payment -> payment.getPaymentMethod() == PaymentMethod.CASH)
                .map(PaymentDTO::getAmountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal cardReceived = paymentList.stream()
                .filter(payment -> payment.getPaymentMethod() == PaymentMethod.CARD)
                .map(PaymentDTO::getAmountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        totalTransactionsLabel.setText(String.valueOf(totalTransactions));

        todayTransactionsLabel.setText(String.valueOf(todayTransactions));

        cashReceivedLabel.setText(CurrencyFormatter.format(cashReceived));

        cardReceivedLabel.setText(CurrencyFormatter.format(cardReceived));
    }

    private void setupFilters() {

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> applyFilters()
        );

        paymentMethodComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> applyFilters()
        );

        fromDatePicker.valueProperty().addListener(
                (observable, oldValue, newValue) -> applyFilters()
        );

        toDatePicker.valueProperty().addListener(
                (observable, oldValue, newValue) -> applyFilters()
        );

        clearFiltersButton.setOnAction(event -> clearFilters());
    }

    private void applyFilters() {

        String searchText = searchField.getText() == null
                ? ""
                : searchField.getText().trim().toLowerCase();

        String selectedMethod = paymentMethodComboBox.getValue();

        LocalDate fromDate = fromDatePicker.getValue();
        LocalDate toDate = toDatePicker.getValue();

        Predicate<PaymentDTO> predicate = payment -> {

            boolean matchesSearch =
                    searchText.isEmpty()
                            || String.valueOf(payment.getPaymentId()).contains(searchText)
                            || String.valueOf(payment.getInvoiceId()).contains(searchText)
                            || (payment.getCustomerName() != null
                            && payment.getCustomerName().toLowerCase().contains(searchText));

            boolean matchesMethod =
                    selectedMethod == null
                            || selectedMethod.equals("All Methods")
                            || payment.getPaymentMethod().name()
                            .equalsIgnoreCase(selectedMethod);

            boolean matchesFromDate =
                    fromDate == null
                            || !payment.getPaymentDate().toLocalDate().isBefore(fromDate);

            boolean matchesToDate =
                    toDate == null
                            || !payment.getPaymentDate().toLocalDate().isAfter(toDate);

            return matchesSearch
                    && matchesMethod
                    && matchesFromDate
                    && matchesToDate;
        };

        filteredPayments.setPredicate(predicate);

        currentPage = 0;

        loadCurrentPage();

        updateFilteredSummary();
    }

    private void updateFilteredSummary() {

        List<PaymentDTO> payments = new ArrayList<>(filteredPayments);

        long totalTransactions = payments.size();

        LocalDate today = LocalDate.now();

        long todayTransactions = payments.stream()
                .filter(payment -> payment.getPaymentDate()
                        .toLocalDate().equals(today))
                .count();

        BigDecimal cashReceived = payments.stream()
                .filter(payment -> payment.getPaymentMethod() == PaymentMethod.CASH)
                .map(PaymentDTO::getAmountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal cardReceived = payments.stream()
                .filter(payment -> payment.getPaymentMethod() == PaymentMethod.CARD)
                .map(PaymentDTO::getAmountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        totalTransactionsLabel.setText(String.valueOf(totalTransactions));
        todayTransactionsLabel.setText(String.valueOf(todayTransactions));

        cashReceivedLabel.setText(CurrencyFormatter.format(cashReceived));
        cardReceivedLabel.setText(CurrencyFormatter.format(cardReceived));

        showingCountLabel.setText(String.valueOf(totalTransactions));
        totalCountLabel.setText(String.valueOf(paymentList.size()));
    }

    private void clearFilters() {

        searchField.clear();

        paymentMethodComboBox.setValue("All Methods");

        fromDatePicker.setValue(null);

        toDatePicker.setValue(null);

        applyFilters();
    }

    private void loadCurrentPage() {

        int totalItems = filteredPayments.size();

        int fromIndex = currentPage * PAGE_SIZE;

        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalItems);

        currentPagePayments.setAll(
                filteredPayments.subList(fromIndex, toIndex)
        );

        paymentHistoryTable.setItems(currentPagePayments);

        int totalPages = (int) Math.ceil((double) totalItems / PAGE_SIZE);

        currentPageLabel.setText(
                (currentPage + 1) + " / " + Math.max(totalPages, 1)
        );

        showingCountLabel.setText(
                totalItems == 0 ? "0" :
                        (fromIndex + 1) + " - " + toIndex
        );

        totalCountLabel.setText(String.valueOf(totalItems));

        previousPageButton.setDisable(currentPage == 0);

        nextPageButton.setDisable(
                totalItems == 0 || toIndex >= totalItems
        );
    }

    private void setupPagination() {

        previousPageButton.setOnAction(event -> {

            if (currentPage > 0) {
                currentPage--;
                loadCurrentPage();
            }
        });

        nextPageButton.setOnAction(event -> {

            int totalPages = (int) Math.ceil(
                    (double) filteredPayments.size() / PAGE_SIZE
            );

            if (currentPage < totalPages - 1) {
                currentPage++;
                loadCurrentPage();
            }
        });
    }

    private void setupActionsColumn() {

        actionsColumn.setCellFactory(column -> new TableCell<>() {

            private final Button viewButton = new Button("View");

            {
                viewButton.getStyleClass().add("secondary-button");

                viewButton.setOnAction(event -> {

                    PaymentDTO payment = getTableView()
                            .getItems()
                            .get(getIndex());

                    if (payment != null) {
                        if (paymentDetailsNavigation != null) {
                            paymentDetailsNavigation.accept(payment);
                        }
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {

                super.updateItem(item, empty);

                setGraphic(empty ? null : viewButton);
            }
        });
    }

    public void setPaymentDetailsNavigation(
            Consumer<PaymentDTO> navigationAction) {

        this.paymentDetailsNavigation = navigationAction;
    }
}
