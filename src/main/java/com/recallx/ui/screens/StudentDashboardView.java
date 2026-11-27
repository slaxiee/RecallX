package com.recallx.ui.screens;

import com.recallx.dao.StudyDAO;
import com.recallx.model.Question;
import com.recallx.model.QuizResult;
import com.recallx.model.Student;
import com.recallx.model.Subject;
import com.recallx.ui.components.AppShell;
import com.recallx.util.SessionManager;
import com.recallx.util.ThemeManager;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class StudentDashboardView extends VBox {

    private static final String[] SUBJECT_ACCENTS = {
            "#4F46E5", "#0EA5E9", "#10B981", "#8B5CF6", "#F59E0B"
    };

    private record DashboardData(
            List<Subject> subjects,
            int totalQuestions,
            Map<Integer, List<Question>> questionsBySubject,
            List<QuizResult> results
    ) {}

    public StudentDashboardView(AppShell shell) {
        ThemeManager.bindToRoot(this);
        boolean dark = ThemeManager.isDarkMode();

        String textPrimary = dark ? "#F8FAFC" : "#0F172A";
        String textMuted = dark ? "#94A3B8" : "#64748B";
        String subRowBg = dark ? "#0F172A" : "#F8FAFC";
        String subRowBorder = dark ? "#1E293B" : "#E2E8F0";
        String pillBg = dark ? "#1E293B" : "#FFFFFF";
        String pillText = dark ? "#E2E8F0" : "#334155";

        setSpacing(22);
        setPadding(new Insets(6, 10, 28, 10));

        Student student = (Student) SessionManager.getCurrentUser();
        StudyDAO dao = new StudyDAO();

        // --- 1. TOP HEADER BAR ---
        HBox topHeader = new HBox(16);
        topHeader.setAlignment(Pos.CENTER_LEFT);

        VBox titleGroup = new VBox(4);
        Label title = new Label("Dashboard");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");
        Label sub = new Label("Welcome back, " + student.getFullName() + ". Track your active recall mastery.");
        sub.setStyle("-fx-font-size: 13.5px; -fx-text-fill: " + textMuted + ";");
        titleGroup.getChildren().addAll(title, sub);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button quickAddHeaderBtn = new Button("+ New Question");
        quickAddHeaderBtn.getStyleClass().add("btn-primary");
        quickAddHeaderBtn.setCursor(Cursor.HAND);
        quickAddHeaderBtn.setOnAction(e -> shell.setContent(new AddEditQuestionView(shell, null)));

        topHeader.getChildren().addAll(titleGroup, headerSpacer, quickAddHeaderBtn);

        // --- 2. KPI METRICS ROW (Immediate Placeholder Values) ---
        Label kpiSubVal = createKpiValueLabel("—", dark);
        Label kpiQnsVal = createKpiValueLabel("—", dark);
        Label kpiQuzVal = createKpiValueLabel("—", dark);
        Label kpiAvgVal = createKpiValueLabel("—", dark);

        HBox kpiRow = new HBox(16,
                makeKpiCard(kpiSubVal, "Subjects", "Active study decks", "SUB", "#EEF2FF", "#4F46E5", dark),
                makeKpiCard(kpiQnsVal, "Questions", "Total flashcard items", "QNS", "#F0F9FF", "#0284C7", dark),
                makeKpiCard(kpiQuzVal, "Quizzes taken", "Completed attempts", "QUZ", "#F5F3FF", "#7C3AED", dark),
                makeKpiCard(kpiAvgVal, "Latest quiz score", "Most recent result", "AVG", "#ECFDF5", "#059669", dark)
        );

        // --- 3. MIDDLE ROW: SUBJECT PROGRESS + FOCUS & QUICK ACTIONS ---
        VBox progressCard = new VBox(14);
        progressCard.getStyleClass().add("card");
        HBox.setHgrow(progressCard, Priority.ALWAYS);

        HBox progressHeader = new HBox(10);
        progressHeader.setAlignment(Pos.CENTER_LEFT);
        VBox progressTitleBox = new VBox(2);
        Label progressTitle = new Label("Study progress by subject");
        progressTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");
        Label progressSub = new Label("Completion based on questions marked as Remembered");
        progressSub.setStyle("-fx-font-size: 12px; -fx-text-fill: " + textMuted + ";");
        progressTitleBox.getChildren().addAll(progressTitle, progressSub);

        Region progSpacer = new Region();
        HBox.setHgrow(progSpacer, Priority.ALWAYS);

        Hyperlink openFlashcardsLink = new Hyperlink("Open flashcards →");
        openFlashcardsLink.setOnAction(e -> shell.navigate("Flashcards"));

        progressHeader.getChildren().addAll(progressTitleBox, progSpacer, openFlashcardsLink);

        Label loadingSubjectsLbl = new Label("Loading subject progress...");
        loadingSubjectsLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: " + textMuted + ";");
        progressCard.getChildren().addAll(progressHeader, loadingSubjectsLbl);

        // Right Column
        VBox rightColumn = new VBox(16);
        rightColumn.setPrefWidth(300);
        rightColumn.setMinWidth(280);

        VBox focusBanner = new VBox(10);
        focusBanner.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #0F172A, #1E1B4B, #3730A3);" +
                "-fx-background-radius: 16;" +
                "-fx-padding: 20 22 20 22;" +
                "-fx-effect: dropshadow(gaussian, rgba(30, 27, 75, 0.28), 18, 0, 0, 6);"
        );
        Label bannerBadge = new Label("DAILY RECALL");
        bannerBadge.setStyle(
                "-fx-background-color: rgba(255,255,255,0.14);" +
                "-fx-text-fill: #C7D2FE;" +
                "-fx-font-size: 10.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 10 4 10;" +
                "-fx-background-radius: 999;"
        );
        Label bannerTitle = new Label("Ready to test your memory?");
        bannerTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
        bannerTitle.setWrapText(true);

        Label bannerDesc = new Label("Review flagged concepts or start a timed self-quiz.");
        bannerDesc.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #CBD5E1;");
        bannerDesc.setWrapText(true);

        Button btnPractice = new Button("Practice recall →");
        btnPractice.setMaxWidth(Double.MAX_VALUE);
        btnPractice.setCursor(Cursor.HAND);
        btnPractice.setStyle(
                "-fx-background-color: #FFFFFF;" +
                "-fx-text-fill: #0F172A;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 13px;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 10 16 10 16;"
        );
        btnPractice.setOnAction(e -> shell.navigate("Study"));

        focusBanner.getChildren().addAll(bannerBadge, bannerTitle, bannerDesc, btnPractice);

        VBox quickCard = new VBox(10);
        quickCard.getStyleClass().add("card");
        Label quickTitle = new Label("Quick actions");
        quickTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");

        Button btnFlashcards = new Button("Review flashcards");
        btnFlashcards.getStyleClass().add("btn-secondary");
        btnFlashcards.setMaxWidth(Double.MAX_VALUE);
        btnFlashcards.setOnAction(e -> shell.navigate("Flashcards"));

        Button btnQuiz = new Button("Take a quiz");
        btnQuiz.getStyleClass().add("btn-secondary");
        btnQuiz.setMaxWidth(Double.MAX_VALUE);
        btnQuiz.setOnAction(e -> shell.navigate("Study"));

        Button btnAddQ = new Button("Add a question");
        btnAddQ.getStyleClass().add("btn-secondary");
        btnAddQ.setMaxWidth(Double.MAX_VALUE);
        btnAddQ.setOnAction(e -> shell.setContent(new AddEditQuestionView(shell, null)));

        quickCard.getChildren().addAll(quickTitle, btnFlashcards, btnQuiz, btnAddQ);
        rightColumn.getChildren().addAll(focusBanner, quickCard);

        // --- 4. BOTTOM ROW: RECENT QUIZ SCORES TABLE ---
        TableView<QuizResult> recentTable = new TableView<>();
        recentTable.setPrefHeight(220);
        recentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        VBox emptyPlaceholder = new VBox(6);
        emptyPlaceholder.setAlignment(Pos.CENTER);
        Label emptyTitle = new Label("No quiz scores recorded yet");
        emptyTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + pillText + ";");
        Label emptySub = new Label("Complete a quiz in the Study tab to track your performance over time.");
        emptySub.setStyle("-fx-font-size: 12.5px; -fx-text-fill: " + textMuted + ";");
        emptyPlaceholder.getChildren().addAll(emptyTitle, emptySub);
        recentTable.setPlaceholder(emptyPlaceholder);

        TableColumn<QuizResult, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDateSaved() != null
                        ? c.getValue().getDateSaved().format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
                        : "—"
        ));

        TableColumn<QuizResult, String> colSub = new TableColumn<>("Subject");
        colSub.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSubjectName()));

        TableColumn<QuizResult, String> colScore = new TableColumn<>("Score");
        colScore.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getScore() + " / " + c.getValue().getTotalItems()
        ));

        TableColumn<QuizResult, String> colPct = new TableColumn<>("Percentage");
        colPct.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPercentage() + "%"));
        colPct.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label pill = new Label(item);
                    double val = Double.parseDouble(item.replace("%", ""));
                    String bg = val >= 80 ? "#ECFDF5" : (val >= 60 ? "#FFFBEB" : "#FEF2F2");
                    String fg = val >= 80 ? "#047857" : (val >= 60 ? "#B45309" : "#B91C1C");
                    pill.setStyle(
                            "-fx-background-color: " + bg + ";" +
                            "-fx-text-fill: " + fg + ";" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 12px;" +
                            "-fx-padding: 3 10 3 10;" +
                            "-fx-background-radius: 999;"
                    );
                    setGraphic(pill);
                    setText(null);
                }
            }
        });

        recentTable.getColumns().addAll(colDate, colSub, colScore, colPct);

        HBox midRow = new HBox(16, progressCard, rightColumn);

        VBox tableCard = new VBox(12);
        tableCard.getStyleClass().add("card");
        VBox tableHeader = new VBox(2);
        Label tableTitle = new Label("Previous quiz scores");
        tableTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");
        Label tableSub = new Label("History of your self-quiz attempts across subjects");
        tableSub.setStyle("-fx-font-size: 12px; -fx-text-fill: " + textMuted + ";");
        tableHeader.getChildren().addAll(tableTitle, tableSub);
        tableCard.getChildren().addAll(tableHeader, recentTable);

        // Render UI skeleton immediately before querying Supabase
        getChildren().addAll(topHeader, kpiRow, midRow, tableCard);

        // --- 5. FETCH SUPABASE DATA OFF THE UI THREAD ---
        int studentId = student.getUserId();
        CompletableFuture.supplyAsync(() -> {
            try {
                List<Subject> subjects = dao.getSubjectsByStudent(studentId);
                List<Question> allQuestions = dao.getQuestions(studentId, null, null, "All", "All", null);
                List<QuizResult> results = dao.getQuizResultsByStudent(studentId);

                Map<Integer, List<Question>> bySubject = new LinkedHashMap<>();
                for (Subject s : subjects) {
                    bySubject.put(s.getSubjectId(), dao.getQuestions(studentId, s.getSubjectId(), null, "All", "All", null));
                }

                return new DashboardData(subjects, allQuestions.size(), bySubject, results);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }).thenAccept(data -> Platform.runLater(() -> {
            progressCard.getChildren().remove(loadingSubjectsLbl);

            String latestScore = data.results().isEmpty() ? "—" : data.results().get(0).getPercentage() + "%";
            kpiSubVal.setText(String.valueOf(data.subjects().size()));
            kpiQnsVal.setText(String.valueOf(data.totalQuestions()));
            kpiQuzVal.setText(String.valueOf(data.results().size()));
            kpiAvgVal.setText(latestScore);

            if (data.subjects().isEmpty()) {
                VBox noSubBox = new VBox(6);
                noSubBox.setAlignment(Pos.CENTER);
                noSubBox.setPadding(new Insets(24));
                noSubBox.setStyle("-fx-background-color: " + subRowBg + "; -fx-background-radius: 12; -fx-border-color: " + subRowBorder + "; -fx-border-radius: 12;");
                Label noSubTitle = new Label("No subjects added yet");
                noSubTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: " + pillText + ";");
                Label noSubHint = new Label("Create your first subject in Subjects & Topics to organize your questions.");
                noSubHint.setStyle("-fx-font-size: 12.5px; -fx-text-fill: " + textMuted + ";");
                noSubBox.getChildren().addAll(noSubTitle, noSubHint);
                progressCard.getChildren().add(noSubBox);
            } else {
                for (int i = 0; i < data.subjects().size(); i++) {
                    Subject s = data.subjects().get(i);
                    String accent = SUBJECT_ACCENTS[i % SUBJECT_ACCENTS.length];
                    List<Question> sq = data.questionsBySubject().getOrDefault(s.getSubjectId(), List.of());

                    long rem = sq.stream().filter(q -> "Remembered".equals(q.getRecallStatus())).count();
                    long rev = sq.stream().filter(q -> "Needs Review".equals(q.getRecallStatus())).count();
                    double ratio = sq.isEmpty() ? 0.0 : (double) rem / sq.size();
                    int pct = (int) Math.round(ratio * 100);

                    VBox subjectRow = new VBox(8);
                    subjectRow.setStyle(
                            "-fx-background-color: " + subRowBg + ";" +
                            "-fx-background-radius: 12;" +
                            "-fx-border-color: " + subRowBorder + " " + subRowBorder + " " + subRowBorder + " " + accent + ";" +
                            "-fx-border-width: 1 1 1 4;" +
                            "-fx-border-radius: 12;" +
                            "-fx-padding: 12 16 12 14;"
                    );

                    HBox topRow = new HBox(8);
                    topRow.setAlignment(Pos.CENTER_LEFT);
                    Label subName = new Label(s.getName());
                    subName.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + textPrimary + ";");

                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);

                    Label pctBadge = new Label(pct + "% mastered");
                    pctBadge.setStyle(
                            "-fx-background-color: " + pillBg + ";" +
                            "-fx-border-color: " + subRowBorder + ";" +
                            "-fx-border-radius: 999;" +
                            "-fx-background-radius: 999;" +
                            "-fx-padding: 2 10 2 10;" +
                            "-fx-font-size: 11.5px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: " + pillText + ";"
                    );
                    topRow.getChildren().addAll(subName, spacer, pctBadge);

                    ProgressBar pb = new ProgressBar(ratio);
                    pb.setMaxWidth(Double.MAX_VALUE);

                    HBox statsMeta = new HBox(12);
                    statsMeta.setAlignment(Pos.CENTER_LEFT);
                    Label remLbl = new Label("● " + rem + " remembered");
                    remLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #10B981;");
                    Label revLbl = new Label("● " + rev + " needs review");
                    revLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #F59E0B;");
                    Region metaSpacer = new Region();
                    HBox.setHgrow(metaSpacer, Priority.ALWAYS);
                    Label totalLbl = new Label(sq.size() + (sq.size() == 1 ? " question" : " questions"));
                    totalLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + textMuted + ";");

                    statsMeta.getChildren().addAll(remLbl, revLbl, metaSpacer, totalLbl);
                    subjectRow.getChildren().addAll(topRow, pb, statsMeta);
                    progressCard.getChildren().add(subjectRow);
                }
            }

            recentTable.getItems().setAll(data.results());
        })).exceptionally(ex -> {
            Platform.runLater(() -> {
                progressCard.getChildren().remove(loadingSubjectsLbl);
                Label err = new Label("Error loading dashboard: " + ex.getCause().getMessage());
                err.getStyleClass().add("alert-error");
                progressCard.getChildren().add(err);
            });
            return null;
        });
    }

    private Label createKpiValueLabel(String initialValue, boolean dark) {
        Label v = new Label(initialValue);
        v.getStyleClass().add("kpi-number");
        v.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: " + (dark ? "#F8FAFC" : "#0F172A") + ";");
        return v;
    }

    private VBox makeKpiCard(Label valueLabel, String label, String subCaption, String badgeCode, String badgeBg, String badgeFg, boolean dark) {
        VBox box = new VBox(8);
        box.getStyleClass().add("card");
        HBox.setHgrow(box, Priority.ALWAYS);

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