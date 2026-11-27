package com.recallx.ui.screens;

import com.recallx.dao.AdminDAO;
import com.recallx.util.AlertUtil;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.Map;

public class AdminOverviewView extends VBox {
    public AdminOverviewView() {
        setSpacing(16);
        AdminDAO dao = new AdminDAO();

        Label title = new Label("Activity Overview");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Summary figures for the whole application (read-only).");
        sub.getStyleClass().add("page-subtitle");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(14);

        try {
            Map<String, Object> s = dao.getActivitySummary();
            grid.add(kpi(s.get("registeredStudents").toString(), "Registered students"), 0, 0);
            grid.add(kpi(s.get("activeStudents").toString(), "Active students"), 1, 0);
            grid.add(kpi(s.get("questionsCreated").toString(), "Questions created"), 2, 0);
            grid.add(kpi(s.get("quizzesTaken").toString(), "Quizzes taken"), 0, 1);
            grid.add(kpi(s.get("avgScore") + "%", "Average quiz score"), 1, 1);
            grid.add(kpi(s.get("newRegistrations").toString(), "New registrations (30d)"), 2, 1);
            grid.add(kpi(s.get("pendingReports").toString(), "Pending reports"), 0, 2);
        } catch (Exception ex) {
            AlertUtil.error("Error", ex.getMessage());
        }

        VBox privacyNote = new VBox(new Label("Totals only. Students' private subjects and non-reported questions are never shown here."));
        privacyNote.getStyleClass().add("card");

        getChildren().addAll(title, sub, grid, privacyNote);
    }

    private VBox kpi(String val, String lbl) {
        VBox box = new VBox(4);
        box.getStyleClass().add("card");
        box.setPrefWidth(230);
        Label v = new Label(val);
        v.getStyleClass().add("kpi-number");
        Label l = new Label(lbl);
        l.getStyleClass().add("kpi-label");
        box.getChildren().addAll(v, l);
        return box;
    }
}
