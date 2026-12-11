package com.recallx.ui.components;

import com.recallx.MainApp;
import com.recallx.model.Admin;
import com.recallx.model.Student;
import com.recallx.model.Subject;
import com.recallx.model.Topic;
import com.recallx.model.User;
import com.recallx.ui.screens.*;
import com.recallx.util.SessionManager;
import com.recallx.util.ThemeManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

import java.util.LinkedHashMap;
import java.util.Map;

public class AppShell extends BorderPane {
    private final StackPane contentArea = new StackPane();
    private final Map<String, Button> navButtons = new LinkedHashMap<>();
    private String currentPage = "Dashboard";

    public AppShell() {
        ThemeManager.bindToRoot(this);

        User user = SessionManager.getCurrentUser();
        setTop(buildTopBar(user));
        setLeft(buildSidebar(user));

        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        contentArea.setPadding(new Insets(24));
        setCenter(scrollPane);

        if (user instanceof Student) {
            navigate("Dashboard");
        } else if (user instanceof Admin) {
            navigate("Overview");
        }
    }

    private HBox buildTopBar(User user) {
        HBox top = new HBox(12);
        top.getStyleClass().add("topbar");
        top.setAlignment(Pos.CENTER_LEFT);

        Label logoMark = new Label("RX");
        logoMark.setStyle(
                "-fx-background-color: #4F46E5;" +
                "-fx-text-fill: #FFFFFF;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 12px;" +
                "-fx-padding: 5 8 5 8;" +
                "-fx-background-radius: 7;"
        );

        Label title = new Label("RecallX");
        title.getStyleClass().add("topbar-title");
        Label sub = new Label("Practice. Remember. Master.");
        sub.getStyleClass().add("topbar-subtitle");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button themeBtn = new Button(ThemeManager.isDarkMode() ? "☀ Light" : "☾ Dark");
        themeBtn.getStyleClass().add("theme-toggle-btn");
        themeBtn.setCursor(Cursor.HAND);
        themeBtn.setOnAction(e -> {
            ThemeManager.toggleTheme(getScene());
            themeBtn.setText(ThemeManager.isDarkMode() ? "☀ Light" : "☾ Dark");
            if (currentPage != null) {
                navigate(currentPage);
            }
        });

        String roleTag = (user instanceof Admin) ? "Administrator" : "Student";
        Label pill = new Label(user.getFullName() + " · " + roleTag);
        pill.getStyleClass().addAll("user-pill", "topbar-user");

        top.getChildren().addAll(logoMark, title, sub, spacer, themeBtn, pill);
        return top;
    }

    private VBox buildSidebar(User user) {
        VBox side = new VBox(6);
        side.getStyleClass().add("sidebar");
        side.setPrefWidth(220);

        String[] items = (user instanceof Student)
                ? new String[]{"Dashboard", "Subjects & Topics", "Questions", "Flashcards", "Study", "Results", "Profile"}
                : new String[]{"Overview", "Student Accounts", "Reported Content", "App Information"};

        for (String item : items) {
            Button btn = new Button(item);
            btn.getStyleClass().add("nav-btn");
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setOnAction(e -> navigate(item));
            navButtons.put(item, btn);
            side.getChildren().add(btn);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Log out");
        logoutBtn.getStyleClass().addAll("logout-btn", "nav-logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> {
            SessionManager.clear();
            MainApp.showLogin();
        });

        side.getChildren().addAll(spacer, logoutBtn);
        return side;
    }

    public void navigate(String route) {
        this.currentPage = route;

        navButtons.forEach((k, btn) -> {
            btn.getStyleClass().remove("nav-btn-active");
            if (k.equals(route)) {
                btn.getStyleClass().add("nav-btn-active");
            }
        });

        Node view = switch (route) {
            case "Dashboard" -> new StudentDashboardView(this);
            case "Subjects & Topics" -> new SubjectsTopicsView(this);
            case "Questions" -> new QuestionsView(this);
            case "Flashcards" -> new FlashcardsView();
            case "Study" -> new StudyHubView(this);
            case "Results" -> new ResultsProgressView();
            case "Profile" -> new ProfileView();
            case "Overview" -> new AdminOverviewView();
            case "Student Accounts" -> new AdminStudentAccountsView();
            case "Reported Content" -> new AdminReportedContentView();
            case "App Information" -> new AdminAppInfoView();
            default -> new Label("Screen not found");
        };
        setContent(view);
    }

    public void navigateToQuestions(Subject subject, Topic topic) {
        this.currentPage = "Questions";

        navButtons.forEach((k, btn) -> {
            btn.getStyleClass().remove("nav-btn-active");
            if (k.equals("Questions")) {
                btn.getStyleClass().add("nav-btn-active");
            }
        });

        setContent(new QuestionsView(this, subject, topic));
    }

    public void setContent(Node view) {
        contentArea.getChildren().setAll(view);
    }
}