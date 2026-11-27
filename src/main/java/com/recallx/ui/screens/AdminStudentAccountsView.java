package com.recallx.ui.screens;

import com.recallx.dao.UserDAO;
import com.recallx.model.Student;
import com.recallx.util.AlertUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class AdminStudentAccountsView extends VBox {
    private final UserDAO userDAO = new UserDAO();
    private final TableView<Student> table = new TableView<>();
    private final TextField searchField = new TextField();

    public AdminStudentAccountsView() {
        setSpacing(16);
        Label title = new Label("Student Accounts");
        title.getStyleClass().add("page-title");

        searchField.setPromptText("Search by name or email...");
        searchField.setPrefWidth(300);
        Button searchBtn = new Button("Search");
        searchBtn.getStyleClass().add("btn-secondary");
        searchBtn.setOnAction(e -> refresh());

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<Student, String> cName = new TableColumn<>("Name");
        cName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        TableColumn<Student, String> cEmail = new TableColumn<>("Email");
        cEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        TableColumn<Student, String> cCourse = new TableColumn<>("Course");
        cCourse.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCourse()));
        TableColumn<Student, String> cStatus = new TableColumn<>("Status");
        cStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAccountStatus()));

        TableColumn<Student, Void> cAct = new TableColumn<>("Actions");
        cAct.setCellFactory(col -> new TableCell<>() {
            final Button toggleBtn = new Button();
            final Button delBtn = new Button("Delete");
            final HBox pane = new HBox(6, toggleBtn, delBtn);
            {
                delBtn.getStyleClass().add("btn-danger");
                toggleBtn.setOnAction(e -> {
                    Student st = getTableView().getItems().get(getIndex());
                    String next = "Active".equals(st.getAccountStatus()) ? "Deactivated" : "Active";
                    try {
                        userDAO.updateAccountStatus(st.getUserId(), next);
                        refresh();
                    } catch (Exception ex) {
                        AlertUtil.error("Error", ex.getMessage());
                    }
                });
                delBtn.setOnAction(e -> {
                    Student st = getTableView().getItems().get(getIndex());
                    if (AlertUtil.confirm("Delete Student Account", "Permanently delete account for " + st.getFullName() + "?")) {
                        try {
                            userDAO.deleteStudentAccount(st.getUserId());
                            refresh();
                        } catch (Exception ex) {
                            AlertUtil.error("Error", ex.getMessage());
                        }
                    }
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Student st = getTableView().getItems().get(getIndex());
                    boolean isActive = "Active".equals(st.getAccountStatus());
                    toggleBtn.setText(isActive ? "Deactivate" : "Reactivate");
                    toggleBtn.getStyleClass().setAll(isActive ? "btn-secondary" : "btn-success");
                    setGraphic(pane);
                }
            }
        });

        table.getColumns().addAll(cName, cEmail, cCourse, cStatus, cAct);
        getChildren().addAll(title, new HBox(10, searchField, searchBtn), table);
        refresh();
    }

    private void refresh() {
        try {
            table.getItems().setAll(userDAO.getAllStudents(searchField.getText()));
        } catch (Exception ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }
}
