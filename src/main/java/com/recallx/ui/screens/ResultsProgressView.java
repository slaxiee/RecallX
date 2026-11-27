package com.recallx.ui.screens;

import com.recallx.dao.StudyDAO;
import com.recallx.model.*;
import com.recallx.util.AlertUtil;
import com.recallx.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class ResultsProgressView extends VBox {
    public ResultsProgressView() {
        setSpacing(16);
        StudyDAO dao = new StudyDAO();
        Student student = (Student) SessionManager.getCurrentUser();

        Label title = new Label("Results and Progress");
        title.getStyleClass().add("page-title");

        TableView<QuizResult> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        HBox.setHgrow(table, Priority.ALWAYS);

        TableColumn<QuizResult, String> cDate = new TableColumn<>("Date");
        cDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDateSaved() != null ? c.getValue().getDateSaved().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")) : ""));
        TableColumn<QuizResult, String> cSub = new TableColumn<>("Subject");
        cSub.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSubjectName()));
        TableColumn<QuizResult, String> cScore = new TableColumn<>("Score");
        cScore.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getScore() + " / " + c.getValue().getTotalItems()));
        TableColumn<QuizResult, String> cPct = new TableColumn<>("%");
        cPct.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPercentage() + "%"));
        table.getColumns().addAll(cDate, cSub, cScore, cPct);

        VBox detailCard = new VBox(10);
        detailCard.getStyleClass().add("card");
        detailCard.setPrefWidth(360);
        detailCard.getChildren().add(new Label("Select a quiz result to inspect answers."));

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                detailCard.getChildren().clear();
                detailCard.getChildren().add(new Label("Quiz: " + newV.getSubjectName() + " (" + newV.getSummary() + ")"));
                try {
                    List<QuizAnswer> ans = dao.getQuizAnswers(newV.getQuizId());
                    int n = 1;
                    for (QuizAnswer qa : ans) {
                        Label l = new Label("Q" + n++ + ": " + qa.getQuestion().getQuestionText()
                                + " -> " + (qa.isCorrect() ? "Correct" : "Incorrect"));
                        l.setWrapText(true);
                        detailCard.getChildren().add(l);
                    }
                } catch (Exception ex) {
                    detailCard.getChildren().add(new Label("Error: " + ex.getMessage()));
                }
            }
        });

        try {
            table.getItems().setAll(dao.getQuizResultsByStudent(student.getUserId()));
        } catch (Exception ex) {
            AlertUtil.error("Error", ex.getMessage());
        }

        getChildren().addAll(title, new HBox(16, table, detailCard));
    }
}
