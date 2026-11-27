package com.recallx.ui.screens;

import com.recallx.MainApp;
import com.recallx.dao.UserDAO;
import com.recallx.model.User;
import com.recallx.util.SessionManager;
import com.recallx.util.ThemeManager;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.concurrent.CompletableFuture;

public class LoginView extends BorderPane {
    private final UserDAO userDAO = new UserDAO();

    public LoginView() {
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

        Label badge = new Label("ACTIVE RECALL STUDY SUITE");
        badge.getStyleClass().add("auth-badge");

        Label heroTitle = new Label("Practice.\nRemember.\nMaster.");
        heroTitle.getStyleClass().add("auth-hero-title");

        Label heroSub = new Label(
                "Organize your subjects, drill active-recall flashcards, and measure mastery with self-paced quizzes."
        );
        heroSub.getStyleClass().add("auth-hero-subtitle");
        heroSub.setWrapText(true);

        VBox featureList = new VBox(12,
                createFeatureItem("Active Recall Flashcards", "Flip through topic decks and flag cards for review."),
                createFeatureItem("Topic-Based Self Quizzes", "Test retention and track score history across subjects.")
        );
        VBox.setMargin(featureList, new Insets(8, 0, 0, 0));

        heroPanel.getChildren().addAll(brandRow, badge, heroTitle, heroSub, featureList);

        // --- RIGHT PANEL: Compact Elevated Login Card ---
        VBox card = new VBox(16);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(420);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        VBox headerBox = new VBox(4);
        Label heading = new Label("Welcome back");
        heading.getStyleClass().add("auth-title");
        Label sub = new Label("Enter your credentials to access your workspace");
        sub.getStyleClass().add("auth-subtitle");
        headerBox.getChildren().addAll(heading, sub);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("alert-error");
        errorLabel.setMaxWidth(Double.MAX_VALUE);
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        VBox emailGroup = new VBox(6);
        Label emailLbl = new Label("Email address");
        emailLbl.getStyleClass().add("field-label");
        TextField emailField = new TextField();
        emailField.setPromptText("student@email.com");
        emailGroup.getChildren().addAll(emailLbl, emailField);

        VBox passGroup = new VBox(6);
        Label passLbl = new Label("Password");
        passLbl.getStyleClass().add("field-label");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("••••••••");
        passGroup.getChildren().addAll(passLbl, passwordField);

        Button loginBtn = new Button("Log in");
        loginBtn.getStyleClass().add("btn-primary");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setDefaultButton(true);
        VBox.setMargin(loginBtn, new Insets(6, 0, 0, 0));

        loginBtn.setOnAction(e -> {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
            String email = emailField.getText().trim();
            String pass = passwordField.getText();
            if (email.isBlank() || pass.isBlank()) {
                showError(errorLabel, "Please enter both email and password.");
                return;
            }

            loginBtn.setDisable(true);
            emailField.setDisable(true);
            passwordField.setDisable(true);
            loginBtn.setText("Logging in...");

            CompletableFuture.supplyAsync(() -> {
                try {
                    return userDAO.authenticate(email, pass);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }).thenAccept(user -> Platform.runLater(() -> {
                if (user == null) {
                    resetForm(loginBtn, emailField, passwordField);
                    showError(errorLabel, "Invalid email or password.");
                } else {
                    SessionManager.setCurrentUser(user);
                    MainApp.showAppShell();
                }
            })).exceptionally(ex -> {
                Platform.runLater(() -> {
                    resetForm(loginBtn, emailField, passwordField);
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    if (cause instanceof IllegalStateException) {
                        showError(errorLabel, cause.getMessage());
                    } else {
                        showError(errorLabel, "Database error: " + cause.getMessage());
                    }
                });
                return null;
            });
        });

        Separator divider = new Separator();
        VBox.setMargin(divider, new Insets(4, 0, 0, 0));

        Label noAccountLbl = new Label("Don't have an account?");
        noAccountLbl.getStyleClass().add("auth-footer-text");
        Hyperlink regLink = new Hyperlink("Create an account");
        regLink.setOnAction(e -> MainApp.showRegistration());

        HBox footer = new HBox(6, noAccountLbl, regLink);
        footer.setAlignment(Pos.CENTER);

        card.getChildren().addAll(
                headerBox,
                errorLabel,
                emailGroup,
                passGroup,
                loginBtn,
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

        Platform.runLater(emailField::requestFocus);
    }

    private void resetForm(Button loginBtn, TextField emailField, PasswordField passwordField) {
        loginBtn.setDisable(false);
        emailField.setDisable(false);
        passwordField.setDisable(false);
        loginBtn.setText("Log in");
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