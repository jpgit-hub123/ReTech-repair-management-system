package edu.retech.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.LocalDate;
import java.util.List;

public class ReportsController {

    @FXML
    private Label reportTitleLabel;

    @FXML
    private Label reportDescriptionLabel;

    @FXML
    private Label card1Title;

    @FXML
    private Label card1Value;

    @FXML
    private Label card2Title;

    @FXML
    private Label card2Value;

    @FXML
    private Label card3Title;

    @FXML
    private Label card3Value;

    @FXML
    private Label card4Title;

    @FXML
    private Label card4Value;

    @FXML
    private Label chartTitleLabel;

    @FXML
    private Label tableTitleLabel;

    @FXML
    private DatePicker fromDatePicker;

    @FXML
    private DatePicker toDatePicker;

    @FXML
    private BarChart<String, Number> reportChart;

    @FXML
    private CategoryAxis chartXAxis;

    @FXML
    private NumberAxis chartYAxis;

    @FXML
    private TableView<ObservableList<String>> reportTable;

    @FXML
    private void initialize() {

        fromDatePicker.setValue(LocalDate.now().minusDays(30));
        toDatePicker.setValue(LocalDate.now());

        reportTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
        setReportType("Repair Reports");
    }


    public void setReportType(String reportType) {
        ReportConfig config = getReportConfig(reportType);

        // Page heading
        reportTitleLabel.setText(config.title);
        reportDescriptionLabel.setText(config.description);

        // Summary cards
        card1Title.setText(config.cardTitles[0]);
        card1Value.setText(config.cardValues[0]);

        card2Title.setText(config.cardTitles[1]);
        card2Value.setText(config.cardValues[1]);

        card3Title.setText(config.cardTitles[2]);
        card3Value.setText(config.cardValues[2]);

        card4Title.setText(config.cardTitles[3]);
        card4Value.setText(config.cardValues[3]);

        // Chart
        chartTitleLabel.setText(config.chartTitle);
        chartYAxis.setLabel(config.yAxisLabel);
        configureChart(config);

        // Table
        tableTitleLabel.setText(config.tableTitle);
        configureTable(config);
    }

    private void configureChart(ReportConfig config) {
        reportChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        for (int i = 0; i < config.chartCategories.size(); i++) {
            series.getData().add(
                    new XYChart.Data<>(
                            config.chartCategories.get(i),
                            config.chartValues.get(i)
                    )
            );
        }
        reportChart.getData().add(series);
    }

    private void configureTable(ReportConfig config) {
        reportTable.getColumns().clear();
        for (int i = 0; i < config.columnNames.length; i++) {
            final int columnIndex = i;
            TableColumn<ObservableList<String>, String> column = new TableColumn<>(config.columnNames[i]);
            column.setCellValueFactory(cellData -> {
                ObservableList<String> row = cellData.getValue();
                String value = columnIndex < row.size()
                        ? row.get(columnIndex)
                        : "";
                return new ReadOnlyStringWrapper(value);
            });
            reportTable.getColumns().add(column);
        }

        ObservableList<ObservableList<String>> tableRows = FXCollections.observableArrayList();
        for (List<String> row : config.rows) {
            tableRows.add(
                    FXCollections.observableArrayList(row)
            );
        }
        reportTable.setItems(tableRows);
    }

    private ReportConfig getReportConfig(String reportType) {
        return switch (reportType) {
            case "Revenue Reports" -> new ReportConfig(
                    "Revenue Reports",
                    "Monitor revenue, invoice payments and financial performance.",
                    "Monthly Revenue",
                    "Revenue Records",
                    "Amount (LKR)",

                    new String[]{
                            "Total Revenue",
                            "Paid Invoices",
                            "Unpaid Invoices",
                            "Average Invoice"
                    },
                    new String[]{
                            "LKR 348,000",
                            "85",
                            "12",
                            "LKR 3,580"
                    },
                    new String[]{
                            "Invoice ID",
                            "Customer",
                            "Date",
                            "Payment Method",
                            "Amount"
                    },
                    List.of(
                            List.of("INV-001", "John Silva", "2026-12-01", "Cash", "12,500"),
                            List.of("INV-002", "Kasun Perera", "2026-12-02", "Card", "8,500"),
                            List.of("INV-003", "Nimal Fernando", "2026-12-03", "Cash", "15,000"),
                            List.of("INV-004", "Amali Silva", "2026-12-04", "Card", "9,500")
                    ),
                    List.of("Jan", "Feb", "Mar", "Apr"),
                    List.of(85000, 120000, 98000, 145000)
            );

            case "Spare Parts Reports" -> new ReportConfig(
                    "Spare Parts Reports",
                    "Analyze inventory levels and spare parts availability.",
                    "Stock by Category",
                    "Spare Parts Records",
                    "Quantity",
                    new String[]{
                            "Total Parts",
                            "In Stock",
                            "Low Stock",
                            "Out of Stock"
                    },
                    new String[]{
                            "120",
                            "90",
                            "20",
                            "10"
                    },
                    new String[]{
                            "Part ID",
                            "Part Name",
                            "Category",
                            "Quantity",
                            "Stock Status"
                    },
                    List.of(
                            List.of("SP001", "iPhone Display", "Display", "15", "In Stock"),
                            List.of("SP002", "Samsung Battery", "Battery", "4", "Low Stock"),
                            List.of("SP003", "USB Cable", "Accessory", "0", "Out of Stock"),
                            List.of("SP004", "Charging Port", "Port", "12", "In Stock")
                    ),
                    List.of("Accessories", "Displays", "Batteries", "Others"),
                    List.of(45, 30, 25, 18)
            );

            case "Customer Reports" -> new ReportConfig(
                    "Customer Reports",
                    "Explore customer activity and repair service history.",
                    "New Customers by Month",
                    "Customer Records",
                    "Customers",
                    new String[]{
                            "Total Customers",
                            "New Customers",
                            "Active Customers",
                            "Repeat Customers"
                    },
                    new String[]{
                            "250",
                            "35",
                            "180",
                            "75"
                    },
                    new String[]{
                            "Customer ID",
                            "Customer Name",
                            "Phone",
                            "Total Repairs",
                            "Last Visit"
                    },
                    List.of(
                            List.of("CUS001", "John Silva", "0771234567", "5", "2026-12-01"),
                            List.of("CUS002", "Kasun Perera", "0711234567", "2", "2026-12-02"),
                            List.of("CUS003", "Amali Silva", "0761234567", "3", "2026-12-03"),
                            List.of("CUS004", "Nimal Fernando", "0751234567", "1", "2026-12-04")
                    ),
                    List.of("Jan", "Feb", "Mar", "Apr"),
                    List.of(12, 18, 15, 24)
            );

            case "Technician Reports" -> new ReportConfig(
                    "Technician Reports",
                    "Review technician workload and repair completion performance.",
                    "Repairs by Technician",
                    "Technician Performance",
                    "Repairs",
                    new String[]{
                            "Total Technicians",
                            "Assigned Repairs",
                            "Completed Repairs",
                            "Pending Repairs"
                    },
                    new String[]{
                            "8",
                            "45",
                            "32",
                            "13"
                    },
                    new String[]{
                            "Employee ID",
                            "Technician",
                            "Assigned Repairs",
                            "Completed",
                            "Pending"
                    },
                    List.of(
                            List.of("EMP001", "Alex", "15", "12", "3"),
                            List.of("EMP002", "Ben", "12", "9", "3"),
                            List.of("EMP003", "Chris", "10", "7", "3"),
                            List.of("EMP004", "Dana", "8", "4", "4")
                    ),
                    List.of("Alex", "Ben", "Chris", "Dana"),
                    List.of(12, 9, 7, 4)
            );

            default -> new ReportConfig(
                    "Repair Reports",
                    "Monitor repair activities and service center performance.",
                    "Repairs by Month",
                    "Repair Records",
                    "Repairs",
                    new String[]{
                            "Total Repairs",
                            "Completed",
                            "In Progress",
                            "Pending"
                    },
                    new String[]{
                            "125",
                            "85",
                            "25",
                            "15"
                    },
                    new String[]{
                            "Repair ID",
                            "Customer",
                            "Device",
                            "Status",
                            "Received Date"
                    },
                    List.of(
                            List.of("REP001", "John Silva", "iPhone 13", "Completed", "2026-12-01"),
                            List.of("REP002", "Kasun Perera", "Samsung A54", "In Progress", "2026-12-02"),
                            List.of("REP003", "Amali Silva", "iPad Air", "Received", "2026-12-03"),
                            List.of("REP004", "Nimal Fernando", "Redmi Note 12", "Diagnosing", "2026-12-04")
                    ),
                    List.of("Jan", "Feb", "Mar", "Apr"),
                    List.of(18, 25, 21, 30)
            );
        };
    }

    // Temporary configuration model for report previews.
    private static class ReportConfig {
        private final String title;
        private final String description;
        private final String chartTitle;
        private final String tableTitle;
        private final String yAxisLabel;
        private final String[] cardTitles;
        private final String[] cardValues;
        private final String[] columnNames;
        private final List<List<String>> rows;
        private final List<String> chartCategories;
        private final List<Number> chartValues;
        private ReportConfig(
                String title,
                String description,
                String chartTitle,
                String tableTitle,
                String yAxisLabel,
                String[] cardTitles,
                String[] cardValues,
                String[] columnNames,
                List<List<String>> rows,
                List<String> chartCategories,
                List<Number> chartValues
        ) {
            this.title = title;
            this.description = description;
            this.chartTitle = chartTitle;
            this.tableTitle = tableTitle;
            this.yAxisLabel = yAxisLabel;
            this.cardTitles = cardTitles;
            this.cardValues = cardValues;
            this.columnNames = columnNames;
            this.rows = rows;
            this.chartCategories = chartCategories;
            this.chartValues = chartValues;
        }
    }
}
