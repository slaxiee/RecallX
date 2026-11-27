package com.recallx.ui.screens;

import com.recallx.MainApp;
import com.recallx.dao.UserDAO;
import com.recallx.util.AlertUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class RegistrationView extends BorderPane {
    private final UserDAO userDAO = new UserDAO();

    public RegistrationView() {
        HBox top = new HBox(12);
        top.getStyleClass().add("topbar");
        top.setAlignment(Pos.CENTER_LEFT);
        Label brand = new Label("RecallX");
        brand.getStyleClass().add("topbar-title");
        Label tag = new Label("Practice. Remember. Master.");
        tag.getStyleClass().add("topbar-subtitle");
        top.getChildren().addAll(brand, tag);
        setTop(top);

        VBox card = new VBox(12);
        card.getStyleClass().add("card");
        card.setMaxWidth(450);
        card.setPadding(new Insets(28));

        Label heading = new Label("Create your account");
        heading.getStyleClass().add("page-title");
        Label sub = new Label("Student registration");
        sub.getStyleClass().add("page-subtitle");

        TextField nameField = new TextField();
        nameField.setPromptText("Maria Santos");

        TextField emailField = new TextField();
        emailField.setPromptText("maria@email.com");

        TextField courseField = new TextField();
        courseField.setPromptText("BSIT");

        PasswordField passField = new PasswordField();
        PasswordField confirmField = new PasswordField();

        GridPane passGrid = new GridPane();
        passGrid.setHgap(10);
        passGrid.add(new Label("Password"), 0, 0);
        passGrid.add(new Label("Confirm password"), 1, 0);
        passGrid.add(passField, 0, 1);
        passGrid.add(confirmField, 1, 1);

        Button regBtn = new Button("Register");
        regBtn.getStyleClass().add("btn-primary");
        regBtn.setMaxWidth(Double.MAX_VALUE);

        regBtn.setOnAction(e -> {
            if (nameField.getText().isBlank() || emailField.getText().isBlank()
                    || courseField.getText().isBlank() || passField.getText().isBlank()) {
                AlertUtil.error("Validation Error", "All fields are required.");
                return;
            }
            if (!passField.getText().equals(confirmField.getText())) {
                AlertUtil.error("Validation Error", "Passwords do not match.");
                return;
            }
            try {
                userDAO.registerStudent(nameField.getText(), emailField.getText(), courseField.getText(), passField.getText());
                AlertUtil.info("Registration Complete", "Account created! You can now log in.");
                MainApp.showLogin();
            } catch (Exception ex) {
                AlertUtil.error("Registration Failed", ex.getMessage());
            }
        });

        Hyperlink loginLink = new Hyperlink("Log in");
        loginLink.setOnAction(e -> MainApp.showLogin());
        HBox footer = new HBox(4, new Label("Already registered?"), loginLink);
        footer.setAlignment(Pos.CENTER);

        card.getChildren().addAll(
                heading, sub,
                new Label("Full name"), nameField,
                new Label("Email"), emailField,
                new Label("Course"), courseField,
                passGrid, regBtn, footer
        );

        StackPane center = new StackPane(card);
        center.setPadding(new Insets(24));
        setCenter(center);
    }
}
