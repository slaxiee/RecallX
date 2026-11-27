package com.recallx.ui.screens;

import com.recallx.dao.StudyDAO;
import com.recallx.model.*;
import com.recallx.ui.components.AppShell;
import com.recallx.util.AlertUtil;
import com.recallx.util.SessionManager;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class StudyHubView extends VBox {
    public StudyHubView(AppShell shell) {
        setSpacing(18);
        StudyDAO dao = new StudyDAO();
        Student student = (Student) SessionManager.getCurrentUser();

        Label title = new Label("Study");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Choose how you want to study.");
        sub.getStyleClass().add("page-subtitle");

        VBox practiceCard = new VBox(12);
        practiceCard.getStyleClass().add("card");
        HBox.setHgrow(practiceCard, Priority.ALWAYS);
        ComboBox<Subject> pSubBox = new ComboBox<>();
        pSubBox.setMaxWidth(Double.MAX_VALUE);

        Button startPracticeBtn = new Button("Start practice");
        startPracticeBtn.getStyleClass().add("btn-success");
        startPracticeBtn.setOnAction(e -> {
            Subject s = pSubBox.getValue();
            if (s == null) return;
            try {
                List<Question> qs = dao.getQuestions(student.getUserId(), s.getSubjectId(), null, "All", "All", null);
                if (qs.isEmpty()) {
                    AlertUtil.info("No Questions", "This subject has no questions yet.");
                    return;
                }
                shell.setContent(new PracticeRecallView(shell, s, qs));
            } catch (Exception ex) {
                AlertUtil.error("Error", ex.getMessage());
            }
        });

        practiceCard.getChildren().addAll(
                new Label("Practice active recall"),
                new Label("See a question, recall the answer, then reveal it and mark how well you remembered."),
                new Label("Subject"), pSubBox, startPracticeBtn
        );

        VBox quizCard = new VBox(12);
        quizCard.getStyleClass().add("card");
        HBox.setHgrow(quizCard, Priority.ALWAYS);
        ComboBox<Subject> qSubBox = new ComboBox<>();
        qSubBox.setMaxWidth(Double.MAX_VALUE);

        Button startQuizBtn = new Button("Start quiz");
        startQuizBtn.getStyleClass().add("btn-primary");
        startQuizBtn.setOnAction(e -> {
            Subject s = qSubBox.getValue();
            if (s == null) return;
            try {
                List<Question> qs = dao.getQuestions(student.getUserId(), s.getSubjectId(), null, "All", "All", null);
                if (qs.isEmpty()) {
                    AlertUtil.info("No Questions", "This subject has no questions yet.");
                    return;
                }
                shell.setContent(new QuizView(shell, s, qs));
            } catch (Exception ex) {
                AlertUtil.error("Error", ex.getMessage());
            }
        });

        quizCard.getChildren().addAll(
                new Label("Take a quiz"),
                new Label("Type an answer for each question. Your score is saved when you submit."),
                new Label("Subject"), qSubBox, startQuizBtn
        );

        try {
            List<Subject> subjects = dao.getSubjectsByStudent(student.getUserId());
            pSubBox.getItems().setAll(subjects);
            qSubBox.getItems().setAll(subjects);
            if (!subjects.isEmpty()) {
                pSubBox.getSelectionModel().selectFirst();
                qSubBox.getSelectionModel().selectFirst();
            }
        } catch (Exception ignored) {}

        getChildren().addAll(title, sub, new HBox(16, practiceCard, quizCard));
    }
}
