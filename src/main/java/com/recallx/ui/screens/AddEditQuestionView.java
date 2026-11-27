package com.recallx.ui.screens;

import com.recallx.dao.StudyDAO;
import com.recallx.model.*;
import com.recallx.ui.components.AppShell;
import com.recallx.util.AlertUtil;
import com.recallx.util.SessionManager;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class AddEditQuestionView extends VBox {
    public AddEditQuestionView(AppShell shell, Question existing) {
        setSpacing(16);
        StudyDAO dao = new StudyDAO();
        Student student = (Student) SessionManager.getCurrentUser();

        Label title = new Label(existing == null ? "Add Question" : "Edit Question");
        title.getStyleClass().add("page-title");

        VBox card = new VBox(12);
        card.getStyleClass().add("card");
        card.setMaxWidth(640);

        ComboBox<Subject> subBox = new ComboBox<>();
        ComboBox<Topic> topicBox = new ComboBox<>();

        subBox.setOnAction(e -> {
            Subject s = subBox.getValue();
            if (s != null) {
                try {
                    topicBox.getItems().setAll(dao.getTopicsBySubject(s.getSubjectId()));
                    if (!topicBox.getItems().isEmpty()) topicBox.getSelectionModel().selectFirst();
                } catch (Exception ignored) {}
            }
        });

        TextArea qArea = new TextArea(existing != null ? existing.getQuestionText() : "");
        qArea.setPrefRowCount(3);
        TextArea aArea = new TextArea(existing != null ? existing.getAnswer() : "");
        aArea.setPrefRowCount(3);

        ToggleGroup diffGroup = new ToggleGroup();
        RadioButton rbEasy = new RadioButton("Easy");
        RadioButton rbMed = new RadioButton("Medium");
        RadioButton rbHard = new RadioButton("Hard");
        rbEasy.setToggleGroup(diffGroup);
        rbMed.setToggleGroup(diffGroup);
        rbHard.setToggleGroup(diffGroup);
        rbMed.setSelected(true);
        if (existing != null) {
            if ("Easy".equals(existing.getDifficulty())) rbEasy.setSelected(true);
            else if ("Hard".equals(existing.getDifficulty())) rbHard.setSelected(true);
        }

        Button saveBtn = new Button("Save question");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setOnAction(e -> {
            Topic selTopic = topicBox.getValue();
            if (selTopic == null || qArea.getText().isBlank() || aArea.getText().isBlank()) {
                AlertUtil.error("Validation Error", "Subject, Topic, Question, and Answer are required.");
                return;
            }
            String diff = ((RadioButton) diffGroup.getSelectedToggle()).getText();
            try {
                if (existing == null) dao.addQuestion(selTopic.getTopicId(), qArea.getText(), aArea.getText(), diff);
                else dao.updateQuestion(existing.getQuestionId(), selTopic.getTopicId(), qArea.getText(), aArea.getText(), diff);
                shell.navigate("Questions");
            } catch (Exception ex) {
                AlertUtil.error("Error", ex.getMessage());
            }
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("btn-secondary");
        cancelBtn.setOnAction(e -> shell.navigate("Questions"));

        try {
            subBox.getItems().setAll(dao.getSubjectsByStudent(student.getUserId()));
            if (!subBox.getItems().isEmpty()) {
                subBox.getSelectionModel().selectFirst();
                subBox.fireEvent(new javafx.event.ActionEvent());
            }
        } catch (Exception ignored) {}

        card.getChildren().addAll(
                new Label("Subject"), subBox,
                new Label("Topic"), topicBox,
                new Label("Question"), qArea,
                new Label("Answer"), aArea,
                new Label("Difficulty level"), new HBox(14, rbEasy, rbMed, rbHard),
                new HBox(10, saveBtn, cancelBtn)
        );

        getChildren().addAll(title, card);
    }
}
