package com.recallx.ui.screens;

import com.recallx.dao.AdminDAO;
import com.recallx.model.Admin;
import com.recallx.model.Report;
import com.recallx.util.AlertUtil;
import com.recallx.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class AdminReportedContentView extends VBox {
    private final AdminDAO dao = new AdminDAO();
    private final Admin admin = (Admin) SessionManager.getCurrentUser();
    private final TableView<Report> table = new TableView<>();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final VBox detailCard = new VBox(10);

    public AdminReportedContentView() {
        setSpacing(16);
        Label title = new Label("Reported Content");
        title.getStyleClass().add("page-title");

        statusFilter.getItems().addAll("Pending", "Resolved", "Dismissed", "All");
        statusFilter.getSelectionModel().selectFirst();
        statusFilter.setOnAction(e -> refresh());

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        HBox.setHgrow(table, Priority.ALWAYS);

        TableColumn<Report, String> cQ = new TableColumn<>("Reported question");
        cQ.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getQuestionSnapshot()));
        TableColumn<Report, String> cReason = new TableColumn<>("Reason");
        cReason.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getReason()));
        TableColumn<Report, String> cStatus = new TableColumn<>("Status");
        cStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        table.getColumns().addAll(cQ, cReason, cStatus);

        detailCard.getStyleClass().add("card");
        detailCard.setPrefWidth(360);
        detailCard.getChildren().add(new Label("Select a report to review."));

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, r) -> {
            if (r != null) renderDetail(r);
        });

        getChildren().addAll(title, statusFilter, new HBox(16, table, detailCard));
        refresh();
    }

    private void renderDetail(Report r) {
        detailCard.getChildren().clear();
        Label head = new Label("Report #" + r.getReportId() + " (" + r.getStatus() + ")");
        head.setStyle("-fx-font-weight: bold;");
        Label by = new Label("Reported by: " + r.getStudentName());
        TextArea reasonArea = new TextArea(r.getReason());
        reasonArea.setEditable(false);
        reasonArea.setPrefRowCount(2);

        TextArea qArea = new TextArea(r.getQuestionSnapshot());
        qArea.setEditable(false);
        qArea.setPrefRowCount(2);

        CheckBox removeQCheck = new CheckBox("Also remove the reported question");
        removeQCheck.setDisable(r.getQuestionId() == null);

        Button resolveBtn = new Button("Resolve");
        resolveBtn.getStyleClass().add("btn-success");
        resolveBtn.setOnAction(e -> updateReport(r, "Resolved", removeQCheck.isSelected()));

        Button dismissBtn = new Button("Dismiss");
        dismissBtn.getStyleClass().add("btn-secondary");
        dismissBtn.setOnAction(e -> updateReport(r, "Dismissed", false));

        detailCard.getChildren().addAll(
                head, by,
                new Label("Reason:"), reasonArea,
                new Label("Reported question:"), qArea,
                removeQCheck, new HBox(10, resolveBtn, dismissBtn)
        );
    }

    private void updateReport(Report r, String status, boolean delQ) {
        try {
            dao.reviewReport(r.getReportId(), admin.getUserId(), status, delQ, r.getQuestionId());
            refresh();
            detailCard.getChildren().setAll(new Label("Report updated to " + status + "."));
        } catch (Exception ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }

    private void refresh() {
        try {
            table.getItems().setAll(dao.getReports(statusFilter.getValue()));
        } catch (Exception ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }
}
