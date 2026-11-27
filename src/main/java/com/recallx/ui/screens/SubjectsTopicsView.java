package com.recallx.ui.screens;

import com.recallx.dao.StudyDAO;
import com.recallx.model.Student;
import com.recallx.model.Subject;
import com.recallx.model.Topic;
import com.recallx.util.AlertUtil;
import com.recallx.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class SubjectsTopicsView extends VBox {
    private final StudyDAO dao = new StudyDAO();
    private final Student student = (Student) SessionManager.getCurrentUser();
    private final ListView<Subject> subjectList = new ListView<>();
    private final TableView<Topic> topicTable = new TableView<>();
    private final Label rightHeader = new Label("Topics");

    public SubjectsTopicsView() {
        setSpacing(16);

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titles = new VBox(4, labelWithClass("Subjects and Topics", "page-title"),
                labelWithClass("Organize your questions under subjects and topics.", "page-subtitle"));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addSubBtn = new Button("+ Add subject");
        addSubBtn.getStyleClass().add("btn-primary");
        addSubBtn.setOnAction(e -> promptSubject(null));
        header.getChildren().addAll(titles, spacer, addSubBtn);

        VBox leftCard = new VBox(10);
        leftCard.getStyleClass().add("card");
        leftCard.setPrefWidth(320);

        Button editSubBtn = new Button("Edit");
        editSubBtn.getStyleClass().add("btn-secondary");
        editSubBtn.setOnAction(e -> {
            Subject sel = subjectList.getSelectionModel().getSelectedItem();
            if (sel != null) promptSubject(sel);
        });

        Button delSubBtn = new Button("Delete");
        delSubBtn.getStyleClass().add("btn-danger");
        delSubBtn.setOnAction(e -> {
            Subject sel = subjectList.getSelectionModel().getSelectedItem();
            if (sel != null && AlertUtil.confirm("Delete Subject",
                    "Deleting '" + sel.getName() + "' also deletes all its topics and questions. Continue?")) {
                try {
                    dao.deleteSubject(sel.getSubjectId());
                    loadSubjects();
                } catch (Exception ex) {
                    AlertUtil.error("Error", ex.getMessage());
                }
            }
        });

        leftCard.getChildren().addAll(new Label("Subjects"), subjectList, new HBox(8, editSubBtn, delSubBtn));

        VBox rightCard = new VBox(10);
        rightCard.getStyleClass().add("card");
        HBox.setHgrow(rightCard, Priority.ALWAYS);

        HBox topicTop = new HBox(10);
        topicTop.setAlignment(Pos.CENTER_LEFT);
        Region rSpacer = new Region();
        HBox.setHgrow(rSpacer, Priority.ALWAYS);
        Button addTopicBtn = new Button("+ Add topic");
        addTopicBtn.getStyleClass().add("btn-primary");
        addTopicBtn.setOnAction(e -> {
            Subject sel = subjectList.getSelectionModel().getSelectedItem();
            if (sel == null) {
                AlertUtil.info("Select Subject", "Please select a subject first.");
                return;
            }
            promptTopic(sel.getSubjectId(), null);
        });
        topicTop.getChildren().addAll(rightHeader, rSpacer, addTopicBtn);

        topicTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<Topic, String> colTitle = new TableColumn<>("Topic");
        colTitle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        TableColumn<Topic, String> colCount = new TableColumn<>("Questions");
        colCount.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuestionCount())));
        topicTable.getColumns().addAll(colTitle, colCount);

        Button editTopicBtn = new Button("Edit Topic");
        editTopicBtn.getStyleClass().add("btn-secondary");
        editTopicBtn.setOnAction(e -> {
            Subject s = subjectList.getSelectionModel().getSelectedItem();
            Topic t = topicTable.getSelectionModel().getSelectedItem();
            if (s != null && t != null) promptTopic(s.getSubjectId(), t);
        });

        Button delTopicBtn = new Button("Delete Topic");
        delTopicBtn.getStyleClass().add("btn-danger");
        delTopicBtn.setOnAction(e -> {
            Subject s = subjectList.getSelectionModel().getSelectedItem();
            Topic t = topicTable.getSelectionModel().getSelectedItem();
            if (s != null && t != null && AlertUtil.confirm("Delete Topic",
                    "Deleting topic '" + t.getTitle() + "' also deletes its questions. Continue?")) {
                try {
                    dao.deleteTopic(t.getTopicId());
                    loadTopics(s);
                } catch (Exception ex) {
                    AlertUtil.error("Error", ex.getMessage());
                }
            }
        });

        rightCard.getChildren().addAll(topicTop, topicTable, new HBox(8, editTopicBtn, delTopicBtn));

        subjectList.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) loadTopics(newV);
        });

        HBox split = new HBox(16, leftCard, rightCard);
        getChildren().addAll(header, split);
        loadSubjects();
    }

    private void loadSubjects() {
        try {
            subjectList.getItems().setAll(dao.getSubjectsByStudent(student.getUserId()));
            if (!subjectList.getItems().isEmpty()) {
                subjectList.getSelectionModel().selectFirst();
            } else {
                topicTable.getItems().clear();
            }
        } catch (Exception ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }

    private void loadTopics(Subject s) {
        rightHeader.setText("Topics in " + s.getName());
        try {
            topicTable.getItems().setAll(dao.getTopicsBySubject(s.getSubjectId()));
        } catch (Exception ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }

    private void promptSubject(Subject existing) {
        TextInputDialog dialog = new TextInputDialog(existing != null ? existing.getName() : "");
        dialog.setTitle(existing == null ? "Add Subject" : "Edit Subject");
        dialog.setHeaderText("Enter subject name:");
        dialog.showAndWait().ifPresent(name -> {
            if (!name.isBlank()) {
                try {
                    if (existing == null) dao.addSubject(student.getUserId(), name, "");
                    else dao.updateSubject(existing.getSubjectId(), name, existing.getDescription());
                    loadSubjects();
                } catch (Exception ex) {
                    AlertUtil.error("Error", ex.getMessage());
                }
            }
        });
    }

    private void promptTopic(int subjectId, Topic existing) {
        TextInputDialog dialog = new TextInputDialog(existing != null ? existing.getTitle() : "");
        dialog.setTitle(existing == null ? "Add Topic" : "Edit Topic");
        dialog.setHeaderText("Enter topic title:");
        dialog.showAndWait().ifPresent(title -> {
            if (!title.isBlank()) {
                try {
                    if (existing == null) dao.addTopic(subjectId, title);
                    else dao.updateTopic(existing.getTopicId(), title);
                    loadTopics(subjectList.getSelectionModel().getSelectedItem());
                } catch (Exception ex) {
                    AlertUtil.error("Error", ex.getMessage());
                }
            }
        });
    }

    private Label labelWithClass(String text, String cls) {
        Label l = new Label(text);
        l.getStyleClass().add(cls);
        return l;
    }
}
