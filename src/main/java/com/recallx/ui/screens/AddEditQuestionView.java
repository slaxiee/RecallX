package com.recallx.ui.screens;

import com.recallx.dao.StudyDAO;
import com.recallx.model.Question;
import com.recallx.model.Student;
import com.recallx.model.Subject;
import com.recallx.model.Topic;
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

public class AddEditQuestionView extends VBox {
    public AddEditQuestionView(AppShell shell, Question existing) {
        ThemeManager.bindToRoot(this);
        setSpacing(20);
        setPadding(new Insets(6, 10, 28, 10));

        StudyDAO dao = new StudyDAO();
        Student student = (Student) SessionManager.getCurrentUser();
        boolean isEdit = existing != null;

        // --- HEADER ---
        VBox headerBox = new VBox(4);
        Label title = new Label(isEdit ? "Edit Question" : "Add Question");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label(isEdit
                ? "Update the prompt, answer, or difficulty level for this card."
                : "Create a new active-recall flashcard and quiz item.");
        subtitle.getStyleClass().add("page-subtitle");
        headerBox.getChildren().addAll(title, subtitle);

        // --- FORM CARD ---
        VBox card = new VBox(16);
        card.getStyleClass().add("card");
        card.setMaxWidth(680);

        ComboBox<Subject> subBox = new ComboBox<>();
        subBox.setMaxWidth(Double.MAX_VALUE);
        subBox.setPromptText("Loading subjects...");
        subBox.setDisable(true);

        ComboBox<Topic> topicBox = new ComboBox<>();
        topicBox.setMaxWidth(Double.MAX_VALUE);
        topicBox.setPromptText("Select a subject first");
        topicBox.setDisable(true);

        HBox selectorsRow = new HBox(14,
                createFieldGroup("Subject", subBox),
                createFieldGroup("Topic", topicBox)
        );
        HBox.setHgrow(selectorsRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(selectorsRow.getChildren().get(1), Priority.ALWAYS);

        TextArea qArea = new TextArea(isEdit ? existing.getQuestionText() : "");
        qArea.setPromptText("Enter the question or concept prompt...");
        qArea.setWrapText(true);
        qArea.setPrefRowCount(3);

        TextArea aArea = new TextArea(isEdit ? existing.getAnswer() : "");
        aArea.setPromptText("Enter the target answer or explanation...");
        aArea.setWrapText(true);
        aArea.setPrefRowCount(3);

        ToggleGroup diffGroup = new ToggleGroup();
        RadioButton rbEasy = new RadioButton("Easy");
        RadioButton rbMed = new RadioButton("Medium");
        RadioButton rbHard = new RadioButton("Hard");
        rbEasy.setToggleGroup(diffGroup);
        rbMed.setToggleGroup(diffGroup);
        rbHard.setToggleGroup(diffGroup);
        rbMed.setSelected(true);
        if (isEdit) {
            if ("Easy".equals(existing.getDifficulty())) rbEasy.setSelected(true);
            else if ("Hard".equals(existing.getDifficulty())) rbHard.setSelected(true);
        }

        HBox diffRow = new HBox(18, rbEasy, rbMed, rbHard);
        diffRow.setAlignment(Pos.CENTER_LEFT);

        Button saveBtn = new Button(isEdit ? "Update question" : "Save question");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setCursor(Cursor.HAND);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("btn-secondary");
        cancelBtn.setCursor(Cursor.HAND);
        cancelBtn.setOnAction(e -> shell.navigate("Questions"));

        HBox actionsRow = new HBox(10, saveBtn, cancelBtn);
        actionsRow.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(actionsRow, new Insets(6, 0, 0, 0));

        card.getChildren().addAll(
                selectorsRow,
                createFieldGroup("Question", qArea),
                createFieldGroup("Answer", aArea),
                createFieldGroup("Difficulty level", diffRow),
                actionsRow
        );

        getChildren().addAll(headerBox, card);

        // --- ASYNC TOPIC LOADING ON SUBJECT CHANGE ---
        subBox.setOnAction(e -> {
            Subject s = subBox.getValue();
            if (s == null) return;

            topicBox.setDisable(true);
            topicBox.getItems().clear();
            topicBox.setPromptText("Loading topics...");

            int subjectId = s.getSubjectId();
            CompletableFuture.supplyAsync(() -> {
                try {
                    return dao.getTopicsBySubject(subjectId);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }).thenAccept(topics -> Platform.runLater(() -> {
                topicBox.getItems().setAll(topics);
                topicBox.setDisable(topics.isEmpty());
                if (topics.isEmpty()) {
                    topicBox.setPromptText("No topics in this subject");
                } else if (isEdit) {
                    topics.stream()
                            .filter(t -> t.getTopicId() == existing.getTopicId())
                            .findFirst()
                            .ifPresentOrElse(
                                    topicBox.getSelectionModel()::select,
                                    () -> topicBox.getSelectionModel().selectFirst()
                            );
                } else {
                    topicBox.getSelectionModel().selectFirst();
                }
            })).exceptionally(ex -> {
                Platform.runLater(() -> topicBox.setPromptText("Failed to load topics"));
                return null;
            });
        });

        // --- ASYNC SAVE ---
        saveBtn.setOnAction(e -> {
            Topic selTopic = topicBox.getValue();
            if (selTopic == null || qArea.getText().isBlank() || aArea.getText().isBlank()) {
                AlertUtil.error("Validation Error", "Subject, Topic, Question, and Answer are required.");
                return;
            }

            String diff = ((RadioButton) diffGroup.getSelectedToggle()).getText();
            int topicId = selTopic.getTopicId();
            String qText = qArea.getText().trim();
            String aText = aArea.getText().trim();

            saveBtn.setDisable(true);
            cancelBtn.setDisable(true);
            saveBtn.setText("Saving...");

            CompletableFuture.runAsync(() -> {
                try {
                    if (!isEdit) {
                        dao.addQuestion(topicId, qText, aText, diff);
                    } else {
                        dao.updateQuestion(existing.getQuestionId(), topicId, qText, aText, diff);
                    }
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }).thenRun(() -> Platform.runLater(() -> shell.navigate("Questions")))
              .exceptionally(ex -> {
                  Platform.runLater(() -> {
                      saveBtn.setDisable(false);
                      cancelBtn.setDisable(false);
                      saveBtn.setText(isEdit ? "Update question" : "Save question");
                      AlertUtil.error("Error", ex.getCause().getMessage());
                  });
                  return null;
              });
        });

        // --- INITIAL ASYNC SUBJECT FETCH ---
        int studentId = student.getUserId();
        CompletableFuture.supplyAsync(() -> {
            try {
                List<Subject> subjects = dao.getSubjectsByStudent(studentId);
                Subject matchedSubject = null;
                if (isEdit) {
                    for (Subject s : subjects) {
                        List<Topic> topics = dao.getTopicsBySubject(s.getSubjectId());
                        if (topics.stream().anyMatch(t -> t.getTopicId() == existing.getTopicId())) {
                            matchedSubject = s;
                            break;
                        }
                    }
                }
                return new Object[]{subjects, matchedSubject};
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }).thenAccept(res -> Platform.runLater(() -> {
            @SuppressWarnings("unchecked")
            List<Subject> subjects = (List<Subject>) res[0];
            Subject matchedSubject = (Subject) res[1];

            subBox.getItems().setAll(subjects);
            subBox.setDisable(subjects.isEmpty());
            if (subjects.isEmpty()) {
                subBox.setPromptText("No subjects found");
            } else if (matchedSubject != null) {
                subBox.getSelectionModel().select(matchedSubject);
            } else {
                subBox.getSelectionModel().selectFirst();
            }
        })).exceptionally(ex -> {
            Platform.runLater(() -> subBox.setPromptText("Failed to load subjects"));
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