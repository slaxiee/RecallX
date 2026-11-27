package com.recallx.ui.screens;

import com.recallx.dao.StudyDAO;
import com.recallx.model.*;
import com.recallx.ui.components.AppShell;
import com.recallx.util.AlertUtil;
import com.recallx.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PracticeRecallView extends VBox {
    private final RecallSession session;
    private final Map<Integer, String> sessionResults = new LinkedHashMap<>();
    private final Label qTextLabel = new Label();
    private final Label ansLabel = new Label("Try to recall the answer first, then click to reveal it");
    private final Label progressLabel = new Label();
    private final Button revealBtn = new Button("Reveal answer");
    private final Button remBtn = new Button("✓ Remembered");
    private final Button revBtn = new Button("↻ Needs review");

    public PracticeRecallView(AppShell shell, Subject subject, List<Question> questions) {
        setSpacing(18);
        Student student = (Student) SessionManager.getCurrentUser();
        this.session = new RecallSession(student.getUserId(), questions);

        Label title = new Label("Practice Active Recall — " + subject.getName());
        title.getStyleClass().add("page-title");

        VBox card = new VBox(16);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(24));

        qTextLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        qTextLabel.setWrapText(true);

        StackPane ansBox = new StackPane(ansLabel);
        ansBox.setPadding(new Insets(24));
        ansBox.setStyle("-fx-border-color: #2B3E9E; -fx-border-style: dashed; -fx-border-radius: 8;");

        revealBtn.getStyleClass().add("btn-primary");
        revealBtn.setOnAction(e -> {
            ansLabel.setText(session.revealAnswer());
            ansLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #111827;");
            remBtn.setDisable(false);
            revBtn.setDisable(false);
        });

        remBtn.getStyleClass().add("btn-success");
        revBtn.getStyleClass().add("btn-warning");

        remBtn.setOnAction(e -> handleMark(shell, true));
        revBtn.setOnAction(e -> handleMark(shell, false));

        HBox markBox = new HBox(12, remBtn, revBtn);
        markBox.setAlignment(Pos.CENTER);

        card.getChildren().addAll(progressLabel, qTextLabel, ansBox, revealBtn);
        getChildren().addAll(title, card, markBox);
        loadCurrent();
    }

    private void loadCurrent() {
        Question q = session.showQuestion();
        progressLabel.setText("Question " + (session.getCurrentIndex() + 1) + " of " + session.getTotalQuestions());
        qTextLabel.setText(q.getQuestionText());
        ansLabel.setText("Try to recall the answer first, then click to reveal it");
        ansLabel.setStyle("-fx-text-fill: #2B3E9E;");
        remBtn.setDisable(true);
        revBtn.setDisable(true);
    }

    private void handleMark(AppShell shell, boolean remembered) {
        Question q = session.showQuestion();
        sessionResults.put(q.getQuestionId(), remembered ? "Remembered" : "Needs Review");
        session.markResult(remembered);

        if (session.showQuestion() == null) {
            try {
                new StudyDAO().saveRecallSession(session, sessionResults);
                AlertUtil.info("Session Complete",
                        "Remembered: " + session.getRememberedCount() + "\nNeeds Review: " + session.getReviewCount());
                shell.navigate("Dashboard");
            } catch (Exception ex) {
                AlertUtil.error("Error", ex.getMessage());
            }
        } else {
            loadCurrent();
        }
    }
}
