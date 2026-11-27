package com.recallx.ui.screens;

import com.recallx.dao.StudyDAO;
import com.recallx.model.*;
import com.recallx.ui.components.AppShell;
import com.recallx.util.AlertUtil;
import com.recallx.util.SessionManager;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

public class QuizView extends VBox {
    private final List<QuizAnswer> answers = new ArrayList<>();
    private int idx = 0;
    private final Label counterLabel = new Label();
    private final ProgressBar progressBar = new ProgressBar(0);
    private final Label qTextLabel = new Label();
    private final TextArea answerArea = new TextArea();

    public QuizView(AppShell shell, Subject subject, List<Question> questions) {
        setSpacing(16);
        Student student = (Student) SessionManager.getCurrentUser();
        for (Question q : questions) {
            answers.add(new QuizAnswer(q, ""));
        }

        Label title = new Label("Quiz: " + subject.getName());
        title.getStyleClass().add("page-title");

        progressBar.setMaxWidth(Double.MAX_VALUE);

        VBox card = new VBox(12);
        card.getStyleClass().add("card");
        qTextLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        qTextLabel.setWrapText(true);
        answerArea.setPrefRowCount(4);
        answerArea.setPromptText("Type your answer...");
        card.getChildren().addAll(counterLabel, qTextLabel, new Label("Your answer"), answerArea);

        Button prevBtn = new Button("← Previous");
        prevBtn.getStyleClass().add("btn-secondary");
        Button nextBtn = new Button("Next →");
        nextBtn.getStyleClass().add("btn-secondary");
        Button submitBtn = new Button("Submit quiz");
        submitBtn.getStyleClass().add("btn-primary");

        prevBtn.setOnAction(e -> {
            saveCurrentInput();
            if (idx > 0) { idx--; render(); }
        });

        nextBtn.setOnAction(e -> {
            saveCurrentInput();
            if (idx < answers.size() - 1) { idx++; render(); }
        });

        submitBtn.setOnAction(e -> {
            saveCurrentInput();
            try {
                QuizResult res = new StudyDAO().saveQuizAndResult(student.getUserId(), subject.getSubjectId(), answers);
                shell.setContent(new QuizResultView(shell, subject.getName(), res, answers));
            } catch (Exception ex) {
                AlertUtil.error("Error", ex.getMessage());
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox nav = new HBox(10, prevBtn, nextBtn, spacer, submitBtn);
        nav.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(title, progressBar, card, nav);
        render();
    }

    private void saveCurrentInput() {
        answers.get(idx).setSubmittedAnswer(answerArea.getText());
    }

    private void render() {
        QuizAnswer current = answers.get(idx);
        counterLabel.setText("Question " + (idx + 1) + " of " + answers.size());
        progressBar.setProgress((double) (idx + 1) / answers.size());
        qTextLabel.setText(current.getQuestion().getQuestionText());
        answerArea.setText(current.getSubmittedAnswer());
    }
}
