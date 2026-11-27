package com.recallx.ui.screens;

import com.recallx.dao.AdminDAO;
import com.recallx.model.Admin;
import com.recallx.model.Report;
import com.recallx.util.AlertUtil;
import com.recallx.util.SessionManager;
import com.recallx.util.ThemeManager;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.concurrent.CompletableFuture;

public class AdminReportedContentView extends VBox {
    private final AdminDAO dao = new AdminDAO();
    private final Admin admin = (Admin) SessionManager.getCurrentUser();
    private final TableView<Report> table = new TableView<>();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final VBox detailCard = new VBox(14);

    public AdminReportedContentView() {
        ThemeManager.bindToRoot(this);
        boolean dark = ThemeManager.isDarkMode();

        String textMuted = dark ? "#94A3B8" : "#64748B";
        String textPrimary = dark ? "#F8FAFC" : "#0F172A";

        setSpacing(20);
        setPadding(new Insets(6, 10, 28, 10));

        // --- HEADER ---
        HBox headerRow = new HBox(16);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox headerBox = new VBox(4);
        Label title = new Label("Reported Content");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Review flagged questions and take moderation action.");
        subtitle.getStyleClass().add("page-subtitle");
        headerBox.getChildren().addAll(title, subtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox filterBox = new HBox(10);
        filterBox.setAlignment(Pos.CENTER_LEFT);
        Label filterLbl = new Label("Status:");
        filterLbl.getStyleClass().add("field-label");

        statusFilter.getItems().addAll("Pending", "Resolved", "Dismissed", "All");
        statusFilter.getSelectionModel().selectFirst();
        statusFilter.setOnAction(e -> refresh());

        filterBox.getChildren().addAll(filterLbl, statusFilter);
        headerRow.getChildren().addAll(headerBox, headerSpacer, filterBox);

        // --- TABLE ---
        VBox tableCard = new VBox(12);
        tableCard.getStyleClass().add("card");
        HBox.setHgrow(tableCard, Priority.ALWAYS);

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(420);
        VBox.setVgrow(table, Priority.ALWAYS);

        Label loadingPlaceholder = new Label("Loading reports...");
        loadingPlaceholder.setStyle("-fx-font-size: 13px; -fx-text-fill: " + textMuted + ";");
        table.setPlaceholder(loadingPlaceholder);

        TableColumn<Report, String> cQ = new TableColumn<>("Reported question");
        cQ.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getQuestionSnapshot()));

        TableColumn<Report, String> cReason = new TableColumn<>("Reason");
        cReason.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getReason()));

        TableColumn<Report, String> cStatus = new TableColumn<>("Status");
        cStatus.setPrefWidth(120);
        cStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        cStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label pill = new Label(status);
                    String bg = switch (status) {
                        case "Resolved" -> "#ECFDF5";
                        case "Dismissed" -> "#F1F5F9";
                        default -> "#FFFBEB";
                    };
                    String fg = switch (status) {
                        case "Resolved" -> "#047857";
                        case "Dismissed" -> "#475569";
                        default -> "#B45309";
                    };
                    pill.setStyle(
                            "-fx-background-color: " + bg + ";" +
                            "-fx-text-fill: " + fg + ";" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 11.5px;" +
                            "-fx-padding: 3 10 3 10;" +
                            "-fx-background-radius: 999;"
                    );
                    setGraphic(pill);
                    setText(null);
                }
            }
        });

        table.getColumns().addAll(cQ, cReason, cStatus);
        tableCard.getChildren().add(table);

        // --- DETAIL PANEL ---
        detailCard.getStyleClass().add("card");
        detailCard.setPrefWidth(380);
        detailCard.setMinWidth(340);
        renderEmptyDetail(textPrimary, textMuted);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, r) -> {
            if (r != null) {
                renderDetail(r, textPrimary, textMuted);
            }
        });

        HBox mainLayout = new HBox(18, tableCard, detailCard);
        getChildren().addAll(headerRow, mainLayout);
        refresh();
    }

    private void renderEmptyDetail(String textPrimary, String textMuted) {
        detailCard.getChildren().clear();
        Label head = new Label("Report Details");
        head.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");
        Label hint = new Label("Select a report from the table to inspect the flagged question and take action.");
        hint.setWrapText(true);
        hint.setStyle("-fx-font-size: 13px; -fx-text-fill: " + textMuted + ";");
        detailCard.getChildren().addAll(head, hint);
    }

    private void renderDetail(Report r, String textPrimary, String textMuted) {
        detailCard.getChildren().clear();

        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label head = new Label("Report #" + r.getReportId());
        head.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = new Label(r.getStatus().toUpperCase());
        statusBadge.setStyle(
                "-fx-background-color: #EEF2FF;" +
                "-fx-text-fill: #4F46E5;" +
                "-fx-font-size: 10.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 3 8 3 8;" +
                "-fx-background-radius: 999;"
        );
        topRow.getChildren().addAll(head, spacer, statusBadge);

        Label by = new Label("Reported by: " + r.getStudentName());
        by.setStyle("-fx-font-size: 12.5px; -fx-text-fill: " + textMuted + ";");

        VBox reasonGroup = new VBox(5);
        Label reasonLbl = new Label("Reason");
        reasonLbl.getStyleClass().add("field-label");
        TextArea reasonArea = new TextArea(r.getReason());
        reasonArea.setEditable(false);
        reasonArea.setWrapText(true);
        reasonArea.setPrefRowCount(2);
        reasonGroup.getChildren().addAll(reasonLbl, reasonArea);

        VBox qGroup = new VBox(5);
        Label qLbl = new Label("Reported question snapshot");
        qLbl.getStyleClass().add("field-label");
        TextArea qArea = new TextArea(r.getQuestionSnapshot());
        qArea.setEditable(false);
        qArea.setWrapText(true);
        qArea.setPrefRowCount(3);
        qGroup.getChildren().addAll(qLbl, qArea);

        CheckBox removeQCheck = new CheckBox("Also remove the reported question");
        removeQCheck.setDisable(r.getQuestionId() == null);

        Button resolveBtn = new Button("Resolve");
        resolveBtn.getStyleClass().add("btn-success");
        resolveBtn.setCursor(Cursor.HAND);
        HBox.setHgrow(resolveBtn, Priority.ALWAYS);
        resolveBtn.setMaxWidth(Double.MAX_VALUE);

        Button dismissBtn = new Button("Dismiss");
        dismissBtn.getStyleClass().add("btn-secondary");
        dismissBtn.setCursor(Cursor.HAND);
        HBox.setHgrow(dismissBtn, Priority.ALWAYS);
        dismissBtn.setMaxWidth(Double.MAX_VALUE);

        resolveBtn.setOnAction(e -> updateReport(r, "Resolved", removeQCheck.isSelected(), resolveBtn, dismissBtn, textPrimary, textMuted));
        dismissBtn.setOnAction(e -> updateReport(r, "Dismissed", false, resolveBtn, dismissBtn, textPrimary, textMuted));

        HBox btnRow = new HBox(10, resolveBtn, dismissBtn);
        detailCard.getChildren().addAll(topRow, by, reasonGroup, qGroup, removeQCheck, btnRow);
    }

    private void updateReport(Report r, String status, boolean delQ, Button resolveBtn, Button dismissBtn, String textPrimary, String textMuted) {
        resolveBtn.setDisable(true);
        dismissBtn.setDisable(true);

        int reportId = r.getReportId();
        int adminId = admin.getUserId();
        Integer questionId = r.getQuestionId();

        CompletableFuture.runAsync(() -> {
            try {
                dao.reviewReport(reportId, adminId, status, delQ, questionId);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }).thenRun(() -> Platform.runLater(() -> {
            refresh();
            detailCard.getChildren().clear();
            Label doneTitle = new Label("Report #" + reportId + " " + status);
            doneTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");
            Label doneSub = new Label("Select another report from the table to continue reviewing.");
            doneSub.setWrapText(true);
            doneSub.setStyle("-fx-font-size: 12.5px; -fx-text-fill: " + textMuted + ";");
            detailCard.getChildren().addAll(doneTitle, doneSub);
        })).exceptionally(ex -> {
            Platform.runLater(() -> {
                resolveBtn.setDisable(false);
                dismissBtn.setDisable(false);
                AlertUtil.error("Error", ex.getCause().getMessage());
            });
            return null;
        });
    }

    private void refresh() {
        String selectedStatus = statusFilter.getValue();
        table.setPlaceholder(new Label("Loading reports..."));

        CompletableFuture.supplyAsync(() -> {
            try {
                return dao.getReports(selectedStatus);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }).thenAccept(reports -> Platform.runLater(() -> {
            table.getItems().setAll(reports);
            if (reports.isEmpty()) {
                table.setPlaceholder(new Label("No reports found for \"" + selectedStatus + "\"."));
            }
        })).exceptionally(ex -> {
            Platform.runLater(() -> AlertUtil.error("Error", ex.getCause().getMessage()));
            return null;
        });
    }
}