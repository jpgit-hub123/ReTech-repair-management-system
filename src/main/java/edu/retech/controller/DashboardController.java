package edu.retech.controller;

import edu.retech.model.dto.UserDTO;
import edu.retech.util.SessionManager;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

public class DashboardController {

    @FXML
    public Label userInitialsLabel;

    @FXML
    public VBox repairsSubmenu;

    @FXML
    public VBox customersSubmenu;

    @FXML
    public VBox sparePartsSubmenu;

    @FXML
    public VBox invoicesSubmenu;

    @FXML
    public VBox userManagementSubmenu;

    @FXML
    public VBox reportsSubmenu;

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label userRoleLabel;

    @FXML
    private final ContextMenu profileMenu = new ContextMenu();

    @FXML
    private void showProfileMenu(MouseEvent event) {
        if (profileMenu.isShowing()) {
            profileMenu.hide();
            return;
        }
        MenuItem profileItem = new MenuItem("My Profile");
        MenuItem passwordItem = new MenuItem("Change Password");
        MenuItem logoutItem = new MenuItem("Logout");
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
}
