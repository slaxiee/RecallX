package com.recallx.ui.screens;

import com.recallx.dao.UserDAO;
import com.recallx.model.Student;
import com.recallx.util.AlertUtil;
import com.recallx.util.ThemeManager;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.concurrent.CompletableFuture;

public class AdminStudentAccountsView extends VBox {
    private final UserDAO userDAO = new UserDAO();
    private final TableView<Student> table = new TableView<>();
    private final TextField searchField = new TextField();
    private final Button searchBtn = new Button("Search");

    public AdminStudentAccountsView() {
        ThemeManager.bindToRoot(this);
        boolean dark = ThemeManager.isDarkMode();
        String textMuted = dark ? "#94A3B8" : "#64748B";

        setSpacing(20);
        setPadding(new Insets(6, 10, 28, 10));

        // --- HEADER & SEARCH BAR ---
        HBox headerRow = new HBox(16);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox headerBox = new VBox(4);
        Label title = new Label("Student Accounts");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Manage registered student accounts, activation status, and access.");
        subtitle.getStyleClass().add("page-subtitle");
        headerBox.getChildren().addAll(title, subtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        searchField.setPromptText("Search by name or email...");
        searchField.setPrefWidth(280);
        searchField.setOnAction(e -> refresh());

        searchBtn.getStyleClass().add("btn-secondary");
        searchBtn.setCursor(Cursor.HAND);
        searchBtn.setOnAction(e -> refresh());

        HBox searchBar = new HBox(10, searchField, searchBtn);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        headerRow.getChildren().addAll(headerBox, headerSpacer, searchBar);

        // --- TABLE CARD ---
        VBox tableCard = new VBox(12);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(440);
        VBox.setVgrow(table, Priority.ALWAYS);

        Label loadingPlaceholder = new Label("Loading student accounts...");
        loadingPlaceholder.setStyle("-fx-font-size: 13px; -fx-text-fill: " + textMuted + ";");
        table.setPlaceholder(loadingPlaceholder);

        TableColumn<Student, String> cName = new TableColumn<>("Name");
        cName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));

        TableColumn<Student, String> cEmail = new TableColumn<>("Email");
        cEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));

        TableColumn<Student, String> cCourse = new TableColumn<>("Course");
        cCourse.setPrefWidth(130);
        cCourse.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCourse()));

        TableColumn<Student, String> cStatus = new TableColumn<>("Status");
        cStatus.setPrefWidth(120);
        cStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAccountStatus()));
        cStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    boolean active = "Active".equals(status);
                    Label pill = new Label(status);
                    pill.setStyle(
                            "-fx-background-color: " + (active ? "#ECFDF5" : "#FEF2F2") + ";" +
                            "-fx-text-fill: " + (active ? "#047857" : "#B91C1C") + ";" +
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

        TableColumn<Student, Void> cAct = new TableColumn<>("Actions");
        cAct.setPrefWidth(210);
        cAct.setCellFactory(col -> new TableCell<>() {
            final Button toggleBtn = new Button();
            final Button delBtn = new Button("Delete");
            final HBox pane = new HBox(8, toggleBtn, delBtn);

            {
                pane.setAlignment(Pos.CENTER_LEFT);
                toggleBtn.setCursor(Cursor.HAND);
                delBtn.setCursor(Cursor.HAND);
                delBtn.getStyleClass().add("btn-danger");

                toggleBtn.setOnAction(e -> {
                    Student st = getTableView().getItems().get(getIndex());
                    String next = "Active".equals(st.getAccountStatus()) ? "Deactivated" : "Active";
                    int userId = st.getUserId();

                    toggleBtn.setDisable(true);
                    delBtn.setDisable(true);

                    CompletableFuture.runAsync(() -> {
                        try {
                            userDAO.updateAccountStatus(userId, next);
                        } catch (Exception ex) {
                            throw new RuntimeException(ex);
                        }
                    }).thenRun(() -> Platform.runLater(AdminStudentAccountsView.this::refresh))
                      .exceptionally(ex -> {
                          Platform.runLater(() -> {
                              toggleBtn.setDisable(false);
                              delBtn.setDisable(false);
                              AlertUtil.error("Error", ex.getCause().getMessage());
                          });
                          return null;
                      });
                });

                delBtn.setOnAction(e -> {
                    Student st = getTableView().getItems().get(getIndex());
                    if (AlertUtil.confirm("Delete Student Account", "Permanently delete account for " + st.getFullName() + "?")) {
                        int userId = st.getUserId();
                        toggleBtn.setDisable(true);
                        delBtn.setDisable(true);

                        CompletableFuture.runAsync(() -> {
                            try {
                                userDAO.deleteStudentAccount(userId);
                            } catch (Exception ex) {
                                throw new RuntimeException(ex);
                            }
                        }).thenRun(() -> Platform.runLater(AdminStudentAccountsView.this::refresh))
                          .exceptionally(ex -> {
                              Platform.runLater(() -> {
                                  toggleBtn.setDisable(false);
                                  delBtn.setDisable(false);
                                  AlertUtil.error("Error", ex.getCause().getMessage());
                              });
                              return null;
                          });
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Student st = getTableView().getItems().get(getIndex());
                    boolean isActive = "Active".equals(st.getAccountStatus());
                    toggleBtn.setDisable(false);
                    delBtn.setDisable(false);
                    toggleBtn.setText(isActive ? "Deactivate" : "Reactivate");
                    toggleBtn.getStyleClass().setAll("button", isActive ? "btn-secondary" : "btn-success");
                    setGraphic(pane);
                }
            }
        });

        table.getColumns().addAll(cName, cEmail, cCourse, cStatus, cAct);
        tableCard.getChildren().add(table);

        getChildren().addAll(headerRow, tableCard);
        refresh();
    }

    private void refresh() {
        String query = searchField.getText();
        searchBtn.setDisable(true);
        table.setPlaceholder(new Label("Loading student accounts..."));

        CompletableFuture.supplyAsync(() -> {
            try {
                return userDAO.getAllStudents(query);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }).thenAccept(students -> Platform.runLater(() -> {
            searchBtn.setDisable(false);
            table.getItems().setAll(students);
            if (students.isEmpty()) {
                table.setPlaceholder(new Label("No student accounts found."));
            }
        })).exceptionally(ex -> {
            Platform.runLater(() -> {
                searchBtn.setDisable(false);
                AlertUtil.error("Error", ex.getCause().getMessage());
            });
            return null;
        });
    }
}