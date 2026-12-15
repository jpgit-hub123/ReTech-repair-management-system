package edu.retech.controller;

import edu.retech.enums.RepairPriority;
import edu.retech.enums.RepairStatus;
import edu.retech.model.dto.RepairDetailsDTO;
import edu.retech.model.dto.RepairStatusHistoryDTO;
import edu.retech.service.RepairService;
import edu.retech.service.RepairStatusHistoryService;
import edu.retech.service.impl.RepairServiceImpl;
import edu.retech.service.impl.RepairStatusHistoryServiceImpl;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.IntConsumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RepairDetailsController {

    @FXML
    private Button backButton;

    @FXML
    private Button updateStatusButton;

    @FXML
    private Label repairIdLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Label priorityLabel;

    @FXML
    private Label receivedDateLabel;

    @FXML
    private Label expectedDateLabel;

    @FXML
    private Label technicianLabel;

    @FXML
    private Label customerNameLabel;

    @FXML
    private Label phoneLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label addressLabel;

    @FXML
    private Label deviceTypeLabel;

    @FXML
    private Label brandLabel;

    @FXML
    private Label modelLabel;

    @FXML
    private Label serialNumberLabel;

    @FXML
    private Label reportedIssueLabel;

    @FXML
    private Label diagnosisLabel;

    @FXML
    private Label accessoriesLabel;

    @FXML
    private HBox timelineContainer;

    private IntConsumer editRepairNavigation;

    private int repairId;

    private RepairStatus currentStatus;

    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(
            "dd MMM yyyy", Locale.ENGLISH);

    private static final DateTimeFormatter TIMELINE_DATE_FORMATTER = DateTimeFormatter.ofPattern(
                    "dd MMM yyyy, hh:mm a",
                    Locale.ENGLISH
            );

    private static final Logger logger = Logger.getLogger(RepairDetailsController.class.getName());

    private final RepairService repairService = new RepairServiceImpl();

    private final RepairStatusHistoryService repairStatusHistoryService = new RepairStatusHistoryServiceImpl();

    public void setBackNavigation(Runnable navigationAction) {
        backButton.setOnAction(event ->
                navigationAction.run()
        );
    }

    public void setRepairId(int repairId) {

        this.repairId = repairId;
        loadDetailsOntoTheFields();
        loadStatusHistory();
    }

    private void loadDetailsOntoTheFields() {

        try {

            RepairDetailsDTO repairDetailsDTO = repairService.findRepairById(repairId);

            if (repairDetailsDTO == null) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Repair Not Found",
                        "No repair record found for ID: " + repairId
                );

                return;

            }

            currentStatus = repairDetailsDTO.getRepairStatus();

            repairIdLabel.setText("REPAIR_ID: " + repairDetailsDTO.getRepairId());
            statusLabel.setText(formatStatus(repairDetailsDTO.getRepairStatus()));
            priorityLabel.setText(formatPriority(repairDetailsDTO.getRepairPriority()));
            receivedDateLabel.setText(repairDetailsDTO.getReceivedDate().format(dateFormatter));

            if (repairDetailsDTO.getExpectedCompletionDate() == null) {

                expectedDateLabel.setText("---");
            } else {

                expectedDateLabel.setText(repairDetailsDTO.getExpectedCompletionDate().format(dateFormatter));
            }

            setLabelValue(repairDetailsDTO.getTechnicianName(), technicianLabel);
            customerNameLabel.setText(repairDetailsDTO.getCustomerName());
            phoneLabel.setText(repairDetailsDTO.getCustomerPhone());
            setLabelValue(repairDetailsDTO.getCustomerEmail(), emailLabel);
            setLabelValue(repairDetailsDTO.getCustomerAddress(), addressLabel);
            deviceTypeLabel.setText(repairDetailsDTO.getDeviceType());
            brandLabel.setText(repairDetailsDTO.getBrand());
            setLabelValue(repairDetailsDTO.getModel(), modelLabel);
            setLabelValue(repairDetailsDTO.getSerialNumber(), serialNumberLabel);
            reportedIssueLabel.setText(repairDetailsDTO.getReportedIssue());
            setLabelValue(repairDetailsDTO.getDiagnosis(), diagnosisLabel);
            setLabelValue(repairDetailsDTO.getAccessories(), accessoriesLabel);

        } catch (SQLException e) {

            logger.log(
                    Level.SEVERE,
                    "Failed to load repair details. Repair ID: " + repairId,
                    e
            );

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to load repair details. Please try again."
            );
        }
    }

    private void loadStatusHistory() {

        try {

            List<RepairStatusHistoryDTO> allHistory = repairStatusHistoryService.findAllHistoryByRepairId(repairId);

            if (allHistory.isEmpty()) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Repair History is Not Found",
                        "No repair histories record found for ID: " + repairId
                );
                return;
            }
            updateStatusProgress(allHistory);

        } catch (SQLException e) {

            logger.log(
                    Level.SEVERE,
                    "Failed to load repair histories. Repair ID: " + repairId,
                    e
            );
            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to load repair histories. Please try again."
            );
        }
    }

    private void updateStatusProgress(List<RepairStatusHistoryDTO> allHistory) {

        timelineContainer.getChildren().clear();

        if (allHistory == null || allHistory.isEmpty()) {

            Label emptyLabel = new Label("No repair history available.");
            emptyLabel.getStyleClass().add("timeline-label");

            timelineContainer.getChildren().add(emptyLabel);
            return;
        }

        List<RepairStatus> normalStatuses = List.of(
                RepairStatus.RECEIVED,
                RepairStatus.DIAGNOSING,
                RepairStatus.IN_PROGRESS,
                RepairStatus.READY_FOR_COLLECTION,
                RepairStatus.COLLECTED
        );

        Map<RepairStatus, RepairStatusHistoryDTO> historyByStatus = new EnumMap<>(RepairStatus.class);

        for (RepairStatusHistoryDTO historyDTO : allHistory) {

            if (historyDTO.getNewStatus() != null) {

                historyByStatus.put(historyDTO.getNewStatus(), historyDTO);
            }
        }

        RepairStatusHistoryDTO latestHistoryDTO = allHistory.getLast();
        RepairStatus currentStatus = latestHistoryDTO.getNewStatus();

        List<RepairStatus> timelineStatuses;

        if (currentStatus == RepairStatus.CANCELLED) {

            timelineStatuses = new ArrayList<>();

            int previousStatusIndex = normalStatuses.indexOf(latestHistoryDTO.getPreviousStatus());

            if (previousStatusIndex >= 0) {

                timelineStatuses.addAll(normalStatuses.subList(0, previousStatusIndex + 1));
            }

        } else {

            timelineStatuses = new ArrayList<>(normalStatuses);

            if (currentStatus != null && !timelineStatuses.contains(currentStatus)) {

                timelineStatuses.add(currentStatus);
            }
        }

        int currentIndex = timelineStatuses.indexOf(currentStatus);

        for (int i = 0; i < timelineStatuses.size(); i++) {

            RepairStatus status = timelineStatuses.get(i);
            RepairStatusHistoryDTO statusHistory = historyByStatus.get(status);
            boolean isCurrent = status == currentStatus;
            boolean isCompleted = !isCurrent && i < currentIndex && statusHistory != null;
            boolean isPending = !isCurrent && !isCompleted;
            VBox timelineStep = createTimelineStep(
                    status,
                    statusHistory,
                    isCompleted,
                    isCurrent,
                    isPending
            );

            timelineContainer.getChildren().add(timelineStep);
            HBox.setHgrow(timelineStep, Priority.ALWAYS);

            if (i < timelineStatuses.size() - 1) {

                Region connector = new Region();

                connector.getStyleClass().add(
                        isCompleted
                                ? "timeline-line-active"
                                : "timeline-line"
                );

                connector.setMinWidth(8);
                HBox.setHgrow(connector, Priority.ALWAYS);
                timelineContainer.getChildren().add(connector);
            }
        }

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

    private String formatPriority(RepairPriority repairPriority) {

        if (repairPriority == null) {
            return "";
        }

        return switch (repairPriority) {
            case NORMAL -> "Normal";
            case URGENT -> "Urgent";
        };
    }

    private void setLabelValue(String value, Label label) {

        label.setText(Objects.requireNonNullElse(value, "---"));

    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {

        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private VBox createTimelineStep(RepairStatus status, RepairStatusHistoryDTO history, boolean completed,
            boolean current, boolean pending) {

        VBox timelineStep = new VBox(7);
        timelineStep.setAlignment(Pos.CENTER);
        Label indicator = new Label(current ? "●" : completed ? "✓" : "○");

        if (current) {
            indicator.getStyleClass().add("timeline-current");

        } else if (completed) {
            indicator.getStyleClass().add("timeline-completed");

        } else {
            indicator.getStyleClass().add("timeline-pending");
        }

        Label statusLabel = new Label(formatStatus(status));
        statusLabel.setWrapText(true);
        statusLabel.getStyleClass().add(current ? "timeline-label-active" : "timeline-label");
        timelineStep.getChildren().addAll(indicator, statusLabel);

        if (history != null) {

            String previousStatus = history.getPreviousStatus() == null
                    ? "Initial Status"
                    : "From: " + formatStatus(history.getPreviousStatus());

            Label previousStatusLabel = new Label(previousStatus);
            previousStatusLabel.getStyleClass().add("timeline-label");

            String changedDate = history.getChangedAt() == null
                    ? "---"
                    : history.getChangedAt().format(TIMELINE_DATE_FORMATTER);

            Label dateLabel = new Label(changedDate);
            dateLabel.getStyleClass().add("timeline-label");

            String changedUser = history.getChangedUser() == null || history.getChangedUser().isBlank()
                    ? "---"
                    : history.getChangedUser();

            Label userLabel = new Label("By: " + changedUser);
            userLabel.getStyleClass().add("timeline-label");

            timelineStep.getChildren().addAll(
                    previousStatusLabel,
                    dateLabel,
                    userLabel
            );

        } else if (pending) {

            Label pendingLabel = new Label("Pending");
            pendingLabel.getStyleClass().add("timeline-label");

            timelineStep.getChildren().add(pendingLabel);
        }

        return timelineStep;
    }

    @FXML
    private void handleUpdateStatus() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/edu/retech/view/UpdateRepairStatus.fxml"
                    )
            );
            Parent dialogRoot = loader.load();

            dialogRoot.getStylesheets().add(
                    Objects.requireNonNull(
                            getClass().getResource(
                                    "/edu/retech/css/UpdateRepairStatus.css"
                            )
                    ).toExternalForm()
            );

            UpdateRepairStatusController controller = loader.getController();
            controller.setRepairData(repairId, currentStatus);
            controller.setOnStatusUpdated(() -> {
                loadDetailsOntoTheFields();
                loadStatusHistory();
            });

            Stage dialog = new Stage();
            dialog.initOwner(updateStatusButton.getScene().getWindow());
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.setTitle("Update Repair Status");
            dialog.setResizable(false);
            dialog.setScene(new Scene(dialogRoot));

            dialog.showAndWait();

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to open status update dialog.", e);
        }
    }

    public void setEditRepairNavigation(IntConsumer navigationOnAction) {
        this.editRepairNavigation = navigationOnAction;
    }

    @FXML
    private void handleEditRepair() {
        if (editRepairNavigation != null) {
            editRepairNavigation.accept(repairId);
        }
    }
}