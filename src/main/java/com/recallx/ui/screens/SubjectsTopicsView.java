package com.recallx.ui.screens;

import com.recallx.dao.StudyDAO;
import com.recallx.model.Student;
import com.recallx.model.Subject;
import com.recallx.model.Topic;
import com.recallx.ui.components.AppShell;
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

public class SubjectsTopicsView extends VBox {
    private final AppShell shell;
    private final StudyDAO dao = new StudyDAO();
    private final Student student = (Student) SessionManager.getCurrentUser();
    private final ListView<Subject> subjectList = new ListView<>();
    private final TableView<Topic> topicTable = new TableView<>();
    private final Label rightHeader = new Label("Topics");

    public SubjectsTopicsView(AppShell shell) {
        this.shell = shell;
        ThemeManager.bindToRoot(this);
        boolean dark = ThemeManager.isDarkMode();

        String textPrimary = dark ? "#F8FAFC" : "#0F172A";
        String textMuted = dark ? "#94A3B8" : "#64748B";

        setSpacing(20);
        setPadding(new Insets(6, 10, 28, 10));

        // --- HEADER ---
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titles = new VBox(4);
        Label title = new Label("Subjects and Topics");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Organize your questions under subjects and topics.");
        subtitle.getStyleClass().add("page-subtitle");
        titles.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addSubBtn = new Button("+ Add subject");
        addSubBtn.getStyleClass().add("btn-primary");
        addSubBtn.setCursor(Cursor.HAND);
        addSubBtn.setOnAction(e -> promptSubject(null));
        header.getChildren().addAll(titles, spacer, addSubBtn);

        // --- LEFT CARD: SUBJECTS ---
        VBox leftCard = new VBox(12);
        leftCard.getStyleClass().add("card");
        leftCard.setPrefWidth(330);
        leftCard.setMinWidth(290);

        Label subSectionTitle = new Label("Subjects");
        subSectionTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");

        Label loadingSubjectsLbl = new Label("Loading subjects...");
        loadingSubjectsLbl.setStyle("-fx-font-size: 12.5px; -fx-text-fill: " + textMuted + ";");
        subjectList.setPlaceholder(loadingSubjectsLbl);
        subjectList.setPrefHeight(360);
        VBox.setVgrow(subjectList, Priority.ALWAYS);

        subjectList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Subject item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label nameLbl = new Label(item.getName());
                    nameLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 13.5px;");
                    setText(null);
                    setGraphic(nameLbl);
                }
            }
        });

        Button editSubBtn = new Button("Edit");
        editSubBtn.getStyleClass().add("btn-secondary");
        editSubBtn.setCursor(Cursor.HAND);
        HBox.setHgrow(editSubBtn, Priority.ALWAYS);
        editSubBtn.setMaxWidth(Double.MAX_VALUE);
        editSubBtn.setOnAction(e -> {
            Subject sel = subjectList.getSelectionModel().getSelectedItem();
            if (sel != null) promptSubject(sel);
        });

        Button delSubBtn = new Button("Delete");
        delSubBtn.getStyleClass().add("btn-danger");
        delSubBtn.setCursor(Cursor.HAND);
        HBox.setHgrow(delSubBtn, Priority.ALWAYS);
        delSubBtn.setMaxWidth(Double.MAX_VALUE);
        delSubBtn.setOnAction(e -> {
            Subject sel = subjectList.getSelectionModel().getSelectedItem();
            if (sel != null && AlertUtil.confirm("Delete Subject",
                    "Deleting '" + sel.getName() + "' also deletes all its topics and questions. Continue?")) {
                int subjectId = sel.getSubjectId();
                delSubBtn.setDisable(true);
                editSubBtn.setDisable(true);

                CompletableFuture.runAsync(() -> {
                    try {
                        dao.deleteSubject(subjectId);
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }
                }).thenRun(() -> Platform.runLater(() -> {
                    delSubBtn.setDisable(false);
                    editSubBtn.setDisable(false);
                    loadSubjects(null);
                })).exceptionally(ex -> {
                    Platform.runLater(() -> {
                        delSubBtn.setDisable(false);
                        editSubBtn.setDisable(false);
                        AlertUtil.error("Error", ex.getCause().getMessage());
                    });
                    return null;
                });
            }
        });

        leftCard.getChildren().addAll(subSectionTitle, subjectList, new HBox(8, editSubBtn, delSubBtn));

        // --- RIGHT CARD: TOPICS ---
        VBox rightCard = new VBox(12);
        rightCard.getStyleClass().add("card");
        HBox.setHgrow(rightCard, Priority.ALWAYS);

        HBox topicTop = new HBox(10);
        topicTop.setAlignment(Pos.CENTER_LEFT);
        rightHeader.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");

        Region rSpacer = new Region();
        HBox.setHgrow(rSpacer, Priority.ALWAYS);

        Button addTopicBtn = new Button("+ Add topic");
        addTopicBtn.getStyleClass().add("btn-primary");
        addTopicBtn.setCursor(Cursor.HAND);
        addTopicBtn.setOnAction(e -> {
            Subject sel = subjectList.getSelectionModel().getSelectedItem();
            if (sel == null) {
                AlertUtil.info("Select Subject", "Please select a subject first.");
                return;
            }
            promptTopic(sel, null);
        });
        topicTop.getChildren().addAll(rightHeader, rSpacer, addTopicBtn);

        topicTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        topicTable.setPrefHeight(360);
        VBox.setVgrow(topicTable, Priority.ALWAYS);

        Label topicPlaceholder = new Label("Select a subject to view its topics.");
        topicPlaceholder.setStyle("-fx-font-size: 13px; -fx-text-fill: " + textMuted + ";");
        topicTable.setPlaceholder(topicPlaceholder);

        TableColumn<Topic, String> colTitle = new TableColumn<>("Topic");
        colTitle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));

        TableColumn<Topic, String> colCount = new TableColumn<>("Questions");
        colCount.setPrefWidth(130);
        colCount.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuestionCount())));
        colCount.setCellFactory(col -> new TableCell<>() {
            private final Button pillBtn = new Button();

            {
                pillBtn.setCursor(Cursor.HAND);
                pillBtn.setStyle(
                        "-fx-background-color: #EEF2FF;" +
                        "-fx-text-fill: #4F46E5;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 11.5px;" +
                        "-fx-padding: 3 10 3 10;" +
                        "-fx-background-radius: 999;"
                );

                pillBtn.setOnAction(e -> {
                    Topic clickedTopic = getTableView().getItems().get(getIndex());
                    Subject selectedSubject = subjectList.getSelectionModel().getSelectedItem();
                    if (clickedTopic != null && selectedSubject != null && shell != null) {
                        shell.navigateToQuestions(selectedSubject, clickedTopic);
                    }
                });
            }

            @Override
            protected void updateItem(String count, boolean empty) {
                super.updateItem(count, empty);
                if (empty || count == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    pillBtn.setText(count + ("1".equals(count) ? " item" : " items"));
                    setGraphic(pillBtn);
                    setText(null);
                }
            }
        });

        topicTable.getColumns().addAll(colTitle, colCount);

        Button editTopicBtn = new Button("Edit Topic");
        editTopicBtn.getStyleClass().add("btn-secondary");
        editTopicBtn.setCursor(Cursor.HAND);
        editTopicBtn.setOnAction(e -> {
            Subject s = subjectList.getSelectionModel().getSelectedItem();
            Topic t = topicTable.getSelectionModel().getSelectedItem();
            if (s != null && t != null) promptTopic(s, t);
        });

        Button delTopicBtn = new Button("Delete Topic");
        delTopicBtn.getStyleClass().add("btn-danger");
        delTopicBtn.setCursor(Cursor.HAND);
        delTopicBtn.setOnAction(e -> {
            Subject s = subjectList.getSelectionModel().getSelectedItem();
            Topic t = topicTable.getSelectionModel().getSelectedItem();
            if (s != null && t != null && AlertUtil.confirm("Delete Topic",
                    "Deleting topic '" + t.getTitle() + "' also deletes its questions. Continue?")) {
                int topicId = t.getTopicId();
                delTopicBtn.setDisable(true);
                editTopicBtn.setDisable(true);

                CompletableFuture.runAsync(() -> {
                    try {
                        dao.deleteTopic(topicId);
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }
                }).thenRun(() -> Platform.runLater(() -> {
                    delTopicBtn.setDisable(false);
                    editTopicBtn.setDisable(false);
                    loadTopics(s);
                })).exceptionally(ex -> {
                    Platform.runLater(() -> {
                        delTopicBtn.setDisable(false);
                        editTopicBtn.setDisable(false);
                        AlertUtil.error("Error", ex.getCause().getMessage());
                    });
                    return null;
                });
            }
        });

        HBox topicActions = new HBox(8, editTopicBtn, delTopicBtn);
        topicActions.setAlignment(Pos.CENTER_LEFT);

        rightCard.getChildren().addAll(topicTop, topicTable, topicActions);

        subjectList.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                loadTopics(newV);
            }
        });

        HBox split = new HBox(18, leftCard, rightCard);
        getChildren().addAll(header, split);

        loadSubjects(null);
    }

    private void loadSubjects(Integer selectSubjectId) {
        int studentId = student.getUserId();
        subjectList.setPlaceholder(new Label("Loading subjects..."));

        CompletableFuture.supplyAsync(() -> {
            try {
                return dao.getSubjectsByStudent(studentId);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }).thenAccept(subjects -> Platform.runLater(() -> {
            subjectList.getItems().setAll(subjects);
            if (subjects.isEmpty()) {
                subjectList.setPlaceholder(new Label("No subjects yet. Click \"+ Add subject\"."));
                rightHeader.setText("Topics");
                topicTable.getItems().clear();
                topicTable.setPlaceholder(new Label("Create a subject first to add topics."));
                return;
            }

            if (selectSubjectId != null) {
                subjects.stream()
                        .filter(s -> s.getSubjectId() == selectSubjectId)
                        .findFirst()
                        .ifPresentOrElse(
                                subjectList.getSelectionModel()::select,
                                () -> subjectList.getSelectionModel().selectFirst()
                        );
            } else {
                subjectList.getSelectionModel().selectFirst();
            }
        })).exceptionally(ex -> {
            Platform.runLater(() -> AlertUtil.error("Error", ex.getCause().getMessage()));
            return null;
        });
    }

    private void loadTopics(Subject s) {
        rightHeader.setText("Topics in " + s.getName());
        topicTable.getItems().clear();
        topicTable.setPlaceholder(new Label("Loading topics..."));

        int subjectId = s.getSubjectId();
        CompletableFuture.supplyAsync(() -> {
            try {
                return dao.getTopicsBySubject(subjectId);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }).thenAccept(topics -> Platform.runLater(() -> {
            Subject current = subjectList.getSelectionModel().getSelectedItem();
            if (current == null || current.getSubjectId() != subjectId) return;

            topicTable.getItems().setAll(topics);
            if (topics.isEmpty()) {
                topicTable.setPlaceholder(new Label("No topics in " + s.getName() + " yet."));
            }
        })).exceptionally(ex -> {
            Platform.runLater(() -> AlertUtil.error("Error", ex.getCause().getMessage()));
            return null;
        });
    }

    private void promptSubject(Subject existing) {
        TextInputDialog dialog = new TextInputDialog(existing != null ? existing.getName() : "");
        dialog.setTitle(existing == null ? "Add Subject" : "Edit Subject");
        dialog.setHeaderText("Enter subject name:");
        dialog.showAndWait().ifPresent(name -> {
            String trimmed = name.trim();
            if (!trimmed.isEmpty()) {
                int studentId = student.getUserId();
                Integer targetId = existing != null ? existing.getSubjectId() : null;
                String desc = existing != null ? existing.getDescription() : "";

                CompletableFuture.runAsync(() -> {
                    try {
                        if (existing == null) {
                            dao.addSubject(studentId, trimmed, "");
                        } else {
                            dao.updateSubject(targetId, trimmed, desc);
                        }
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }
                }).thenRun(() -> Platform.runLater(() -> loadSubjects(targetId)))
                  .exceptionally(ex -> {
                      Platform.runLater(() -> AlertUtil.error("Error", ex.getCause().getMessage()));
                      return null;
                  });
            }
        });
    }

    private void promptTopic(Subject subject, Topic existing) {
        TextInputDialog dialog = new TextInputDialog(existing != null ? existing.getTitle() : "");
        dialog.setTitle(existing == null ? "Add Topic" : "Edit Topic");
        dialog.setHeaderText("Enter topic title:");
        dialog.showAndWait().ifPresent(title -> {
            String trimmed = title.trim();
            if (!trimmed.isEmpty()) {
                int subjectId = subject.getSubjectId();
                Integer topicId = existing != null ? existing.getTopicId() : null;

                CompletableFuture.runAsync(() -> {
                    try {
                        if (existing == null) {
                            dao.addTopic(subjectId, trimmed);
                        } else {
                            dao.updateTopic(topicId, trimmed);
                        }
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }
                }).thenRun(() -> Platform.runLater(() -> loadTopics(subject)))
                  .exceptionally(ex -> {
                      Platform.runLater(() -> AlertUtil.error("Error", ex.getCause().getMessage()));
                      return null;
                  });
            }
        });
    }
}