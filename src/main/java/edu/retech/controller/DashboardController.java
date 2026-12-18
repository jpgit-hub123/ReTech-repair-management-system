package edu.retech.controller;

import edu.retech.model.dto.*;
import edu.retech.util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DashboardController {

    private static final Logger logger = Logger.getLogger(DashboardController.class.getName());

    @FXML
    private Label userInitialsLabel;

    @FXML
    private VBox repairsSubmenu;

    @FXML
    private VBox customersSubmenu;

    @FXML
    private VBox sparePartsSubmenu;

    @FXML
    private VBox invoicesSubmenu;

    @FXML
    private VBox userManagementSubmenu;

    @FXML
    private VBox reportsSubmenu;

    @FXML
    private Button allCustomersButton;

    @FXML
    private StackPane pageContent;

    @FXML
    private Button dashboardButton;

    @FXML
    private Button addCustomerButton;

    @FXML
    private Button allRepairsButton;

    @FXML
    private Button receivedRepairsButton;

    @FXML
    private Button diagnosingRepairsButton;

    @FXML
    private Button inProgressRepairsButton;

    @FXML
    private Button readyForCollectionButton;

    @FXML
    private Button collectedRepairsButton;

    @FXML
    private Button cancelledRepairsButton;

    @FXML
    private Button allSparePartsButton;

    @FXML
    private Button addSparePartButton;

    @FXML
    private Button lowStockPartsButton;

    @FXML
    private Button allInvoicesButton;

    @FXML
    public Button createInvoiceButton;

    @FXML
    private Button allPaymentsButton;

    @FXML
    private Button paymentHistoryButton;

    @FXML
    private Button allEmployeesButton;

    @FXML
    private Button addEmployeeButton;

    @FXML
    private Button repairReportsButton;

    @FXML
    private Button revenueReportsButton;

    @FXML
    private Button sparePartsReportsButton;

    @FXML
    private Button customerReportsButton;

    @FXML
    private Button technicianReportsButton;

    @FXML
    private Button logoutButton;

    @FXML
    private Button partsAllocationButton;

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label userRoleLabel;

    @FXML
    private final ContextMenu profileMenu = new ContextMenu();

    private Node dashboardContent;

    @FXML
    private void showProfileMenu(MouseEvent event) {
        if (profileMenu.isShowing()) {
            profileMenu.hide();
            return;
        }
        MenuItem profileItem = new MenuItem("My Profile");
        MenuItem passwordItem = new MenuItem("Change Password");
        MenuItem logoutItem = new MenuItem("Logout");
        logoutItem.setOnAction(e -> handleLogout());
        profileMenu.getItems().setAll(
                profileItem,
                passwordItem,
                new SeparatorMenuItem(),
                logoutItem
        );
        profileMenu.show(
                (Node) event.getSource(),
                Side.BOTTOM,
                0,
                5
        );
    }

    @FXML
    private void initialize() {
        dashboardContent = pageContent.getChildren().getFirst();
        UserDTO currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            welcomeLabel.setText("Welcome back, " + currentUser.getFullName() + "!");
            userRoleLabel.setText(currentUser.getRoleName().name());

        }
        assert currentUser != null;
        String fullName = currentUser.getFullName();
        String[] nameParts = fullName.trim().split("\\s+");
        String initials = nameParts[0].substring(0, 1).toUpperCase();
        if (nameParts.length > 1) {
            initials += nameParts[nameParts.length - 1]
                    .substring(0, 1).toUpperCase();
        }
        userInitialsLabel.setText(initials);
        setActiveMenuItem(dashboardButton);
    }

    private void setActiveMenuItem(Button selectedButton) {

        dashboardButton.getStyleClass().remove("menu-button-active");
        allCustomersButton.getStyleClass().remove("submenu-button-active");
        addCustomerButton.getStyleClass().remove("submenu-button-active");
        allRepairsButton.getStyleClass().remove("submenu-button-active");
        receivedRepairsButton.getStyleClass().remove("submenu-button-active");
        diagnosingRepairsButton.getStyleClass().remove("submenu-button-active");
        inProgressRepairsButton.getStyleClass().remove("submenu-button-active");
        readyForCollectionButton.getStyleClass().remove("submenu-button-active");
        collectedRepairsButton.getStyleClass().remove("submenu-button-active");
        cancelledRepairsButton.getStyleClass().remove("submenu-button-active");
        allSparePartsButton.getStyleClass().remove("submenu-button-active");
        addSparePartButton.getStyleClass().remove("submenu-button-active");
        lowStockPartsButton.getStyleClass().remove("submenu-button-active");
        allInvoicesButton.getStyleClass().remove("submenu-button-active");
        createInvoiceButton.getStyleClass().remove("submenu-button-active");
        allPaymentsButton.getStyleClass().remove("submenu-button-active");
        paymentHistoryButton.getStyleClass().remove("submenu-button-active");
        allEmployeesButton.getStyleClass().remove("submenu-button-active");
        addEmployeeButton.getStyleClass().remove("submenu-button-active");
        repairReportsButton.getStyleClass().remove("submenu-button-active");
        revenueReportsButton.getStyleClass().remove("submenu-button-active");
        sparePartsReportsButton.getStyleClass().remove("submenu-button-active");
        customerReportsButton.getStyleClass().remove("submenu-button-active");
        technicianReportsButton.getStyleClass().remove("submenu-button-active");
        partsAllocationButton.getStyleClass().remove("submenu-button-active");

        if (selectedButton == dashboardButton) {
            dashboardButton.getStyleClass().add("menu-button-active");
        } else if (selectedButton == allCustomersButton) {
            allCustomersButton.getStyleClass().add("submenu-button-active");
        } else if (selectedButton == addCustomerButton) {
            addCustomerButton.getStyleClass().add("submenu-button-active");
        } else if (selectedButton == allRepairsButton) {
            allRepairsButton.getStyleClass().add("submenu-button-active");
        } else if (selectedButton == receivedRepairsButton
                || selectedButton == diagnosingRepairsButton
                || selectedButton == inProgressRepairsButton
                || selectedButton == readyForCollectionButton
                || selectedButton == collectedRepairsButton
                || selectedButton == cancelledRepairsButton) {
            selectedButton.getStyleClass().add("submenu-button-active");
        } else if (selectedButton == allSparePartsButton
                || selectedButton == addSparePartButton
                || selectedButton == lowStockPartsButton) {
            selectedButton.getStyleClass().add("submenu-button-active");
        } else if (selectedButton == allInvoicesButton) {
            allInvoicesButton.getStyleClass().add("submenu-button-active");
        } else if (selectedButton == createInvoiceButton) {
            createInvoiceButton.getStyleClass().add("submenu-button-active");
        } else if (selectedButton == allPaymentsButton) {
            allPaymentsButton.getStyleClass().add("submenu-button-active");
        } else if (selectedButton == paymentHistoryButton)  {
            paymentHistoryButton.getStyleClass().add("submenu-button-active");
        } else if (selectedButton == allEmployeesButton) {
            allEmployeesButton.getStyleClass().add("submenu-button-active");
        } else if (selectedButton == addEmployeeButton) {
            addEmployeeButton.getStyleClass().add("submenu-button-active");
        } else if (selectedButton == repairReportsButton
                || selectedButton == revenueReportsButton
                || selectedButton == sparePartsReportsButton
                || selectedButton == customerReportsButton
                || selectedButton == technicianReportsButton) {
            selectedButton.getStyleClass().add("submenu-button-active");
        } else if (selectedButton == partsAllocationButton) {
            partsAllocationButton.getStyleClass().add("submenu-button-active");
        }
    }

    @FXML
    private void toggleRepairsSubmenu() {
        boolean isExpanded = !repairsSubmenu.isVisible();
        repairsSubmenu.setVisible(isExpanded);
        repairsSubmenu.setManaged(isExpanded);
    }

    @FXML
    public void toggleCustomersSubmenu() {
        boolean isExpanded = !customersSubmenu.isVisible();
        customersSubmenu.setVisible(isExpanded);
        customersSubmenu.setManaged(isExpanded);
    }

    @FXML
    public void toggleSparePartsSubmenu() {
        boolean isExpanded = !sparePartsSubmenu.isVisible();
        sparePartsSubmenu.setVisible(isExpanded);
        sparePartsSubmenu.setManaged(isExpanded);
    }

    @FXML
    public void toggleInvoicesSubmenu() {
        boolean isExpanded = !invoicesSubmenu.isVisible();
        invoicesSubmenu.setVisible(isExpanded);
        invoicesSubmenu.setManaged(isExpanded);
    }

    @FXML
    public void toggleUserManagementSubmenu() {
        boolean isExpanded = !userManagementSubmenu.isVisible();
        userManagementSubmenu.setVisible(isExpanded);
        userManagementSubmenu.setManaged(isExpanded);
    }

    @FXML
    public void toggleReportsSubmenu() {
        boolean isExpanded = !reportsSubmenu.isVisible();
        reportsSubmenu.setVisible(isExpanded);
        reportsSubmenu.setManaged(isExpanded);
    }

    @FXML
    private void openAllCustomers() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/edu/retech/view/AllCustomers.fxml")
            );
            Parent customersPage = loader.load();
            URL cssResource = Objects.requireNonNull(
                    getClass().getResource("/edu/retech/css/AllCustomers.css")
            );
            customersPage.getStylesheets().add(cssResource.toExternalForm());
            AllCustomersController controller = loader.getController();
            controller.setAddCustomerNavigation(this::openAddCustomer);
            controller.setCustomerDetailsNavigation(this::openCustomerDetails);
            pageContent.getChildren().setAll(customersPage);
            setActiveMenuItem(allCustomersButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    @FXML
    public void openDashboard() {
        pageContent.getChildren().setAll(dashboardContent);
        setActiveMenuItem(dashboardButton);
    }

    @FXML
    public void openAddCustomer() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/AddCustomer.fxml"
                    )
            );
            Parent page = loader.load();
            page.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource(
                            "/edu/retech/css/AddCustomer.css"
                    )).toExternalForm()
            );
            AddCustomerController controller = loader.getController();
            controller.setCancelNavigation(this::openAllCustomers);
            pageContent.getChildren().setAll(page);
            setActiveMenuItem(addCustomerButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    @FXML
    public void openAllRepairs() {
        loadRepairsPage("All Status", allRepairsButton);
    }

    @FXML
    private void openNewRepair() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/NewRepair.fxml"
                    )
            );
            Parent newRepairPage = loader.load();
            NewRepairController controller = loader.getController();
            controller.setCancelNavigation(this::openAllRepairs);
            controller.setSuccessNavigation(this::openAllRepairs);
            newRepairPage.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource(
                            "/edu/retech/css/NewRepair.css"
                    )).toExternalForm()
            );
            pageContent.getChildren().setAll(newRepairPage);
            setActiveMenuItem(allRepairsButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    @FXML
    private void openRepairDetails(RepairListDTO repairListDTO) {
        openRepairDetailsById(repairListDTO.getRepairId());
    }

    private void openRepairDetailsById(int repairId) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/RepairDetails.fxml"
                    )
            );
            Parent repairDetailsPage = loader.load();
            repairDetailsPage.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource(
                            "/edu/retech/css/RepairDetails.css"
                    )).toExternalForm()
            );
            RepairDetailsController controller = loader.getController();
            controller.setBackNavigation(this::openAllRepairs);
            controller.setEditRepairNavigation(this::openEditRepair);
            controller.setRepairId(repairId);
            pageContent.getChildren().setAll(repairDetailsPage);
            setActiveMenuItem(allRepairsButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    private void openEditRepair(int repairId) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/EditRepair.fxml"
                    )
            );
            Parent editRepairPage = loader.load();
            editRepairPage.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource(
                            "/edu/retech/css/EditRepair.css"
                    )).toExternalForm()
            );
            EditRepairController controller = loader.getController();
            controller.setRepairId(repairId);
            controller.setBackAndCancelButtonNavigation(
                    () -> openRepairDetailsById(repairId)
            );
            pageContent.getChildren().setAll(editRepairPage);
            setActiveMenuItem(allRepairsButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load Edit Repair page.", e);
        }
    }

    @FXML
    private void openStatusRepairs(ActionEvent event) {
        Button selectedButton = (Button) event.getSource();
        String repairStatus = selectedButton.getText();
        loadRepairsPage(repairStatus, selectedButton);
    }

    private void loadRepairsPage(String status, Button selectedButton) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/AllRepairs.fxml"
                    )
            );
            Parent repairsPage = loader.load();
            repairsPage.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource(
                            "/edu/retech/css/AllRepairs.css"
                    )).toExternalForm()
            );
            pageContent.getChildren().setAll(repairsPage);
            AllRepairsController controller = loader.getController();
            controller.setStatusFilter(status);
            controller.setNewRepairNavigation(this::openNewRepair);
            controller.setRepairDetailsNavigation(this::openRepairDetails);
            setActiveMenuItem(selectedButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    @FXML
    public void openAllSpareParts() {
        loadSparePartsPage("All Stock", allSparePartsButton);
    }

    @FXML
    public void openLowStockParts() {
        loadSparePartsPage("Low Stock", lowStockPartsButton);
    }

    @FXML
    private void openAddSparePart() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/AddSparePart.fxml"
                    )
            );
            Parent addSparePartPage = loader.load();
            addSparePartPage.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource(
                            "/edu/retech/css/AddSparePart.css"
                    )).toExternalForm()
            );
            AddSparePartController controller = loader.getController();
            controller.setBackNavigation(this::openAllSpareParts);
            pageContent.getChildren().setAll(addSparePartPage);
            setActiveMenuItem(addSparePartButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    private void loadSparePartsPage(String stockStatus, Button selectedButton) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/AllSpareParts.fxml"
                    )
            );
            Parent sparePartsPage = loader.load();
            sparePartsPage.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource(
                            "/edu/retech/css/AllSpareParts.css"
                    )).toExternalForm()
            );
            AllSparePartsController controller = loader.getController();
            controller.setStockFilter(stockStatus);
            controller.setAddPartNavigation(this::openAddSparePart);
            controller.setEditPartNavigation(
                    sparePart -> openEditSparePart(
                            sparePart,
                            stockStatus,
                            selectedButton
                    )
            );
            pageContent.getChildren().setAll(sparePartsPage);
            setActiveMenuItem(selectedButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    @FXML
    public void openAllInvoices() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/AllInvoices.fxml"
                    )
            );
            Parent invoicesPage = loader.load();
            invoicesPage.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource(
                            "/edu/retech/css/AllInvoices.css"
                    )).toExternalForm()
            );
            AllInvoicesController controller = loader.getController();
            controller.setCreateInvoiceNavigation(this::openCreateInvoice);
            controller.setInvoiceDetailsNavigation(this::openInvoiceDetails);
            pageContent.getChildren().setAll(invoicesPage);
            setActiveMenuItem(allInvoicesButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    @FXML
    public void openCreateInvoice() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/CreateInvoice.fxml"
                    )
            );
            Parent createInvoicePage = loader.load();
            createInvoicePage.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource(
                            "/edu/retech/css/CreateInvoice.css"
                    )).toExternalForm()
            );
            CreateInvoiceController controller = loader.getController();
            controller.setCancelNavigation(this::openAllInvoices);
            pageContent.getChildren().setAll(createInvoicePage);
            setActiveMenuItem(createInvoiceButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    @FXML
    private void openInvoiceDetails(InvoiceDTO invoiceDTO) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/InvoiceDetails.fxml"
                    )
            );
            Parent invoiceDetailsPage = loader.load();
            invoiceDetailsPage.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource(
                            "/edu/retech/css/InvoiceDetails.css"
                    )).toExternalForm()
            );
            InvoiceDetailsController controller = loader.getController();
            controller.setBackNavigation(this::openAllInvoices);
            controller.setInvoice(invoiceDTO);
            pageContent.getChildren().setAll(invoiceDetailsPage);
            setActiveMenuItem(allInvoicesButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    @FXML
    private void openAllPayments() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/AllPayments.fxml"
                    )
            );
            Parent invoiceDetailsPage = loader.load();
            invoiceDetailsPage.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource(
                            "/edu/retech/css/AllPayments.css"
                    )).toExternalForm()
            );
            pageContent.getChildren().setAll(invoiceDetailsPage);
            setActiveMenuItem(allPaymentsButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    @FXML
    private void openPaymentHistory() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/PaymentHistory.fxml"
                    )
            );
            Parent invoiceDetailsPage = loader.load();
            invoiceDetailsPage.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource(
                            "/edu/retech/css/PaymentHistory.css"
                    )).toExternalForm()
            );
            PaymentHistoryController controller = loader.getController();
            controller.setBackNavigation(this::openAllPayments);
            controller.setPaymentDetailsNavigation(this::openPaymentDetails);
            pageContent.getChildren().setAll(invoiceDetailsPage);
            setActiveMenuItem(paymentHistoryButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    private void openPaymentDetails(PaymentDTO paymentDTO) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/PaymentDetails.fxml"
                    )
            );
            Parent paymentDetailsPage = loader.load();
            paymentDetailsPage.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource(
                            "/edu/retech/css/PaymentDetails.css"
                    )).toExternalForm()
            );
            PaymentDetailsController controller = loader.getController();
            controller.setPaymentDetails(paymentDTO);
            controller.setBackNavigation(this::openPaymentHistory);
            pageContent.getChildren().setAll(paymentDetailsPage);
            setActiveMenuItem(paymentHistoryButton);

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load Payment Details UI.", e);
        }
    }

    @FXML
    private void openAllEmployees() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/AllEmployees.fxml"
                    )
            );
            Parent invoiceDetailsPage = loader.load();
            invoiceDetailsPage.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource(
                            "/edu/retech/css/AllEmployees.css"
                    )).toExternalForm()
            );
            AllEmployeesController controller = loader.getController();
            controller.setAddEmployeeNavigation(this::openAddEmployee);
            controller.setEmployeeDetailsNavigation(this::openEmployeeDetails);
            pageContent.getChildren().setAll(invoiceDetailsPage);
            setActiveMenuItem(allEmployeesButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    @FXML
    private void openAddEmployee() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/UserRegistration.fxml"
                    )
            );
            Parent registrationPage = loader.load();
            UserRegistrationController controller = loader.getController();
            controller.setCancelNavigation(this::openAllEmployees);
            pageContent.getChildren().setAll(registrationPage);
            setActiveMenuItem(addEmployeeButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    @FXML
    private void openEmployeeDetails() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/EmployeeDetails.fxml"
                    )
            );
            Parent employeeDetailsPage = loader.load();
            employeeDetailsPage.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource(
                            "/edu/retech/css/EmployeeDetails.css"
                    )).toExternalForm()
            );
            EmployeeDetailsController controller = loader.getController();
            controller.setBackNavigation(this::openAllEmployees);
            controller.setEditNavigation(this::openEditEmployee);
            pageContent.getChildren().setAll(employeeDetailsPage);
            setActiveMenuItem(allEmployeesButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    @FXML
    private void openEditEmployee() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/EditEmployee.fxml"
                    )
            );
            Parent editEmployeePage = loader.load();
            editEmployeePage.getStylesheets().add(
                    Objects.requireNonNull(getClass().getResource(
                            "/edu/retech/css/EditEmployee.css"
                    )).toExternalForm()
            );
            EditEmployeeController controller = loader.getController();
            controller.setCancelNavigation(this::openEmployeeDetails);
            pageContent.getChildren().setAll(editEmployeePage);
            setActiveMenuItem(allEmployeesButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    @FXML
    private void openReport(ActionEvent event) {
        Button selectedButton = (Button) event.getSource();
        String reportType = selectedButton.getText();
        loadReportPage(reportType, selectedButton);
    }

    private void loadReportPage(String reportType, Button selectedButton) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/edu/retech/view/Reports.fxml")
            );
            Parent reportsPage = loader.load();
            reportsPage.getStylesheets().add(
                    Objects.requireNonNull(
                            getClass().getResource("/edu/retech/css/Reports.css")
                    ).toExternalForm()
            );
            ReportsController controller = loader.getController();
            controller.setReportType(reportType);
            pageContent.getChildren().setAll(reportsPage);
            setActiveMenuItem(selectedButton);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load the requested UI.", e);
        }
    }

    @FXML
    private void handleLogout() {

        try {
            Parent loginPage = FXMLLoader.load(
                    Objects.requireNonNull(
                            getClass().getResource("/edu/retech/view/Login.fxml")
                    )
            );
            Stage stage = (Stage) pageContent.getScene().getWindow();
            SessionManager.clearSession();
            profileMenu.hide();
            stage.setScene(new Scene(loginPage));
            stage.setWidth(1100);
            stage.setHeight(700);
            stage.centerOnScreen();

        } catch (IOException e) {
            logger.log(
                    Level.SEVERE,
                    "Failed to logout and load the login screen.",
                    e
            );
        }
    }

    @FXML
    private void openCustomerDetails(CustomerDTO customer) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/CustomerDetails.fxml"
                    )
            );
            Parent customerDetailsPage = loader.load();
            customerDetailsPage.getStylesheets().add(
                    Objects.requireNonNull(
                            getClass().getResource(
                                    "/edu/retech/css/CustomerDetails.css"
                            )
                    ).toExternalForm()
            );
            CustomerDetailsController controller = loader.getController();
            controller.setCustomer(customer);
            controller.setBackNavigation(this::openAllCustomers);
            controller.setEditNavigation(this::openEditCustomer);
            pageContent.getChildren().setAll(customerDetailsPage);
            setActiveMenuItem(allCustomersButton);
        } catch (IOException e) {
            logger.log(
                    Level.SEVERE,
                    "Failed to load customer details.",
                    e
            );
        }
    }

    @FXML
    private void openEditCustomer(CustomerDTO customer) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/EditCustomer.fxml"
                    )
            );
            Parent editCustomerPage = loader.load();
            editCustomerPage.getStylesheets().add(
                    Objects.requireNonNull(
                            getClass().getResource(
                                    "/edu/retech/css/EditCustomer.css"
                            )
                    ).toExternalForm()
            );
            EditCustomerController controller = loader.getController();
            controller.setCustomer(customer);
            controller.setCancelNavigation(() -> openCustomerDetails(customer));
            controller.setCustomerDetailsNavigation(this::openCustomerDetails);
            pageContent.getChildren().setAll(editCustomerPage);
            setActiveMenuItem(allCustomersButton);
        } catch (IOException e) {

            logger.log(
                    Level.SEVERE,
                    "Failed to load edit customer page.",
                    e
            );
        }
    }

    @FXML
    private void openEditSparePart(SparePartDTO sparePart, String stockStatus, Button selectedButton) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/EditSparePart.fxml"
                    )
            );
            Parent editSparePartPage = loader.load();
            editSparePartPage.getStylesheets().add(
                    Objects.requireNonNull(
                            getClass().getResource(
                                    "/edu/retech/css/EditSparePart.css"
                            )
                    ).toExternalForm()
            );
            EditSparePartController controller = loader.getController();
            controller.setSparePart(sparePart);
            controller.setCancelNavigation(
                    () -> loadSparePartsPage(stockStatus, selectedButton)
            );
            controller.setUpdateNavigation(
                    () -> loadSparePartsPage(stockStatus, selectedButton)
            );
            pageContent.getChildren().setAll(editSparePartPage);
            setActiveMenuItem(selectedButton);
        } catch (IOException e) {
            logger.log(
                    Level.SEVERE,
                    "Failed to load edit spare part page.",
                    e
            );
        }
    }

    @FXML
    public void openPartsAllocation() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/RepairPartsAllocation.fxml"
                    )
            );
            Parent allocationPage = loader.load();
            allocationPage.getStylesheets().add(
                    Objects.requireNonNull(
                            getClass().getResource(
                                    "/edu/retech/css/RepairPartsAllocation.css"
                            )
                    ).toExternalForm()
            );
            pageContent.getChildren().setAll(allocationPage);
            setActiveMenuItem(partsAllocationButton);
        } catch (IOException e) {
            logger.log(
                    Level.SEVERE,
                    "Failed to load Repair Parts Allocation page.",
                    e
            );
        }
    }

}

