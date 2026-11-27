package com.recallx.ui.screens;

import com.recallx.dao.StudyDAO;
import com.recallx.model.Question;
import com.recallx.model.RecallSession;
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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.*;
import javafx.scene.text.TextAlignment;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class PracticeRecallView extends VBox {
    private final RecallSession session;
    private final Map<Integer, String> sessionResults = new LinkedHashMap<>();
    private final Label qTextLabel = new Label();
    private final Label ansLabel = new Label("Try to recall the answer first, then click Reveal answer");
    private final StackPane ansBox = new StackPane(ansLabel);
    private final Label progressLabel = new Label();
    private final ProgressBar progressBar = new ProgressBar(0);
    private final Button revealBtn = new Button("Reveal answer");
    private final Button remBtn = new Button("✓ Remembered");
    private final Button revBtn = new Button("↻ Needs review");

    public PracticeRecallView(AppShell shell, Subject subject, List<Question> questions) {
        ThemeManager.bindToRoot(this);
        boolean dark = ThemeManager.isDarkMode();

        String textPrimary = dark ? "#F8FAFC" : "#0F172A";
        String textMuted = dark ? "#94A3B8" : "#64748B";

        setSpacing(20);
        setPadding(new Insets(6, 10, 28, 10));

        Student student = (Student) SessionManager.getCurrentUser();
        this.session = new RecallSession(student.getUserId(), questions);

        // --- HEADER ---
        HBox headerRow = new HBox(16);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox headerBox = new VBox(4);
        Label title = new Label("Practice Active Recall");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Subject: " + subject.getName());
        subtitle.getStyleClass().add("page-subtitle");
        headerBox.getChildren().addAll(title, subtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button exitBtn = new Button("Exit session");
        exitBtn.getStyleClass().add("btn-secondary");
        exitBtn.setCursor(Cursor.HAND);
        exitBtn.setOnAction(e -> shell.navigate("Study"));

        headerRow.getChildren().addAll(headerBox, headerSpacer, exitBtn);

        // --- PRACTICE CARD ---
        VBox card = new VBox(18);
        card.getStyleClass().add("card");
        card.setMaxWidth(760);
        card.setPadding(new Insets(26, 30, 26, 30));

        HBox progressHeader = new HBox(10);
        progressHeader.setAlignment(Pos.CENTER_LEFT);
        progressLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + textMuted + ";");
        progressHeader.getChildren().add(progressLabel);

        progressBar.setMaxWidth(Double.MAX_VALUE);

        qTextLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");
        qTextLabel.setWrapText(true);

        ansBox.setPadding(new Insets(28, 24, 28, 24));
        ansBox.setMinHeight(120);
        ansLabel.setWrapText(true);
        ansLabel.setTextAlignment(TextAlignment.CENTER);

        revealBtn.getStyleClass().add("btn-primary");
        revealBtn.setCursor(Cursor.HAND);
        revealBtn.setOnAction(e -> revealAnswer());

        remBtn.getStyleClass().add("btn-success");
        remBtn.setCursor(Cursor.HAND);

        revBtn.setStyle(
                "-fx-background-color: " + (dark ? "rgba(245, 158, 11, 0.16)" : "#FFFBEB") + ";" +
                "-fx-text-fill: " + (dark ? "#FBBF24" : "#B45309") + ";" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: " + (dark ? "rgba(245, 158, 11, 0.4)" : "#FDE68A") + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 10 18 10 18;"
        );
        revBtn.setCursor(Cursor.HAND);

        remBtn.setOnAction(e -> handleMark(shell, true));
        revBtn.setOnAction(e -> handleMark(shell, false));

        HBox actionRow = new HBox(12, revealBtn, remBtn, revBtn);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(progressHeader, progressBar, qTextLabel, ansBox, actionRow);

        HBox cardWrapper = new HBox(card);
        cardWrapper.setAlignment(Pos.CENTER);
        HBox.setHgrow(card, Priority.ALWAYS);

        getChildren().addAll(headerRow, cardWrapper);
        loadCurrent();
    }

    private void revealAnswer() {
        boolean dark = ThemeManager.isDarkMode();
        ansLabel.setText(session.revealAnswer());
        ansLabel.setStyle("-fx-font-size: 16.5px; -fx-font-weight: bold; -fx-text-fill: " + (dark ? "#F8FAFC" : "#0F172A") + ";");
        ansBox.setStyle(
                "-fx-background-color: " + (dark ? "#1E1B4B" : "#EEF2FF") + ";" +
                "-fx-border-color: " + (dark ? "#6366F1" : "#4F46E5") + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 12;" +
                "-fx-background-radius: 12;"
        );
        revealBtn.setDisable(true);
        remBtn.setDisable(false);
        revBtn.setDisable(false);
    }

    private void loadCurrent() {
        boolean dark = ThemeManager.isDarkMode();
        Question q = session.showQuestion();
        int current = session.getCurrentIndex() + 1;
        int total = session.getTotalQuestions();

        progressLabel.setText("Question " + current + " of " + total);
        progressBar.setProgress(total > 0 ? (double) (current - 1) / total : 0);
        qTextLabel.setText(q.getQuestionText());

        ansLabel.setText("Try to recall the answer first, then click Reveal answer");
        ansLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: " + (dark ? "#94A3B8" : "#4F46E5") + ";");
        ansBox.setStyle(
                "-fx-background-color: " + (dark ? "#0F172A" : "#F8FAFC") + ";" +
                "-fx-border-color: " + (dark ? "#334155" : "#C7D2FE") + ";" +
                "-fx-border-style: dashed;" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 12;" +
                "-fx-background-radius: 12;"
        );

        revealBtn.setDisable(false);
        remBtn.setDisable(true);
        revBtn.setDisable(true);
    }

    private void handleMark(AppShell shell, boolean remembered) {
        Question q = session.showQuestion();
        sessionResults.put(q.getQuestionId(), remembered ? "Remembered" : "Needs Review");
        session.markResult(remembered);

        if (session.showQuestion() == null) {
            progressBar.setProgress(1.0);
            remBtn.setDisable(true);
            revBtn.setDisable(true);
            revealBtn.setDisable(true);

            CompletableFuture.runAsync(() -> {
                try {
                    new StudyDAO().saveRecallSession(session, sessionResults);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }).thenRun(() -> Platform.runLater(() -> {
                AlertUtil.info("Session Complete",
                        "Remembered: " + session.getRememberedCount() + "\nNeeds Review: " + session.getReviewCount());
                shell.navigate("Dashboard");
            })).exceptionally(ex -> {
                Platform.runLater(() -> {
                    remBtn.setDisable(false);
                    revBtn.setDisable(false);
                    AlertUtil.error("Error", ex.getCause().getMessage());
                });
                return null;
            });
        } else {
            loadCurrent();
        }
    }
}