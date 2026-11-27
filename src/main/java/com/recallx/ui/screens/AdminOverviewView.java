package com.recallx.ui.screens;

import com.recallx.dao.AdminDAO;
import com.recallx.util.AlertUtil;
import com.recallx.util.ThemeManager;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class AdminOverviewView extends VBox {
    public AdminOverviewView() {
        ThemeManager.bindToRoot(this);
        boolean dark = ThemeManager.isDarkMode();

        String textMuted = dark ? "#94A3B8" : "#64748B";
        String bannerBg = dark ? "#0F172A" : "#EEF2FF";
        String bannerBorder = dark ? "#1E293B" : "#C7D2FE";
        String bannerText = dark ? "#CBD5E1" : "#3730A3";

        setSpacing(20);
        setPadding(new Insets(6, 10, 28, 10));

        AdminDAO dao = new AdminDAO();

        // --- HEADER ---
        VBox headerBox = new VBox(4);
        Label title = new Label("Activity Overview");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Summary figures for the whole application (read-only).");
        sub.getStyleClass().add("page-subtitle");
        headerBox.getChildren().addAll(title, sub);

        // --- KPI GRID ---
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);

        for (int c = 0; c < 3; c++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(33.33);
            col.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(col);
        }

        Label regStudentsVal = createKpiValueLabel("—", dark);
        Label activeStudentsVal = createKpiValueLabel("—", dark);
        Label questionsVal = createKpiValueLabel("—", dark);
        Label quizzesVal = createKpiValueLabel("—", dark);
        Label avgScoreVal = createKpiValueLabel("—", dark);
        Label newRegVal = createKpiValueLabel("—", dark);
        Label pendingReportsVal = createKpiValueLabel("—", dark);

        grid.add(makeKpiCard(regStudentsVal, "Registered students", "Total student accounts", "USR", "#EEF2FF", "#4F46E5", dark), 0, 0);
        grid.add(makeKpiCard(activeStudentsVal, "Active students", "Enabled accounts", "ACT", "#ECFDF5", "#059669", dark), 1, 0);
        grid.add(makeKpiCard(questionsVal, "Questions created", "Across all student decks", "QNS", "#F0F9FF", "#0284C7", dark), 2, 0);
        grid.add(makeKpiCard(quizzesVal, "Quizzes taken", "Completed self-quizzes", "QUZ", "#F5F3FF", "#7C3AED", dark), 0, 1);
        grid.add(makeKpiCard(avgScoreVal, "Average quiz score", "Platform-wide mean", "AVG", "#ECFDF5", "#047857", dark), 1, 1);
        grid.add(makeKpiCard(newRegVal, "New registrations (30d)", "Joined in last 30 days", "NEW", "#EEF2FF", "#4338CA", dark), 2, 1);
        grid.add(makeKpiCard(pendingReportsVal, "Pending reports", "Awaiting admin review", "RPT", "#FFFBEB", "#D97706", dark), 0, 2);

        // --- PRIVACY NOTICE BANNER ---
        HBox privacyNote = new HBox(10);
        privacyNote.setAlignment(Pos.CENTER_LEFT);
        privacyNote.setStyle(
                "-fx-background-color: " + bannerBg + ";" +
                "-fx-border-color: " + bannerBorder + ";" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 12;" +
                "-fx-background-radius: 12;" +
                "-fx-padding: 14 18 14 18;"
        );

        Label lockBadge = new Label("PRIVACY");
        lockBadge.setStyle(
                "-fx-background-color: #4F46E5;" +
                "-fx-text-fill: #FFFFFF;" +
                "-fx-font-size: 10.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 3 8 3 8;" +
                "-fx-background-radius: 6;"
        );

        Label privacyText = new Label("Totals only. Students' private subjects and non-reported questions are never shown here.");
        privacyText.setWrapText(true);
        privacyText.setStyle("-fx-font-size: 13px; -fx-text-fill: " + bannerText + ";");
        privacyNote.getChildren().addAll(lockBadge, privacyText);

        getChildren().addAll(headerBox, grid, privacyNote);

        // --- ASYNC METRICS FETCH ---
        CompletableFuture.supplyAsync(() -> {
            try {
                return dao.getActivitySummary();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }).thenAccept(s -> Platform.runLater(() -> {
            regStudentsVal.setText(String.valueOf(s.getOrDefault("registeredStudents", 0)));
            activeStudentsVal.setText(String.valueOf(s.getOrDefault("activeStudents", 0)));
            questionsVal.setText(String.valueOf(s.getOrDefault("questionsCreated", 0)));
            quizzesVal.setText(String.valueOf(s.getOrDefault("quizzesTaken", 0)));
            avgScoreVal.setText(s.getOrDefault("avgScore", 0) + "%");
            newRegVal.setText(String.valueOf(s.getOrDefault("newRegistrations", 0)));
            pendingReportsVal.setText(String.valueOf(s.getOrDefault("pendingReports", 0)));
        })).exceptionally(ex -> {
            Platform.runLater(() -> AlertUtil.error("Error", ex.getCause().getMessage()));
            return null;
        });
    }

    private Label createKpiValueLabel(String initialValue, boolean dark) {
        Label v = new Label(initialValue);
        v.getStyleClass().add("kpi-number");
        v.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + (dark ? "#F8FAFC" : "#0F172A") + ";");
        return v;
    }

    private VBox makeKpiCard(Label valueLabel, String label, String subCaption, String badgeCode, String badgeBg, String badgeFg, boolean dark) {
        VBox box = new VBox(8);
        box.getStyleClass().add("card");
        box.setMaxWidth(Double.MAX_VALUE);

        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label l = new Label(label);
        l.getStyleClass().add("kpi-label");
        l.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + (dark ? "#94A3B8" : "#64748B") + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label badge = new Label(badgeCode);
        badge.setStyle(
                "-fx-background-color: " + badgeBg + ";" +
                "-fx-text-fill: " + badgeFg + ";" +
                "-fx-font-size: 10.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 3 8 3 8;" +
                "-fx-background-radius: 6;"
        );
        topRow.getChildren().addAll(l, spacer, badge);

        Label cap = new Label(subCaption);
        cap.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #94A3B8;");

        box.getChildren().addAll(topRow, valueLabel, cap);
        return box;
    }
}