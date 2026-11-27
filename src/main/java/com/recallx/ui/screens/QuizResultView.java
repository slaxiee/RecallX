package com.recallx.ui.screens;

import com.recallx.model.QuizAnswer;
import com.recallx.model.QuizResult;
import com.recallx.ui.components.AppShell;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.List;

public class QuizResultView extends VBox {
    public QuizResultView(AppShell shell, String subjectName, QuizResult result, List<QuizAnswer> answers) {
        setSpacing(16);

        Label title = new Label("Quiz Result — " + subjectName);
        title.getStyleClass().add("page-title");

        VBox scoreCard = new VBox(4, new Label(result.getScore() + " / " + result.getTotalItems()), new Label("Score (1 point per correct answer)"));
        scoreCard.getStyleClass().add("card");
        ((Label) scoreCard.getChildren().get(0)).getStyleClass().add("kpi-number");
        HBox.setHgrow(scoreCard, Priority.ALWAYS);

        VBox pctCard = new VBox(4, new Label(result.getPercentage() + "%"), new Label("Percentage"));
        pctCard.getStyleClass().add("card");
        ((Label) pctCard.getChildren().get(0)).getStyleClass().add("kpi-number");
        HBox.setHgrow(pctCard, Priority.ALWAYS);

        VBox breakdown = new VBox(10);
        int i = 1;
        for (QuizAnswer qa : answers) {
            VBox item = new VBox(4);
            item.getStyleClass().add("card");
            String tag = qa.isCorrect() ? "[Correct]" : "[Incorrect]";
            Label qLbl = new Label(i++ + ". " + qa.getQuestion().getQuestionText() + "  " + tag);
            qLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: " + (qa.isCorrect() ? "#15803D" : "#DC2626") + ";");
            Label detail = new Label("Your answer: " + (qa.getSubmittedAnswer().isBlank() ? "(blank)" : qa.getSubmittedAnswer())
                    + "   |   Correct answer: " + qa.getQuestion().getAnswer());
            item.getChildren().addAll(qLbl, detail);
            breakdown.getChildren().add(item);
        }

        Button historyBtn = new Button("View quiz history");
        historyBtn.getStyleClass().add("btn-primary");
        historyBtn.setOnAction(e -> shell.navigate("Results"));

        Button dashBtn = new Button("Back to dashboard");
        dashBtn.getStyleClass().add("btn-secondary");
        dashBtn.setOnAction(e -> shell.navigate("Dashboard"));

        getChildren().addAll(title, new HBox(16, scoreCard, pctCard), breakdown, new HBox(10, historyBtn, dashBtn));
    }
}
