package com.recallx.ui.screens;

import com.recallx.model.QuizAnswer;
import com.recallx.model.QuizResult;
import com.recallx.ui.components.AppShell;
import com.recallx.util.ThemeManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.List;

public class QuizResultView extends VBox {
    public QuizResultView(AppShell shell, String subjectName, QuizResult result, List<QuizAnswer> answers) {
        ThemeManager.bindToRoot(this);
        boolean dark = ThemeManager.isDarkMode();

        String textPrimary = dark ? "#F8FAFC" : "#0F172A";
        String textMuted = dark ? "#94A3B8" : "#64748B";
        String detailBg = dark ? "#0F172A" : "#F8FAFC";
        String detailBorder = dark ? "#1E293B" : "#E2E8F0";

        setSpacing(20);
        setPadding(new Insets(6, 10, 28, 10));

        // --- HEADER ---
        HBox headerRow = new HBox(16);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox headerBox = new VBox(4);
        Label title = new Label("Quiz Result");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Subject: " + subjectName);
        subtitle.getStyleClass().add("page-subtitle");
        headerBox.getChildren().addAll(title, subtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button historyBtn = new Button("View quiz history");
        historyBtn.getStyleClass().add("btn-primary");
        historyBtn.setCursor(Cursor.HAND);
        historyBtn.setOnAction(e -> shell.navigate("Results"));

        Button dashBtn = new Button("Back to dashboard");
        dashBtn.getStyleClass().add("btn-secondary");
        dashBtn.setCursor(Cursor.HAND);
        dashBtn.setOnAction(e -> shell.navigate("Dashboard"));

        HBox actionBar = new HBox(10, historyBtn, dashBtn);
        actionBar.setAlignment(Pos.CENTER_RIGHT);

        headerRow.getChildren().addAll(headerBox, headerSpacer, actionBar);

        // --- KPI SUMMARY ROW ---
        int pct = result.getPercentage();
        String pctBadgeBg = pct >= 80 ? "#ECFDF5" : (pct >= 60 ? "#FFFBEB" : "#FEF2F2");
        String pctBadgeFg = pct >= 80 ? "#047857" : (pct >= 60 ? "#B45309" : "#B91C1C");

        VBox scoreCard = makeKpiCard(
                result.getScore() + " / " + result.getTotalItems(),
                "Score",
                "1 point per correct answer",
                "PTS",
                "#EEF2FF",
                "#4F46E5",
                dark
        );
        HBox.setHgrow(scoreCard, Priority.ALWAYS);

        VBox pctCard = makeKpiCard(
                pct + "%",
                "Percentage",
                pct >= 80 ? "Great mastery!" : (pct >= 60 ? "Solid effort — review missed items" : "Needs more review"),
                "PCT",
                pctBadgeBg,
                pctBadgeFg,
                dark
        );
        HBox.setHgrow(pctCard, Priority.ALWAYS);

        HBox kpiRow = new HBox(16, scoreCard, pctCard);

        // --- ANSWER BREAKDOWN ---
        VBox breakdownSection = new VBox(12);
        Label breakdownTitle = new Label("Answer breakdown");
        breakdownTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");
        breakdownSection.getChildren().add(breakdownTitle);

        int i = 1;
        for (QuizAnswer qa : answers) {
            boolean correct = qa.isCorrect();
            String accent = correct ? "#10B981" : "#EF4444";

            VBox item = new VBox(10);
            item.getStyleClass().add("card");
            item.setStyle(
                    "-fx-border-color: " + detailBorder + " " + detailBorder + " " + detailBorder + " " + accent + ";" +
                    "-fx-border-width: 1 1 1 4;"
            );

            HBox qHeader = new HBox(10);
            qHeader.setAlignment(Pos.TOP_LEFT);

            Label qLbl = new Label(i++ + ". " + qa.getQuestion().getQuestionText());
            qLbl.setWrapText(true);
            qLbl.setStyle("-fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");
            HBox.setHgrow(qLbl, Priority.ALWAYS);

            Label statusPill = new Label(correct ? "Correct" : "Incorrect");
            statusPill.setMinWidth(Region.USE_PREF_SIZE);
            statusPill.setStyle(
                    "-fx-background-color: " + (correct ? "#ECFDF5" : "#FEF2F2") + ";" +
                    "-fx-text-fill: " + (correct ? "#047857" : "#B91C1C") + ";" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 11.5px;" +
                    "-fx-padding: 3 10 3 10;" +
                    "-fx-background-radius: 999;"
            );

            qHeader.getChildren().addAll(qLbl, statusPill);

            String submitted = qa.getSubmittedAnswer().isBlank() ? "(blank)" : qa.getSubmittedAnswer();
            VBox answerDetails = new VBox(4);
            answerDetails.setStyle(
                    "-fx-background-color: " + detailBg + ";" +
                    "-fx-border-color: " + detailBorder + ";" +
                    "-fx-border-radius: 10;" +
                    "-fx-background-radius: 10;" +
                    "-fx-padding: 10 14 10 14;"
            );

            Label yourAnsLbl = new Label("Your answer: " + submitted);
            yourAnsLbl.setWrapText(true);
            yourAnsLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: " + (correct ? "#10B981" : "#EF4444") + "; -fx-font-weight: bold;");

            Label correctAnsLbl = new Label("Correct answer: " + qa.getQuestion().getAnswer());
            correctAnsLbl.setWrapText(true);
            correctAnsLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: " + textMuted + ";");

            answerDetails.getChildren().addAll(yourAnsLbl, correctAnsLbl);
            item.getChildren().addAll(qHeader, answerDetails);
            breakdownSection.getChildren().add(item);
        }

        getChildren().addAll(headerRow, kpiRow, breakdownSection);
    }

    private VBox makeKpiCard(String value, String label, String subCaption, String badgeCode, String badgeBg, String badgeFg, boolean dark) {
        VBox box = new VBox(8);
        box.getStyleClass().add("card");

        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label l = new Label(label);
        l.getStyleClass().add("kpi-label");
        l.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + (dark ? "#94A3B8" : "#64748B") + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label badge = new Label(badgeCode);
        badge.setStyle(
                "-fx-background-color: " + badgeBg + ";" +
                "-fx-text-fill: " + badgeFg + ";" +
                "-fx-font-size: 10.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 3 8 3 8;" +
                "-fx-background-radius: 6;"
        );
        topRow.getChildren().addAll(l, spacer, badge);

        Label v = new Label(value);
        v.getStyleClass().add("kpi-number");
        v.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: " + (dark ? "#F8FAFC" : "#0F172A") + ";");

        Label cap = new Label(subCaption);
        cap.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #94A3B8;");

        box.getChildren().addAll(topRow, v, cap);
        return box;
    }
}