package com.recallx.ui.screens;

import com.recallx.dao.AdminDAO;
import com.recallx.model.Admin;
import com.recallx.model.AppInfo;
import com.recallx.util.AlertUtil;
import com.recallx.util.SessionManager;
import com.recallx.util.ThemeManager;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AdminAppInfoView extends VBox {
    private final AdminDAO dao = new AdminDAO();
    private final Admin admin = (Admin) SessionManager.getCurrentUser();
    private final ListView<AppInfo> infoList = new ListView<>();
    private final TextField titleField = new TextField();
    private final TextArea contentArea = new TextArea();
    private final Label typeBadge = new Label("LOADING");
    private final Button saveBtn = new Button("Save changes");

    public AdminAppInfoView() {
        ThemeManager.bindToRoot(this);
        boolean dark = ThemeManager.isDarkMode();

        String textMuted = dark ? "#94A3B8" : "#64748B";
        String textPrimary = dark ? "#F8FAFC" : "#0F172A";

        setSpacing(20);
        setPadding(new Insets(6, 10, 28, 10));

        // --- HEADER ---
        VBox headerBox = new VBox(4);
        Label title = new Label("Application Information");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Manage public system announcements, guides, and support details.");
        subtitle.getStyleClass().add("page-subtitle");
        headerBox.getChildren().addAll(title, subtitle);

        // --- LEFT COLUMN: SECTION SELECTOR CARD ---
        VBox listCard = new VBox(12);
        listCard.getStyleClass().add("card");
        listCard.setPrefWidth(290);
        listCard.setMinWidth(260);

        Label listHeader = new Label("Info sections");
        listHeader.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");

        Label listPlaceholder = new Label("Loading sections...");
        listPlaceholder.setStyle("-fx-font-size: 12.5px; -fx-text-fill: " + textMuted + ";");
        infoList.setPlaceholder(listPlaceholder);
        infoList.setPrefHeight(340);
        VBox.setVgrow(infoList, Priority.ALWAYS);

        infoList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(AppInfo item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    VBox cellBox = new VBox(3);
                    Label nameLbl = new Label(item.getTitle());
                    nameLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
                    Label typeLbl = new Label(item.getInfoType());
                    typeLbl.setStyle("-fx-font-size: 11px; -fx-opacity: 0.75;");
                    cellBox.getChildren().addAll(nameLbl, typeLbl);
                    setText(null);
                    setGraphic(cellBox);
                }
            }
        });

        listCard.getChildren().addAll(listHeader, infoList);

        // --- RIGHT COLUMN: CONTENT EDITOR CARD ---
        VBox editor = new VBox(16);
        editor.getStyleClass().add("card");
        HBox.setHgrow(editor, Priority.ALWAYS);

        HBox editorTop = new HBox(10);
        editorTop.setAlignment(Pos.CENTER_LEFT);
        Label editorTitle = new Label("Section details");
        editorTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        typeBadge.setStyle(
                "-fx-background-color: #EEF2FF;" +
                "-fx-text-fill: #4F46E5;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 10 4 10;" +
                "-fx-background-radius: 999;"
        );
        editorTop.getChildren().addAll(editorTitle, spacer, typeBadge);

        VBox titleGroup = new VBox(6);
        Label titleLbl = new Label("Title");
        titleLbl.getStyleClass().add("field-label");
        titleField.setPromptText("Section title...");
        titleGroup.getChildren().addAll(titleLbl, titleField);

        VBox contentGroup = new VBox(6);
        Label contentLbl = new Label("Content");
        contentLbl.getStyleClass().add("field-label");
        contentArea.setPromptText("Enter section content...");
        contentArea.setWrapText(true);
        contentArea.setPrefRowCount(9);
        VBox.setVgrow(contentArea, Priority.ALWAYS);
        contentGroup.getChildren().addAll(contentLbl, contentArea);
        VBox.setVgrow(contentGroup, Priority.ALWAYS);

        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setCursor(Cursor.HAND);
        saveBtn.setDisable(true);

        HBox actionRow = new HBox(saveBtn);
        actionRow.setAlignment(Pos.CENTER_RIGHT);

        saveBtn.setOnAction(e -> {
            AppInfo sel = infoList.getSelectionModel().getSelectedItem();
            if (sel == null) return;

            String newTitle = titleField.getText().trim();
            String newContent = contentArea.getText().trim();
            if (newTitle.isEmpty() || newContent.isEmpty()) {
                AlertUtil.error("Validation Error", "Title and content cannot be empty.");
                return;
            }

            int infoId = sel.getInfoId();
            int adminId = admin.getUserId();

            saveBtn.setDisable(true);
            saveBtn.setText("Saving...");

            CompletableFuture.runAsync(() -> {
                try {
                    dao.updateAppInfo(infoId, adminId, newTitle, newContent);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }).thenRun(() -> Platform.runLater(() -> {
                saveBtn.setDisable(false);
                saveBtn.setText("Save changes");
                AlertUtil.info("Saved", "Application information updated.");
                load(infoId);
            })).exceptionally(ex -> {
                Platform.runLater(() -> {
                    saveBtn.setDisable(false);
                    saveBtn.setText("Save changes");
                    AlertUtil.error("Error", ex.getCause().getMessage());
                });
                return null;
            });
        });

        infoList.getSelectionModel().selectedItemProperty().addListener((obs, oldV, item) -> {
            if (item != null) {
                typeBadge.setText(item.getInfoType().toUpperCase());
                titleField.setText(item.getTitle());
                contentArea.setText(item.getContent());
                saveBtn.setDisable(false);
            }
        });

        editor.getChildren().addAll(editorTop, titleGroup, contentGroup, actionRow);

        HBox mainLayout = new HBox(18, listCard, editor);
        getChildren().addAll(headerBox, mainLayout);

        load(null);
    }

    private void load(Integer selectInfoId) {
        CompletableFuture.supplyAsync(() -> {
            try {
                return dao.getAllAppInfo();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }).thenAccept(items -> Platform.runLater(() -> {
            infoList.getItems().setAll(items);
            if (items.isEmpty()) {
                infoList.setPlaceholder(new Label("No info entries found."));
                return;
            }
            if (selectInfoId != null) {
                items.stream()
                        .filter(i -> i.getInfoId() == selectInfoId)
                        .findFirst()
                        .ifPresentOrElse(
                                infoList.getSelectionModel()::select,
                                () -> infoList.getSelectionModel().selectFirst()
                        );
            } else {
                infoList.getSelectionModel().selectFirst();
            }
        })).exceptionally(ex -> {
            Platform.runLater(() -> AlertUtil.error("Error", ex.getCause().getMessage()));
            return null;
        });
    }
}