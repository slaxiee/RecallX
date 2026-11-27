package com.recallx.ui.screens;

import com.recallx.dao.UserDAO;
import com.recallx.model.Student;
import com.recallx.util.AlertUtil;
import com.recallx.util.SessionManager;
import com.recallx.util.ThemeManager;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.concurrent.CompletableFuture;

public class ProfileView extends VBox {
    public ProfileView() {
        ThemeManager.bindToRoot(this);
        boolean dark = ThemeManager.isDarkMode();
        String textPrimary = dark ? "#F8FAFC" : "#0F172A";
        String textMuted = dark ? "#94A3B8" : "#64748B";

        setSpacing(20);
        setPadding(new Insets(6, 10, 28, 10));

        Student student = (Student) SessionManager.getCurrentUser();
        UserDAO userDAO = new UserDAO();

        // --- HEADER ---
        VBox headerBox = new VBox(4);
        Label title = new Label("My Profile");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Manage your personal details, academic course, and account password.");
        subtitle.getStyleClass().add("page-subtitle");
        headerBox.getChildren().addAll(title, subtitle);

        // --- PROFILE CARD ---
        VBox card = new VBox(16);
        card.getStyleClass().add("card");
        card.setMaxWidth(580);

        HBox accountHeader = new HBox(10);
        accountHeader.setAlignment(Pos.CENTER_LEFT);
        Label accountTitle = new Label("Account information");
        accountTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label rolePill = new Label("STUDENT");
        rolePill.setStyle(
                "-fx-background-color: #EEF2FF;" +
                "-fx-text-fill: #4F46E5;" +
                "-fx-font-size: 10.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 10 4 10;" +
                "-fx-background-radius: 999;"
        );
        accountHeader.getChildren().addAll(accountTitle, spacer, rolePill);

        TextField nameField = new TextField(student.getFullName());
        nameField.setPromptText("Enter your full name");

        TextField courseField = new TextField(student.getCourse());
        courseField.setPromptText("e.g., BSIT");

        TextField emailField = new TextField(student.getEmail());
        emailField.setPromptText("student@email.com");

        Separator divider = new Separator();
        VBox.setMargin(divider, new Insets(4, 0, 2, 0));

        VBox securityHeader = new VBox(2);
        Label securityTitle = new Label("Change password");
        securityTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");
        Label securitySub = new Label("Leave blank to keep your current password.");
        securitySub.setStyle("-fx-font-size: 12px; -fx-text-fill: " + textMuted + ";");
        securityHeader.getChildren().addAll(securityTitle, securitySub);

        PasswordField newPass = new PasswordField();
        newPass.setPromptText("New password");

        PasswordField confPass = new PasswordField();
        confPass.setPromptText("Confirm new password");

        HBox passwordRow = new HBox(14,
                createFieldGroup("New password", newPass),
                createFieldGroup("Confirm new password", confPass)
        );
        HBox.setHgrow(passwordRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(passwordRow.getChildren().get(1), Priority.ALWAYS);

        Button saveBtn = new Button("Save changes");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setCursor(Cursor.HAND);

        HBox actionRow = new HBox(saveBtn);
        actionRow.setAlignment(Pos.CENTER_RIGHT);
        VBox.setMargin(actionRow, new Insets(4, 0, 0, 0));

        saveBtn.setOnAction(e -> {
            String newName = nameField.getText().trim();
            String newCourse = courseField.getText().trim();
            String newEmail = emailField.getText().trim();
            String passVal = newPass.getText();
            String confVal = confPass.getText();

            if (newName.isBlank() || newCourse.isBlank() || newEmail.isBlank()) {
                AlertUtil.error("Validation Error", "Name, Course, and Email cannot be blank.");
                return;
            }
            if (!passVal.isBlank() && !passVal.equals(confVal)) {
                AlertUtil.error("Validation Error", "New passwords do not match.");
                return;
            }

            String prevName = student.getFullName();
            String prevCourse = student.getCourse();
            String prevEmail = student.getEmail();

            student.setFullName(newName);
            student.setCourse(newCourse);
            student.setEmail(newEmail);

            saveBtn.setDisable(true);
            saveBtn.setText("Saving...");

            CompletableFuture.runAsync(() -> {
                try {
                    userDAO.updateStudentProfile(student, passVal);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }).thenRun(() -> Platform.runLater(() -> {
                saveBtn.setDisable(false);
                saveBtn.setText("Save changes");
                newPass.clear();
                confPass.clear();
                AlertUtil.info("Profile Updated", "Your profile changes have been saved.");
            })).exceptionally(ex -> {
                Platform.runLater(() -> {
                    student.setFullName(prevName);
                    student.setCourse(prevCourse);
                    student.setEmail(prevEmail);
                    saveBtn.setDisable(false);
                    saveBtn.setText("Save changes");
                    AlertUtil.error("Update Failed", ex.getCause().getMessage());
                });
                return null;
            });
        });

        card.getChildren().addAll(
                accountHeader,
                createFieldGroup("Full name", nameField),
                createFieldGroup("Course", courseField),
                createFieldGroup("Email address", emailField),
                divider,
                securityHeader,
                passwordRow,
                actionRow
        );

        getChildren().addAll(headerBox, card);
    }

    private VBox createFieldGroup(String labelText, javafx.scene.Node field) {
        VBox group = new VBox(6);
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("field-label");
        group.getChildren().addAll(lbl, field);
        return group;
    }
}