package com.recallx.ui.screens;

import com.recallx.dao.UserDAO;
import com.recallx.model.Student;
import com.recallx.util.AlertUtil;
import com.recallx.util.SessionManager;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class ProfileView extends VBox {
    public ProfileView() {
        setSpacing(16);
        Student student = (Student) SessionManager.getCurrentUser();
        UserDAO userDAO = new UserDAO();

        Label title = new Label("My Profile");
        title.getStyleClass().add("page-title");

        VBox card = new VBox(12);
        card.getStyleClass().add("card");
        card.setMaxWidth(540);

        TextField nameField = new TextField(student.getFullName());
        TextField courseField = new TextField(student.getCourse());
        TextField emailField = new TextField(student.getEmail());
        PasswordField newPass = new PasswordField();
        PasswordField confPass = new PasswordField();

        Button saveBtn = new Button("Save changes");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setOnAction(e -> {
            if (nameField.getText().isBlank() || courseField.getText().isBlank() || emailField.getText().isBlank()) {
                AlertUtil.error("Validation Error", "Name, Course, and Email cannot be blank.");
                return;
            }
            if (!newPass.getText().isBlank() && !newPass.getText().equals(confPass.getText())) {
                AlertUtil.error("Validation Error", "New passwords do not match.");
                return;
            }
            student.setFullName(nameField.getText());
            student.setCourse(courseField.getText());
            student.setEmail(emailField.getText());
            try {
                userDAO.updateStudentProfile(student, newPass.getText());
                newPass.clear();
                confPass.clear();
                AlertUtil.info("Profile Updated", "Your profile changes have been saved.");
            } catch (Exception ex) {
                AlertUtil.error("Update Failed", ex.getMessage());
            }
        });

        card.getChildren().addAll(
                new Label("Full name"), nameField,
                new Label("Course"), courseField,
                new Label("Email"), emailField,
                new Label("Change password (optional)"),
                new Label("New password"), newPass,
                new Label("Confirm new password"), confPass,
                saveBtn
        );

        getChildren().addAll(title, card);
    }
}
