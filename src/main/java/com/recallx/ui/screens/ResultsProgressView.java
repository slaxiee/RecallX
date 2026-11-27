package com.recallx.ui.screens;

import com.recallx.dao.StudyDAO;
import com.recallx.model.QuizAnswer;
import com.recallx.model.QuizResult;
import com.recallx.model.Student;
import com.recallx.util.AlertUtil;
import com.recallx.util.SessionManager;
import com.recallx.util.ThemeManager;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.format.DateTimeFormatter;
import java.util.concurrent.CompletableFuture;

public class ResultsProgressView extends VBox {
    public ResultsProgressView() {
        ThemeManager.bindToRoot(this);
        boolean dark = ThemeManager.isDarkMode();

        String textPrimary = dark ? "#F8FAFC" : "#0F172A";
        String textMuted = dark ? "#94A3B8" : "#64748B";
        String itemBg = dark ? "#0F172A" : "#F8FAFC";
        String itemBorder = dark ? "#1E293B" : "#E2E8F0";

        setSpacing(20);
        setPadding(new Insets(6, 10, 28, 10));

        StudyDAO dao = new StudyDAO();
        Student student = (Student) SessionManager.getCurrentUser();

        // --- HEADER ---
        VBox headerBox = new VBox(4);
        Label title = new Label("Results and Progress");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Review past quiz scores and inspect item-by-item answer breakdowns.");
        subtitle.getStyleClass().add("page-subtitle");
        headerBox.getChildren().addAll(title, subtitle);

        // --- LEFT: QUIZ HISTORY TABLE ---
        VBox tableCard = new VBox(12);
        tableCard.getStyleClass().add("card");
        HBox.setHgrow(tableCard, Priority.ALWAYS);

        TableView<QuizResult> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(440);
        VBox.setVgrow(table, Priority.ALWAYS);

        Label loadingPlaceholder = new Label("Loading quiz results...");
        loadingPlaceholder.setStyle("-fx-font-size: 13px; -fx-text-fill: " + textMuted + ";");
        table.setPlaceholder(loadingPlaceholder);

        TableColumn<QuizResult, String> cDate = new TableColumn<>("Date");
        cDate.setPrefWidth(125);
        cDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDateSaved() != null
                        ? c.getValue().getDateSaved().format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
                        : "—"
        ));

        TableColumn<QuizResult, String> cSub = new TableColumn<>("Subject");
        cSub.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSubjectName()));

        TableColumn<QuizResult, String> cScore = new TableColumn<>("Score");
        cScore.setPrefWidth(95);
        cScore.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getScore() + " / " + c.getValue().getTotalItems()
        ));

        TableColumn<QuizResult, String> cPct = new TableColumn<>("Percentage");
        cPct.setPrefWidth(115);
        cPct.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPercentage() + "%"));
        cPct.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label pill = new Label(item);
                    double val = Double.parseDouble(item.replace("%", ""));
                    String bg = val >= 80 ? "#ECFDF5" : (val >= 60 ? "#FFFBEB" : "#FEF2F2");
                    String fg = val >= 80 ? "#047857" : (val >= 60 ? "#B45309" : "#B91C1C");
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

        table.getColumns().addAll(cDate, cSub, cScore, cPct);
        tableCard.getChildren().add(table);

        // --- RIGHT: ANSWER BREAKDOWN PANEL ---
        VBox detailCard = new VBox(12);
        detailCard.getStyleClass().add("card");
        detailCard.setPrefWidth(390);
        detailCard.setMinWidth(350);

        Label emptyDetailTitle = new Label("Quiz Breakdown");
        emptyDetailTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");
        Label emptyDetailHint = new Label("Select a quiz attempt from the table to inspect your submitted answers.");
        emptyDetailHint.setWrapText(true);
        emptyDetailHint.setStyle("-fx-font-size: 13px; -fx-text-fill: " + textMuted + ";");
        detailCard.getChildren().addAll(emptyDetailTitle, emptyDetailHint);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, selected) -> {
            if (selected == null) return;

            detailCard.getChildren().clear();

            HBox detailHeader = new HBox(8);
            detailHeader.setAlignment(Pos.CENTER_LEFT);
            Label quizTitle = new Label(selected.getSubjectName());
            quizTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");
            quizTitle.setWrapText(true);
            HBox.setHgrow(quizTitle, Priority.ALWAYS);

            Label scoreBadge = new Label(selected.getScore() + "/" + selected.getTotalItems() + " (" + selected.getPercentage() + "%)");
            scoreBadge.setMinWidth(Region.USE_PREF_SIZE);
            scoreBadge.setStyle(
                    "-fx-background-color: #EEF2FF;" +
                    "-fx-text-fill: #4F46E5;" +
                    "-fx-font-size: 11px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 3 9 3 9;" +
                    "-fx-background-radius: 999;"
            );
            detailHeader.getChildren().addAll(quizTitle, scoreBadge);

            Label loadingAnswers = new Label("Loading answers...");
            loadingAnswers.setStyle("-fx-font-size: 12.5px; -fx-text-fill: " + textMuted + ";");
            detailCard.getChildren().addAll(detailHeader, loadingAnswers);

            int quizId = selected.getQuizId();
            CompletableFuture.supplyAsync(() -> {
                try {
                    return dao.getQuizAnswers(quizId);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }).thenAccept(answers -> Platform.runLater(() -> {
                if (table.getSelectionModel().getSelectedItem() != selected) return;
                detailCard.getChildren().remove(loadingAnswers);

                if (answers.isEmpty()) {
                    Label noneLbl = new Label("No recorded answers for this quiz.");
                    noneLbl.setStyle("-fx-font-size: 12.5px; -fx-text-fill: " + textMuted + ";");
                    detailCard.getChildren().add(noneLbl);
                    return;
                }

                VBox answersList = new VBox(10);
                int n = 1;
                for (QuizAnswer qa : answers) {
                    boolean correct = qa.isCorrect();
                    String accent = correct ? "#10B981" : "#EF4444";

                    VBox row = new VBox(5);
                    row.setStyle(
                            "-fx-background-color: " + itemBg + ";" +
                            "-fx-background-radius: 10;" +
                            "-fx-border-color: " + itemBorder + " " + itemBorder + " " + itemBorder + " " + accent + ";" +
                            "-fx-border-width: 1 1 1 3.5;" +
                            "-fx-border-radius: 10;" +
                            "-fx-padding: 10 12 10 12;"
                    );

                    HBox rowTop = new HBox(8);
                    rowTop.setAlignment(Pos.TOP_LEFT);
                    Label qLbl = new Label("Q" + n++ + ". " + qa.getQuestion().getQuestionText());
                    qLbl.setWrapText(true);
                    qLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");
                    HBox.setHgrow(qLbl, Priority.ALWAYS);

                    Label tag = new Label(correct ? "Correct" : "Incorrect");
                    tag.setMinWidth(Region.USE_PREF_SIZE);
                    tag.setStyle(
                            "-fx-background-color: " + (correct ? "#ECFDF5" : "#FEF2F2") + ";" +
                            "-fx-text-fill: " + (correct ? "#047857" : "#B91C1C") + ";" +
                            "-fx-font-size: 10.5px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-padding: 2 8 2 8;" +
                            "-fx-background-radius: 999;"
                    );
                    rowTop.getChildren().addAll(qLbl, tag);

                    String submitted = (qa.getSubmittedAnswer() == null || qa.getSubmittedAnswer().isBlank())
                            ? "(blank)"
                            : qa.getSubmittedAnswer();
                    Label ansLbl = new Label("Your answer: " + submitted);
                    ansLbl.setWrapText(true);
                    ansLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + textMuted + ";");

                    row.getChildren().addAll(rowTop, ansLbl);
                    answersList.getChildren().add(row);
                }

                ScrollPane scroll = new ScrollPane(answersList);
                scroll.setFitToWidth(true);
                scroll.setPrefHeight(360);
                scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
                VBox.setVgrow(scroll, Priority.ALWAYS);

                detailCard.getChildren().add(scroll);
            })).exceptionally(ex -> {
                Platform.runLater(() -> {
                    detailCard.getChildren().remove(loadingAnswers);
                    Label errLbl = new Label("Error: " + ex.getCause().getMessage());
                    errLbl.getStyleClass().add("alert-error");
                    detailCard.getChildren().add(errLbl);
                });
                return null;
            });
        });

        HBox mainLayout = new HBox(18, tableCard, detailCard);
        getChildren().addAll(headerBox, mainLayout);

        // --- INITIAL ASYNC LOAD ---
        int studentId = student.getUserId();
        CompletableFuture.supplyAsync(() -> {
            try {
                return dao.getQuizResultsByStudent(studentId);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }).thenAccept(results -> Platform.runLater(() -> {
            table.getItems().setAll(results);
            if (results.isEmpty()) {
                table.setPlaceholder(new Label("No quiz scores recorded yet. Take a quiz in the Study tab!"));
            }
        })).exceptionally(ex -> {
            Platform.runLater(() -> AlertUtil.error("Error", ex.getCause().getMessage()));
            return null;
        });
    }
}