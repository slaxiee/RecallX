package com.recallx.ui.screens;

import com.recallx.dao.StudyDAO;
import com.recallx.model.*;
import com.recallx.ui.components.AppShell;
import com.recallx.util.AlertUtil;
import com.recallx.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class QuestionsView extends VBox {
    private final StudyDAO dao = new StudyDAO();
    private final Student student = (Student) SessionManager.getCurrentUser();
    private final TableView<Question> table = new TableView<>();
    private final TextField searchField = new TextField();
    private final ComboBox<Subject> subjectBox = new ComboBox<>();
    private final ComboBox<String> diffBox = new ComboBox<>();
    private final ComboBox<String> statusBox = new ComboBox<>();

    public QuestionsView(AppShell shell) {
        setSpacing(16);

        HBox top = new HBox(12);
        top.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Questions");
        title.getStyleClass().add("page-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button newBtn = new Button("+ New question");
        newBtn.getStyleClass().add("btn-primary");
        newBtn.setOnAction(e -> shell.setContent(new AddEditQuestionView(shell, null)));
        top.getChildren().addAll(title, spacer, newBtn);

        searchField.setPromptText("Search by keyword...");
        searchField.setPrefWidth(220);

        Subject allSub = new Subject(0, student.getUserId(), "All Subjects", "");
        subjectBox.getItems().add(allSub);
        subjectBox.getSelectionModel().selectFirst();

        diffBox.getItems().addAll("All", "Easy", "Medium", "Hard");
        diffBox.getSelectionModel().selectFirst();

        statusBox.getItems().addAll("All", "Remembered", "Needs Review", "Unpracticed");
        statusBox.getSelectionModel().selectFirst();

        Button filterBtn = new Button("Filter");
        filterBtn.getStyleClass().add("btn-secondary");
        filterBtn.setOnAction(e -> refresh());

        HBox filterBar = new HBox(10, searchField, subjectBox, diffBox, statusBox, filterBtn);
        filterBar.getStyleClass().add("card");

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<Question, String> cQ = new TableColumn<>("Question");
        cQ.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getQuestionText()));
        TableColumn<Question, String> cTopic = new TableColumn<>("Topic");
        cTopic.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTopicTitle()));
        TableColumn<Question, String> cDiff = new TableColumn<>("Difficulty");
        cDiff.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDifficulty()));
        TableColumn<Question, String> cStat = new TableColumn<>("Recall status");
        cStat.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getRecallStatus() != null ? c.getValue().getRecallStatus() : "Not practiced"));

        TableColumn<Question, Void> cAct = new TableColumn<>("Actions");
        cAct.setCellFactory(col -> new TableCell<>() {
            final Button editBtn = new Button("Edit");
            final Button delBtn = new Button("Delete");
            final Button repBtn = new Button("Report");
            final HBox pane = new HBox(6, editBtn, delBtn, repBtn);
            {
                editBtn.getStyleClass().add("btn-secondary");
                delBtn.getStyleClass().add("btn-danger");
                repBtn.getStyleClass().add("btn-secondary");
                editBtn.setOnAction(e -> shell.setContent(new AddEditQuestionView(shell, getTableView().getItems().get(getIndex()))));
                delBtn.setOnAction(e -> {
                    Question q = getTableView().getItems().get(getIndex());
                    if (AlertUtil.confirm("Delete Question", "Delete this question permanently?")) {
                        try {
                            dao.deleteQuestion(q.getQuestionId());
                            refresh();
                        } catch (Exception ex) {
                            AlertUtil.error("Error", ex.getMessage());
                        }
                    }
                });
                repBtn.setOnAction(e -> openReportDialog(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });

        table.getColumns().addAll(cQ, cTopic, cDiff, cStat, cAct);

        try {
            subjectBox.getItems().addAll(dao.getSubjectsByStudent(student.getUserId()));
        } catch (Exception ignored) {}

        getChildren().addAll(top, filterBar, table);
        refresh();
    }

    private void refresh() {
        try {
            Subject selSub = subjectBox.getValue();
            Integer subId = (selSub != null && selSub.getSubjectId() > 0) ? selSub.getSubjectId() : null;
            table.getItems().setAll(dao.getQuestions(
                    student.getUserId(), subId, null, diffBox.getValue(), statusBox.getValue(), searchField.getText()
            ));
        } catch (Exception ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }

    private void openReportDialog(Question q) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Report Question");
        dialog.setHeaderText("Tell the administrator why this question should be reviewed.");

        ComboBox<String> reasonBox = new ComboBox<>();
        reasonBox.getItems().addAll("Incorrect answer", "Inappropriate content", "Duplicate or unclear", "Other");
        reasonBox.getSelectionModel().selectFirst();

        TextArea details = new TextArea();
        details.setPromptText("Optional details...");
        details.setPrefRowCount(3);

        VBox content = new VBox(10,
                new Label("Question: " + q.getQuestionText()),
                new Label("Reason:"), reasonBox,
                new Label("Details (optional):"), details
        );
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                String fullReason = reasonBox.getValue() + (details.getText().isBlank() ? "" : ": " + details.getText().trim());
                try {
                    dao.submitReport(student.getUserId(), q.getQuestionId(), fullReason, q.getQuestionText());
                    AlertUtil.info("Report Submitted", "Your report has been saved with status Pending.");
                } catch (Exception ex) {
                    AlertUtil.error("Error", ex.getMessage());
                }
            }
        });
    }
}
