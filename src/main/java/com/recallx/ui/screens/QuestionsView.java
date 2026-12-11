package com.recallx.ui.screens;

import com.recallx.dao.StudyDAO;
import com.recallx.model.Question;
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

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class QuestionsView extends VBox {
    private final StudyDAO dao = new StudyDAO();
    private final Student student = (Student) SessionManager.getCurrentUser();
    private final TableView<Question> table = new TableView<>();
    private final TextField searchField = new TextField();
    private final ComboBox<Subject> subjectBox = new ComboBox<>();
    private final ComboBox<String> diffBox = new ComboBox<>();
    private final ComboBox<String> statusBox = new ComboBox<>();
    private final Button filterBtn = new Button("Filter");

    private Integer activeTopicId;
    private final HBox activeTopicBanner = new HBox(8);
    private final Label activeTopicLabel = new Label();

    public QuestionsView(AppShell shell) {
        this(shell, null, null);
    }

    public QuestionsView(AppShell shell, Subject preselectedSubject, Topic preselectedTopic) {
        ThemeManager.bindToRoot(this);
        boolean dark = ThemeManager.isDarkMode();
        String textMuted = dark ? "#94A3B8" : "#64748B";

        this.activeTopicId = (preselectedTopic != null) ? preselectedTopic.getTopicId() : null;

        setSpacing(20);
        setPadding(new Insets(6, 10, 28, 10));

        // --- HEADER ---
        HBox top = new HBox(16);
        top.setAlignment(Pos.CENTER_LEFT);

        VBox titleGroup = new VBox(4);
        Label title = new Label("Questions");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Search, filter, and manage your active recall question bank.");
        subtitle.getStyleClass().add("page-subtitle");
        titleGroup.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button newBtn = new Button("+ New question");
        newBtn.getStyleClass().add("btn-primary");
        newBtn.setCursor(Cursor.HAND);
        newBtn.setOnAction(e -> shell.setContent(new AddEditQuestionView(shell, null)));
        top.getChildren().addAll(titleGroup, spacer, newBtn);

        // --- FILTER BAR ---
        searchField.setPromptText("Search by keyword...");
        searchField.setPrefWidth(240);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.setOnAction(e -> refresh());

        Subject allSub = new Subject(0, student.getUserId(), "All Subjects", "");
        subjectBox.getItems().add(allSub);
        subjectBox.getSelectionModel().selectFirst();
        subjectBox.setPrefWidth(180);
        subjectBox.setOnAction(e -> {
            // Clear topic lock if the user manually switches to a different subject
            Subject chosen = subjectBox.getValue();
            if (preselectedSubject != null && chosen != null && chosen.getSubjectId() != preselectedSubject.getSubjectId()) {
                clearTopicFilter(false);
            }
        });

        diffBox.getItems().addAll("All", "Easy", "Medium", "Hard");
        diffBox.getSelectionModel().selectFirst();
        diffBox.setPrefWidth(120);

        statusBox.getItems().addAll("All", "Remembered", "Needs Review", "Unpracticed");
        statusBox.getSelectionModel().selectFirst();
        statusBox.setPrefWidth(150);

        filterBtn.getStyleClass().add("btn-secondary");
        filterBtn.setCursor(Cursor.HAND);
        filterBtn.setOnAction(e -> refresh());

        HBox filterBar = new HBox(10, searchField, subjectBox, diffBox, statusBox, filterBtn);
        filterBar.getStyleClass().add("card");
        filterBar.setAlignment(Pos.CENTER_LEFT);

        // --- ACTIVE TOPIC PILL BANNER ---
        activeTopicBanner.setAlignment(Pos.CENTER_LEFT);
        activeTopicLabel.setStyle(
                "-fx-background-color: #EEF2FF;" +
                "-fx-text-fill: #4F46E5;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 12px;" +
                "-fx-padding: 4 12 4 12;" +
                "-fx-background-radius: 999;"
        );

        Button clearTopicBtn = new Button("✕ Show all topics");
        clearTopicBtn.getStyleClass().add("btn-secondary");
        clearTopicBtn.setCursor(Cursor.HAND);
        clearTopicBtn.setStyle("-fx-font-size: 11.5px; -fx-padding: 4 10 4 10;");
        clearTopicBtn.setOnAction(e -> clearTopicFilter(true));

        activeTopicBanner.getChildren().addAll(activeTopicLabel, clearTopicBtn);
        if (preselectedTopic != null) {
            activeTopicLabel.setText("Lesson: " + preselectedTopic.getTitle());
            activeTopicBanner.setVisible(true);
            activeTopicBanner.setManaged(true);
        } else {
            activeTopicBanner.setVisible(false);
            activeTopicBanner.setManaged(false);
        }

        // --- TABLE CARD ---
        VBox tableCard = new VBox(12);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(440);
        VBox.setVgrow(table, Priority.ALWAYS);

        Label loadingPlaceholder = new Label("Loading questions...");
        loadingPlaceholder.setStyle("-fx-font-size: 13px; -fx-text-fill: " + textMuted + ";");
        table.setPlaceholder(loadingPlaceholder);

        TableColumn<Question, String> cQ = new TableColumn<>("Question");
        cQ.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getQuestionText()));

        TableColumn<Question, String> cTopic = new TableColumn<>("Topic");
        cTopic.setPrefWidth(160);
        cTopic.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTopicTitle()));

        TableColumn<Question, String> cDiff = new TableColumn<>("Difficulty");
        cDiff.setPrefWidth(110);
        cDiff.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDifficulty()));
        cDiff.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String diff, boolean empty) {
                super.updateItem(diff, empty);
                if (empty || diff == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label pill = new Label(diff);
                    String bg = switch (diff) {
                        case "Easy" -> "#ECFDF5";
                        case "Hard" -> "#FEF2F2";
                        default -> "#FFFBEB";
                    };
                    String fg = switch (diff) {
                        case "Easy" -> "#047857";
                        case "Hard" -> "#B91C1C";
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

        TableColumn<Question, String> cStat = new TableColumn<>("Recall status");
        cStat.setPrefWidth(135);
        cStat.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getRecallStatus() != null ? c.getValue().getRecallStatus() : "Not practiced"));
        cStat.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String stat, boolean empty) {
                super.updateItem(stat, empty);
                if (empty || stat == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label pill = new Label(stat);
                    String bg = switch (stat) {
                        case "Remembered" -> "#EEF2FF";
                        case "Needs Review" -> "#FFFBEB";
                        default -> "#F1F5F9";
                    };
                    String fg = switch (stat) {
                        case "Remembered" -> "#4F46E5";
                        case "Needs Review" -> "#B45309";
                        default -> "#475569";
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

        TableColumn<Question, Void> cAct = new TableColumn<>("Actions");
        cAct.setPrefWidth(215);
        cAct.setCellFactory(col -> new TableCell<>() {
            final Button editBtn = new Button("Edit");
            final Button delBtn = new Button("Delete");
            final Button repBtn = new Button("Report");
            final HBox pane = new HBox(6, editBtn, delBtn, repBtn);

            {
                pane.setAlignment(Pos.CENTER_LEFT);
                editBtn.getStyleClass().add("btn-secondary");
                delBtn.getStyleClass().add("btn-danger");
                repBtn.getStyleClass().add("btn-secondary");
                editBtn.setCursor(Cursor.HAND);
                delBtn.setCursor(Cursor.HAND);
                repBtn.setCursor(Cursor.HAND);

                editBtn.setOnAction(e -> shell.setContent(new AddEditQuestionView(shell, getTableView().getItems().get(getIndex()))));
                delBtn.setOnAction(e -> {
                    Question q = getTableView().getItems().get(getIndex());
                    if (AlertUtil.confirm("Delete Question", "Delete this question permanently?")) {
                        int qId = q.getQuestionId();
                        delBtn.setDisable(true);
                        CompletableFuture.runAsync(() -> {
                            try {
                                dao.deleteQuestion(qId);
                            } catch (Exception ex) {
                                throw new RuntimeException(ex);
                            }
                        }).thenRun(() -> Platform.runLater(QuestionsView.this::refresh))
                          .exceptionally(ex -> {
                              Platform.runLater(() -> {
                                  delBtn.setDisable(false);
                                  AlertUtil.error("Error", ex.getCause().getMessage());
                              });
                              return null;
                          });
                    }
                });
                repBtn.setOnAction(e -> openReportDialog(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    delBtn.setDisable(false);
                    setGraphic(pane);
                }
            }
        });

        table.getColumns().addAll(cQ, cTopic, cDiff, cStat, cAct);
        tableCard.getChildren().addAll(activeTopicBanner, table);

        getChildren().addAll(top, filterBar, tableCard);

        // --- INITIAL ASYNC LOAD (SUBJECTS + QUESTIONS IN PARALLEL) ---
        int studentId = student.getUserId();
        Integer initialSubId = (preselectedSubject != null) ? preselectedSubject.getSubjectId() : null;
        Integer initialTopicId = this.activeTopicId;

        CompletableFuture<List<Subject>> subjectsFuture = CompletableFuture.supplyAsync(() -> {
            try {
                return dao.getSubjectsByStudent(studentId);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });

        CompletableFuture<List<Question>> questionsFuture = CompletableFuture.supplyAsync(() -> {
            try {
                return dao.getQuestions(studentId, initialSubId, initialTopicId, "All", "All", "");
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });

        subjectsFuture.thenAccept(subjects -> Platform.runLater(() -> {
            subjectBox.getItems().addAll(subjects);
            if (preselectedSubject != null) {
                subjects.stream()
                        .filter(s -> s.getSubjectId() == preselectedSubject.getSubjectId())
                        .findFirst()
                        .ifPresent(subjectBox::setValue);
            }
        }));

        questionsFuture.thenAccept(questions -> Platform.runLater(() -> {
            table.getItems().setAll(questions);
            if (questions.isEmpty()) {
                table.setPlaceholder(new Label("No questions found for this lesson. Click \"+ New question\" to add one."));
            }
        })).exceptionally(ex -> {
            Platform.runLater(() -> AlertUtil.error("Error", ex.getCause().getMessage()));
            return null;
        });
    }

    private void clearTopicFilter(boolean shouldRefresh) {
        this.activeTopicId = null;
        activeTopicBanner.setVisible(false);
        activeTopicBanner.setManaged(false);
        if (shouldRefresh) {
            refresh();
        }
    }

    private void refresh() {
        Subject selSub = subjectBox.getValue();
        Integer subId = (selSub != null && selSub.getSubjectId() > 0) ? selSub.getSubjectId() : null;
        Integer topicId = this.activeTopicId;
        String diff = diffBox.getValue();
        String status = statusBox.getValue();
        String keyword = searchField.getText();
        int studentId = student.getUserId();

        filterBtn.setDisable(true);
        table.setPlaceholder(new Label("Loading questions..."));

        CompletableFuture.supplyAsync(() -> {
            try {
                return dao.getQuestions(studentId, subId, topicId, diff, status, keyword);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }).thenAccept(questions -> Platform.runLater(() -> {
            filterBtn.setDisable(false);
            table.getItems().setAll(questions);
            if (questions.isEmpty()) {
                table.setPlaceholder(new Label("No questions match your current filters."));
            }
        })).exceptionally(ex -> {
            Platform.runLater(() -> {
                filterBtn.setDisable(false);
                AlertUtil.error("Error", ex.getCause().getMessage());
            });
            return null;
        });
    }

    private void openReportDialog(Question q) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Report Question");
        dialog.setHeaderText("Tell the administrator why this question should be reviewed.");

        ComboBox<String> reasonBox = new ComboBox<>();
        reasonBox.getItems().addAll("Incorrect answer", "Inappropriate content", "Duplicate or unclear", "Other");
        reasonBox.getSelectionModel().selectFirst();

        TextArea details = new TextArea();
        details.setPromptText("Optional details...");
        details.setPrefRowCount(3);

        Label qPreview = new Label("Question: " + q.getQuestionText());
        qPreview.setWrapText(true);
        qPreview.setMaxWidth(380);

        VBox content = new VBox(10,
                qPreview,
                new Label("Reason:"), reasonBox,
                new Label("Details (optional):"), details
        );
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                String fullReason = reasonBox.getValue() + (details.getText().isBlank() ? "" : ": " + details.getText().trim());
                int studentId = student.getUserId();
                int questionId = q.getQuestionId();
                String snapshot = q.getQuestionText();

                CompletableFuture.runAsync(() -> {
                    try {
                        dao.submitReport(studentId, questionId, fullReason, snapshot);
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }
                }).thenRun(() -> Platform.runLater(() ->
                        AlertUtil.info("Report Submitted", "Your report has been saved with status Pending.")
                )).exceptionally(ex -> {
                    Platform.runLater(() -> AlertUtil.error("Error", ex.getCause().getMessage()));
                    return null;
                });
            }
        });
    }
}