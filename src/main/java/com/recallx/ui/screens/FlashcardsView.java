package com.recallx.ui.screens;

import com.recallx.dao.StudyDAO;
import com.recallx.model.Question;
import com.recallx.model.Student;
import com.recallx.util.SessionManager;
import com.recallx.util.ThemeManager;
import javafx.animation.Interpolator;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class FlashcardsView extends VBox {
    private List<Question> cards;
    private int idx = 0;
    private boolean showingAnswer = false;
    private boolean isFlipping = false;
    private boolean isLoading = true;

    private final VBox cardBox = new VBox(20);
    private final Label sideTag = new Label("LOADING");
    private final Label cardText = new Label("Loading your flashcards...");
    private final Label flipHint = new Label("Click card to flip");
    private final Label counterLabel = new Label("Card 0 of 0");
    private final Button prevBtn = new Button("← Previous");
    private final Button flipBtn = new Button("Show answer");
    private final Button nextBtn = new Button("Next →");

    public FlashcardsView() {
        ThemeManager.bindToRoot(this);
        setSpacing(22);
        setPadding(new Insets(8, 12, 24, 12));

        StudyDAO dao = new StudyDAO();
        Student student = (Student) SessionManager.getCurrentUser();

        // Header
        VBox headerBox = new VBox(4);
        Label title = new Label("Flashcards");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Click the card or press Show answer to reveal the back.");
        subtitle.getStyleClass().add("page-subtitle");
        headerBox.getChildren().addAll(title, subtitle);

        // Flashcard Surface
        cardBox.setAlignment(Pos.CENTER);
        cardBox.setPrefHeight(310);
        cardBox.setMaxWidth(760);
        cardBox.setPadding(new Insets(28, 40, 24, 40));

        cardText.setWrapText(true);
        cardText.setTextAlignment(TextAlignment.CENTER);
        cardText.setAlignment(Pos.CENTER);

        flipHint.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");

        Region topSpacer = new Region();
        Region bottomSpacer = new Region();
        VBox.setVgrow(topSpacer, Priority.ALWAYS);
        VBox.setVgrow(bottomSpacer, Priority.ALWAYS);

        cardBox.getChildren().addAll(sideTag, topSpacer, cardText, bottomSpacer, flipHint);
        cardBox.setOnMouseClicked(e -> flipCard());

        // Controls
        prevBtn.getStyleClass().add("btn-secondary");
        flipBtn.getStyleClass().add("btn-primary");
        nextBtn.getStyleClass().add("btn-secondary");

        flipBtn.setOnAction(e -> flipCard());

        prevBtn.setOnAction(e -> {
            if (!isFlipping && cards != null && idx > 0) {
                idx--;
                showingAnswer = false;
                renderCard();
            }
        });

        nextBtn.setOnAction(e -> {
            if (!isFlipping && cards != null && idx < cards.size() - 1) {
                idx++;
                showingAnswer = false;
                renderCard();
            }
        });

        // Render initial loading state immediately
        renderCard();

        HBox cardWrapper = new HBox(cardBox);
        cardWrapper.setAlignment(Pos.CENTER);
        HBox.setHgrow(cardBox, Priority.ALWAYS);

        HBox controls = new HBox(12, prevBtn, flipBtn, nextBtn);
        controls.setAlignment(Pos.CENTER);

        counterLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #64748B;");
        HBox countRow = new HBox(counterLabel);
        countRow.setAlignment(Pos.CENTER);

        getChildren().addAll(headerBox, cardWrapper, controls, countRow);

        // Fetch questions asynchronously off the UI thread
        int studentId = student.getUserId();
        CompletableFuture.supplyAsync(() -> {
            try {
                return dao.getQuestions(studentId, null, null, "All", "All", null);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }).thenAccept(fetchedCards -> Platform.runLater(() -> {
            this.cards = fetchedCards;
            this.isLoading = false;
            renderCard();
        })).exceptionally(ex -> {
            Platform.runLater(() -> {
                this.isLoading = false;
                sideTag.setText("ERROR");
                cardText.setText("Error: " + ex.getCause().getMessage());
                flipHint.setVisible(false);
            });
            return null;
        });
    }

    private void flipCard() {
        if (isLoading || cards == null || cards.isEmpty() || isFlipping) {
            return;
        }

        isFlipping = true;

        ScaleTransition flipOut = new ScaleTransition(Duration.millis(140), cardBox);
        flipOut.setFromX(1.0);
        flipOut.setToX(0.0);
        flipOut.setFromY(1.0);
        flipOut.setToY(1.03);
        flipOut.setInterpolator(Interpolator.EASE_IN);

        ScaleTransition flipIn = new ScaleTransition(Duration.millis(140), cardBox);
        flipIn.setFromX(0.0);
        flipIn.setToX(1.0);
        flipIn.setFromY(1.03);
        flipIn.setToY(1.0);
        flipIn.setInterpolator(Interpolator.EASE_OUT);

        flipOut.setOnFinished(e -> {
            showingAnswer = !showingAnswer;
            renderCard();
            flipIn.play();
        });

        flipIn.setOnFinished(e -> isFlipping = false);

        flipOut.play();
    }

    private void renderCard() {
        boolean dark = ThemeManager.isDarkMode();
        boolean hasCards = !isLoading && cards != null && !cards.isEmpty();

        String questionCardStyle = dark
                ? "-fx-background-color: #111827; -fx-background-radius: 20; -fx-border-color: #334155; -fx-border-width: 1.5; -fx-border-radius: 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 22, 0, 0, 8);"
                : "-fx-background-color: #FFFFFF; -fx-background-radius: 20; -fx-border-color: #CBD5E1; -fx-border-width: 1.5; -fx-border-radius: 20; -fx-effect: dropshadow(gaussian, rgba(15,23,42,0.07), 22, 0, 0, 8);";

        String answerCardStyle = dark
                ? "-fx-background-color: #1E1B4B; -fx-background-radius: 20; -fx-border-color: #6366F1; -fx-border-width: 1.5; -fx-border-radius: 20; -fx-effect: dropshadow(gaussian, rgba(99,102,241,0.25), 24, 0, 0, 8);"
                : "-fx-background-color: #EEF2FF; -fx-background-radius: 20; -fx-border-color: #4F46E5; -fx-border-width: 1.5; -fx-border-radius: 20; -fx-effect: dropshadow(gaussian, rgba(79,70,229,0.16), 24, 0, 0, 8);";

        String questionTagStyle = dark
                ? "-fx-background-color: #1E293B; -fx-text-fill: #CBD5E1; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 5 14 5 14; -fx-background-radius: 999;"
                : "-fx-background-color: #F1F5F9; -fx-text-fill: #475569; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 5 14 5 14; -fx-background-radius: 999;";

        String answerTagStyle =
                "-fx-background-color: #4F46E5; -fx-text-fill: #FFFFFF; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 5 14 5 14; -fx-background-radius: 999;";

        String mainTextColor = dark ? "#F8FAFC" : "#0F172A";
        cardText.setStyle("-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + mainTextColor + ";");

        cardBox.setCursor(hasCards ? Cursor.HAND : Cursor.DEFAULT);
        flipHint.setVisible(hasCards);
        flipBtn.setDisable(!hasCards);
        prevBtn.setDisable(!hasCards || idx == 0);
        nextBtn.setDisable(!hasCards || idx >= cards.size() - 1);

        if (isLoading) {
            sideTag.setText("LOADING");
            sideTag.setStyle(questionTagStyle);
            cardBox.setStyle(questionCardStyle);
            cardText.setText("Loading your flashcards...");
            counterLabel.setText("Loading...");
            return;
        }

        if (!hasCards) {
            sideTag.setText("EMPTY DECK");
            sideTag.setStyle(questionTagStyle);
            cardBox.setStyle(questionCardStyle);
            cardText.setText("No questions found. Add questions first!");
            counterLabel.setText("Card 0 of 0");
            return;
        }

        Question q = cards.get(idx);
        if (showingAnswer) {
            sideTag.setText("ANSWER");
            sideTag.setStyle(answerTagStyle);
            cardBox.setStyle(answerCardStyle);
            cardText.setText(q.getAnswer());
            flipBtn.setText("Show question");
        } else {
            sideTag.setText("QUESTION");
            sideTag.setStyle(questionTagStyle);
            cardBox.setStyle(questionCardStyle);
            cardText.setText(q.getQuestionText());
            flipBtn.setText("Show answer");
        }

        counterLabel.setText("Card " + (idx + 1) + " of " + cards.size());
    }
}