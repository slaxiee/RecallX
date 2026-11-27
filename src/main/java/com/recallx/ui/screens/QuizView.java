package com.recallx.ui.screens;

import com.recallx.dao.StudyDAO;
import com.recallx.model.Question;
import com.recallx.model.QuizAnswer;
import com.recallx.model.QuizResult;
import com.recallx.model.Student;
import com.recallx.model.Subject;
import com.recallx.ui.components.AppShell;
import com.recallx.util.AlertUtil;
import com.recallx.util.SessionManager;
import com.recallx.util.ThemeManager;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class QuizView extends VBox {
    private final List<QuizAnswer> answers = new ArrayList<>();
    private int idx = 0;
    private final Label counterLabel = new Label();
    private final Label pctLabel = new Label();
    private final ProgressBar progressBar = new ProgressBar(0);
    private final Label qTextLabel = new Label();
    private final TextArea answerArea = new TextArea();
    private final Button prevBtn = new Button("← Previous");
    private final Button nextBtn = new Button("Next →");
    private final Button submitBtn = new Button("Submit quiz");

    public QuizView(AppShell shell, Subject subject, List<Question> questions) {
        ThemeManager.bindToRoot(this);
        boolean dark = ThemeManager.isDarkMode();

        String textPrimary = dark ? "#F8FAFC" : "#0F172A";
        String textMuted = dark ? "#94A3B8" : "#64748B";

        setSpacing(20);
        setPadding(new Insets(6, 10, 28, 10));

        Student student = (Student) SessionManager.getCurrentUser();
        for (Question q : questions) {
            answers.add(new QuizAnswer(q, ""));
        }

        // --- HEADER ---
        HBox headerRow = new HBox(16);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox headerBox = new VBox(4);
        Label title = new Label("Self-Quiz");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Subject: " + subject.getName());
        subtitle.getStyleClass().add("page-subtitle");
        headerBox.getChildren().addAll(title, subtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button exitBtn = new Button("Exit quiz");
        exitBtn.getStyleClass().add("btn-secondary");
        exitBtn.setCursor(Cursor.HAND);
        exitBtn.setOnAction(e -> {
            if (AlertUtil.confirm("Exit Quiz", "Leave this quiz? Your progress will not be saved.")) {
                shell.navigate("Study");
            }
        });

        headerRow.getChildren().addAll(headerBox, headerSpacer, exitBtn);

        // --- QUIZ CARD ---
        VBox card = new VBox(16);
        card.getStyleClass().add("card");
        card.setMaxWidth(760);
        card.setPadding(new Insets(26, 30, 26, 30));

        HBox progressMeta = new HBox(10);
        progressMeta.setAlignment(Pos.CENTER_LEFT);
        counterLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + textMuted + ";");
        Region progSpacer = new Region();
        HBox.setHgrow(progSpacer, Priority.ALWAYS);
        pctLabel.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #4F46E5;");
        progressMeta.getChildren().addAll(counterLabel, progSpacer, pctLabel);

        progressBar.setMaxWidth(Double.MAX_VALUE);

        qTextLabel.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");
        qTextLabel.setWrapText(true);

        VBox answerGroup = new VBox(6);
        Label ansLbl = new Label("Your answer");
        ansLbl.getStyleClass().add("field-label");
        answerArea.setPrefRowCount(4);
        answerArea.setWrapText(true);
        answerArea.setPromptText("Type your answer...");
        answerGroup.getChildren().addAll(ansLbl, answerArea);

        prevBtn.getStyleClass().add("btn-secondary");
        prevBtn.setCursor(Cursor.HAND);

        nextBtn.getStyleClass().add("btn-secondary");
        nextBtn.setCursor(Cursor.HAND);

        submitBtn.getStyleClass().add("btn-primary");
        submitBtn.setCursor(Cursor.HAND);

        prevBtn.setOnAction(e -> {
            saveCurrentInput();
            if (idx > 0) {
                idx--;
                render();
            }
        });

        nextBtn.setOnAction(e -> {
            saveCurrentInput();
            if (idx < answers.size() - 1) {
                idx++;
                render();
            }
        });

        submitBtn.setOnAction(e -> {
            saveCurrentInput();

            int studentId = student.getUserId();
            int subjectId = subject.getSubjectId();
            String subjectName = subject.getName();

            prevBtn.setDisable(true);
            nextBtn.setDisable(true);
            submitBtn.setDisable(true);
            exitBtn.setDisable(true);
            answerArea.setDisable(true);
            submitBtn.setText("Submitting...");

            CompletableFuture.supplyAsync(() -> {
                try {
                    return new StudyDAO().saveQuizAndResult(studentId, subjectId, answers);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }).thenAccept(res -> Platform.runLater(() ->
                    shell.setContent(new QuizResultView(shell, subjectName, res, answers))
            )).exceptionally(ex -> {
                Platform.runLater(() -> {
                    exitBtn.setDisable(false);
                    answerArea.setDisable(false);
                    submitBtn.setDisable(false);
                    submitBtn.setText("Submit quiz");
                    render();
                    AlertUtil.error("Error", ex.getCause().getMessage());
                });
                return null;
            });
        });

        Region navSpacer = new Region();
        HBox.setHgrow(navSpacer, Priority.ALWAYS);
        HBox nav = new HBox(10, prevBtn, nextBtn, navSpacer, submitBtn);
        nav.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(nav, new Insets(6, 0, 0, 0));

        card.getChildren().addAll(progressMeta, progressBar, qTextLabel, answerGroup, nav);

        HBox cardWrapper = new HBox(card);
        cardWrapper.setAlignment(Pos.CENTER);
        HBox.setHgrow(card, Priority.ALWAYS);

        getChildren().addAll(headerRow, cardWrapper);
        render();
    }

    private void saveCurrentInput() {
        if (!answers.isEmpty()) {
            answers.get(idx).setSubmittedAnswer(answerArea.getText());
        }
    }

    private void render() {
        if (answers.isEmpty()) return;

        QuizAnswer current = answers.get(idx);
        double progress = (double) (idx + 1) / answers.size();

        counterLabel.setText("Question " + (idx + 1) + " of " + answers.size());
        pctLabel.setText(Math.round(progress * 100) + "%");
        progressBar.setProgress(progress);
        qTextLabel.setText(current.getQuestion().getQuestionText());
        answerArea.setText(current.getSubmittedAnswer());

        prevBtn.setDisable(idx == 0);
        nextBtn.setDisable(idx >= answers.size() - 1);
        Platform.runLater(answerArea::requestFocus);
    }
}