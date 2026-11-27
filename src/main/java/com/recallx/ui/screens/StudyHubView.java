package com.recallx.ui.screens;

import com.recallx.dao.StudyDAO;
import com.recallx.model.Question;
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

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class StudyHubView extends VBox {
    public StudyHubView(AppShell shell) {
        ThemeManager.bindToRoot(this);
        boolean dark = ThemeManager.isDarkMode();

        String textPrimary = dark ? "#F8FAFC" : "#0F172A";
        String textMuted = dark ? "#94A3B8" : "#64748B";

        setSpacing(20);
        setPadding(new Insets(6, 10, 28, 10));

        StudyDAO dao = new StudyDAO();
        Student student = (Student) SessionManager.getCurrentUser();

        // --- HEADER ---
        VBox headerBox = new VBox(4);
        Label title = new Label("Study");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Choose how you want to test your memory and reinforce concepts.");
        sub.getStyleClass().add("page-subtitle");
        headerBox.getChildren().addAll(title, sub);

        // --- LEFT CARD: PRACTICE ACTIVE RECALL ---
        VBox practiceCard = new VBox(14);
        practiceCard.getStyleClass().add("card");
        practiceCard.setPadding(new Insets(22, 24, 22, 24));
        HBox.setHgrow(practiceCard, Priority.ALWAYS);

        Label pBadge = new Label("SELF-PACED DRILL");
        pBadge.setStyle(
                "-fx-background-color: #ECFDF5;" +
                "-fx-text-fill: #047857;" +
                "-fx-font-size: 10.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 10 4 10;" +
                "-fx-background-radius: 999;"
        );

        Label pTitle = new Label("Practice active recall");
        pTitle.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");

        Label pDesc = new Label("See a question, recall the answer mentally, then reveal it and mark how well you remembered.");
        pDesc.setWrapText(true);
        pDesc.setStyle("-fx-font-size: 13px; -fx-text-fill: " + textMuted + ";");

        ComboBox<Subject> pSubBox = new ComboBox<>();
        pSubBox.setMaxWidth(Double.MAX_VALUE);
        pSubBox.setPromptText("Loading subjects...");
        pSubBox.setDisable(true);

        VBox pSubGroup = createFieldGroup("Subject", pSubBox);

        Region pSpacer = new Region();
        VBox.setVgrow(pSpacer, Priority.ALWAYS);

        Button startPracticeBtn = new Button("Start practice →");
        startPracticeBtn.getStyleClass().add("btn-success");
        startPracticeBtn.setMaxWidth(Double.MAX_VALUE);
        startPracticeBtn.setCursor(Cursor.HAND);
        startPracticeBtn.setDisable(true);

        practiceCard.getChildren().addAll(pBadge, pTitle, pDesc, pSubGroup, pSpacer, startPracticeBtn);

        // --- RIGHT CARD: TAKE A QUIZ ---
        VBox quizCard = new VBox(14);
        quizCard.getStyleClass().add("card");
        quizCard.setPadding(new Insets(22, 24, 22, 24));
        HBox.setHgrow(quizCard, Priority.ALWAYS);

        Label qBadge = new Label("GRADED ASSESSMENT");
        qBadge.setStyle(
                "-fx-background-color: #EEF2FF;" +
                "-fx-text-fill: #4F46E5;" +
                "-fx-font-size: 10.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 10 4 10;" +
                "-fx-background-radius: 999;"
        );

        Label qTitle = new Label("Take a quiz");
        qTitle.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");

        Label qDesc = new Label("Type an answer for each question across your chosen subject. Your score is saved when you submit.");
        qDesc.setWrapText(true);
        qDesc.setStyle("-fx-font-size: 13px; -fx-text-fill: " + textMuted + ";");

        ComboBox<Subject> qSubBox = new ComboBox<>();
        qSubBox.setMaxWidth(Double.MAX_VALUE);
        qSubBox.setPromptText("Loading subjects...");
        qSubBox.setDisable(true);

        VBox qSubGroup = createFieldGroup("Subject", qSubBox);

        Region qSpacer = new Region();
        VBox.setVgrow(qSpacer, Priority.ALWAYS);

        Button startQuizBtn = new Button("Start quiz →");
        startQuizBtn.getStyleClass().add("btn-primary");
        startQuizBtn.setMaxWidth(Double.MAX_VALUE);
        startQuizBtn.setCursor(Cursor.HAND);
        startQuizBtn.setDisable(true);

        quizCard.getChildren().addAll(qBadge, qTitle, qDesc, qSubGroup, qSpacer, startQuizBtn);

        HBox cardsRow = new HBox(18, practiceCard, quizCard);
        cardsRow.setAlignment(Pos.TOP_LEFT);
        getChildren().addAll(headerBox, cardsRow);

        int studentId = student.getUserId();

        // --- ASYNC LAUNCH PRACTICE ---
        startPracticeBtn.setOnAction(e -> {
            Subject s = pSubBox.getValue();
            if (s == null) return;

            startPracticeBtn.setDisable(true);
            startQuizBtn.setDisable(true);
            startPracticeBtn.setText("Loading questions...");

            int subjectId = s.getSubjectId();
            CompletableFuture.supplyAsync(() -> {
                try {
                    return dao.getQuestions(studentId, subjectId, null, "All", "All", null);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }).thenAccept(qs -> Platform.runLater(() -> {
                startPracticeBtn.setDisable(false);
                startQuizBtn.setDisable(false);
                startPracticeBtn.setText("Start practice →");
                if (qs.isEmpty()) {
                    AlertUtil.info("No Questions", "This subject has no questions yet.");
                    return;
                }
                shell.setContent(new PracticeRecallView(shell, s, qs));
            })).exceptionally(ex -> {
                Platform.runLater(() -> {
                    startPracticeBtn.setDisable(false);
                    startQuizBtn.setDisable(false);
                    startPracticeBtn.setText("Start practice →");
                    AlertUtil.error("Error", ex.getCause().getMessage());
                });
                return null;
            });
        });

        // --- ASYNC LAUNCH QUIZ ---
        startQuizBtn.setOnAction(e -> {
            Subject s = qSubBox.getValue();
            if (s == null) return;

            startQuizBtn.setDisable(true);
            startPracticeBtn.setDisable(true);
            startQuizBtn.setText("Loading questions...");

            int subjectId = s.getSubjectId();
            CompletableFuture.supplyAsync(() -> {
                try {
                    return dao.getQuestions(studentId, subjectId, null, "All", "All", null);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }).thenAccept(qs -> Platform.runLater(() -> {
                startQuizBtn.setDisable(false);
                startPracticeBtn.setDisable(false);
                startQuizBtn.setText("Start quiz →");
                if (qs.isEmpty()) {
                    AlertUtil.info("No Questions", "This subject has no questions yet.");
                    return;
                }
                shell.setContent(new QuizView(shell, s, qs));
            })).exceptionally(ex -> {
                Platform.runLater(() -> {
                    startQuizBtn.setDisable(false);
                    startPracticeBtn.setDisable(false);
                    startQuizBtn.setText("Start quiz →");
                    AlertUtil.error("Error", ex.getCause().getMessage());
                });
                return null;
            });
        });

        // --- INITIAL ASYNC SUBJECTS FETCH ---
        CompletableFuture.supplyAsync(() -> {
            try {
                return dao.getSubjectsByStudent(studentId);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }).thenAccept(subjects -> Platform.runLater(() -> {
            pSubBox.getItems().setAll(subjects);
            qSubBox.getItems().setAll(subjects);

            boolean empty = subjects.isEmpty();
            pSubBox.setDisable(empty);
            qSubBox.setDisable(empty);
            startPracticeBtn.setDisable(empty);
            startQuizBtn.setDisable(empty);

            if (empty) {
                pSubBox.setPromptText("No subjects available");
                qSubBox.setPromptText("No subjects available");
            } else {
                pSubBox.getSelectionModel().selectFirst();
                qSubBox.getSelectionModel().selectFirst();
            }
        })).exceptionally(ex -> {
            Platform.runLater(() -> {
                pSubBox.setPromptText("Failed to load subjects");
                qSubBox.setPromptText("Failed to load subjects");
                AlertUtil.error("Error", ex.getCause().getMessage());
            });
            return null;
        });
    }

    private VBox createFieldGroup(String labelText, javafx.scene.Node field) {
        VBox group = new VBox(6);
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("field-label");
        group.getChildren().addAll(lbl, field);
        return group;
    }
}