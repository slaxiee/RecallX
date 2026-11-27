package com.recallx.ui.screens;

import com.recallx.MainApp;
import com.recallx.dao.UserDAO;
import com.recallx.util.AlertUtil;
import com.recallx.util.ThemeManager;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.concurrent.CompletableFuture;

public class RegistrationView extends BorderPane {
    private final UserDAO userDAO = new UserDAO();

    public RegistrationView() {
        ThemeManager.bindToRoot(this);

        // --- LEFT PANEL: Brand & Feature Showcase ---
        VBox heroPanel = new VBox(22);
        heroPanel.getStyleClass().add("auth-hero-panel");
        heroPanel.setAlignment(Pos.CENTER_LEFT);
        heroPanel.setPrefWidth(460);
        heroPanel.setMinWidth(380);

        HBox brandRow = new HBox(10);
        brandRow.setAlignment(Pos.CENTER_LEFT);
        Label brandIcon = new Label("RX");
        brandIcon.getStyleClass().add("auth-logo-mark");
        Label brandName = new Label("RecallX");
        brandName.getStyleClass().add("auth-logo-text");
        brandRow.getChildren().addAll(brandIcon, brandName);

        Label badge = new Label("STUDENT WORKSPACE");
        badge.getStyleClass().add("auth-badge");

        Label heroTitle = new Label("Build smarter\nstudy habits.");
        heroTitle.getStyleClass().add("auth-hero-title");

        Label heroSub = new Label(
                "Create your student account to organize subjects, drill active-recall cards, and track quiz mastery."
        );
        heroSub.getStyleClass().add("auth-hero-subtitle");
        heroSub.setWrapText(true);

        VBox featureList = new VBox(12,
                createFeatureItem("Structured Subject Decks", "Group questions by subject and topic for targeted review."),
                createFeatureItem("Progress & Score Insights", "Spot weak concepts early and measure retention over time.")
        );
        VBox.setMargin(featureList, new Insets(8, 0, 0, 0));

        heroPanel.getChildren().addAll(brandRow, badge, heroTitle, heroSub, featureList);

        // --- RIGHT PANEL: Compact Elevated Registration Card ---
        VBox card = new VBox(14);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(450);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        VBox headerBox = new VBox(4);
        Label heading = new Label("Create your account");
        heading.getStyleClass().add("auth-title");
        Label sub = new Label("Register as a student to start practicing");
        sub.getStyleClass().add("auth-subtitle");
        headerBox.getChildren().addAll(heading, sub);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("alert-error");
        errorLabel.setMaxWidth(Double.MAX_VALUE);
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        TextField nameField = new TextField();
        nameField.setPromptText("Maria Santos");

        TextField emailField = new TextField();
        emailField.setPromptText("maria@email.com");

        TextField courseField = new TextField();
        courseField.setPromptText("BSIT");

        PasswordField passField = new PasswordField();
        passField.setPromptText("••••••••");

        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("••••••••");

        HBox passRow = new HBox(12,
                createFieldGroup("Password", passField),
                createFieldGroup("Confirm password", confirmField)
        );
        HBox.setHgrow(passRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(passRow.getChildren().get(1), Priority.ALWAYS);

        Button regBtn = new Button("Create account");
        regBtn.getStyleClass().add("btn-primary");
        regBtn.setMaxWidth(Double.MAX_VALUE);
        regBtn.setDefaultButton(true);
        VBox.setMargin(regBtn, new Insets(6, 0, 0, 0));

        regBtn.setOnAction(e -> {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);

            String fullName = nameField.getText().trim();
            String email = emailField.getText().trim();
            String course = courseField.getText().trim();
            String pass = passField.getText();
            String confirm = confirmField.getText();

            if (fullName.isBlank() || email.isBlank() || course.isBlank() || pass.isBlank()) {
                showError(errorLabel, "All fields are required.");
                return;
            }
            if (!pass.equals(confirm)) {
                showError(errorLabel, "Passwords do not match.");
                return;
            }

            setFormDisabled(true, regBtn, nameField, emailField, courseField, passField, confirmField);
            regBtn.setText("Creating account...");

            CompletableFuture.runAsync(() -> {
                try {
                    userDAO.registerStudent(fullName, email, course, pass);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }).thenRun(() -> Platform.runLater(() -> {
                AlertUtil.info("Registration Complete", "Account created! You can now log in.");
                MainApp.showLogin();
            })).exceptionally(ex -> {
                Platform.runLater(() -> {
                    setFormDisabled(false, regBtn, nameField, emailField, courseField, passField, confirmField);
                    regBtn.setText("Create account");
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    showError(errorLabel, "Registration failed: " + cause.getMessage());
                });
                return null;
            });
        });

        Separator divider = new Separator();
        VBox.setMargin(divider, new Insets(2, 0, 0, 0));

        Label alreadyLbl = new Label("Already registered?");
        alreadyLbl.getStyleClass().add("auth-footer-text");
        Hyperlink loginLink = new Hyperlink("Log in");
        loginLink.setOnAction(e -> MainApp.showLogin());

        HBox footer = new HBox(6, alreadyLbl, loginLink);
        footer.setAlignment(Pos.CENTER);

        card.getChildren().addAll(
                headerBox,
                errorLabel,
                createFieldGroup("Full name", nameField),
                createFieldGroup("Email address", emailField),
                createFieldGroup("Course", courseField),
                passRow,
                regBtn,
                divider,
                footer
        );

        // Theme Toggle Button in Top-Right of Right Canvas
        Button themeBtn = new Button(ThemeManager.isDarkMode() ? "☀ Light" : "☾ Dark");
        themeBtn.getStyleClass().add("theme-toggle-btn");
        themeBtn.setOnAction(e -> {
            ThemeManager.toggleTheme(getScene());
            themeBtn.setText(ThemeManager.isDarkMode() ? "☀ Light" : "☾ Dark");
        });

        StackPane rightCanvas = new StackPane(card, themeBtn);
        rightCanvas.getStyleClass().add("auth-form-canvas");
        StackPane.setAlignment(themeBtn, Pos.TOP_RIGHT);
        HBox.setHgrow(rightCanvas, Priority.ALWAYS);

        HBox splitRoot = new HBox(heroPanel, rightCanvas);
        setCenter(splitRoot);

        Platform.runLater(nameField::requestFocus);
    }

    private void setFormDisabled(boolean disabled, Button regBtn, Control... fields) {
        regBtn.setDisable(disabled);
        for (Control field : fields) {
            field.setDisable(disabled);
        }
    }

    private VBox createFieldGroup(String labelText, javafx.scene.Node field) {
        VBox group = new VBox(5);
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("field-label");
        group.getChildren().addAll(lbl, field);
        return group;
    }

    private VBox createFeatureItem(String title, String description) {
        Label titleLbl = new Label(title);
        titleLbl.getStyleClass().add("auth-feature-title");
        Label descLbl = new Label(description);
        descLbl.getStyleClass().add("auth-feature-desc");
        descLbl.setWrapText(true);

        VBox box = new VBox(3, titleLbl, descLbl);
        box.getStyleClass().add("auth-feature-card");
        return box;
    }

    private void showError(Label lbl, String msg) {
        lbl.setText(msg);
        lbl.setVisible(true);
        lbl.setManaged(true);
    }
}