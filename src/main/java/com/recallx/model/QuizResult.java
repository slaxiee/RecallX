package com.recallx.model;

import java.time.LocalDateTime;

public class QuizResult {
    private int resultId;
    private int quizId;
    private String subjectName;
    private int score;
    private int totalItems;
    private int percentage;
    private LocalDateTime dateSaved;

    public QuizResult() {}

    public QuizResult(int quizId, int score, int totalItems) {
        this.quizId = quizId;
        this.score = score;
        this.totalItems = totalItems;
        this.percentage = totalItems > 0 ? (int) Math.round(((double) score / totalItems) * 100.0) : 0;
        this.dateSaved = LocalDateTime.now();
    }

    public String getSummary() { return score + " / " + totalItems + " (" + percentage + "%)"; }
    public int getResultId() { return resultId; }
    public void setResultId(int resultId) { this.resultId = resultId; }
    public int getQuizId() { return quizId; }
    public void setQuizId(int quizId) { this.quizId = quizId; }
    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public int getTotalItems() { return totalItems; }
    public void setTotalItems(int totalItems) { this.totalItems = totalItems; }
    public int getPercentage() { return percentage; }
    public void setPercentage(int percentage) { this.percentage = percentage; }
    public LocalDateTime getDateSaved() { return dateSaved; }
    public void setDateSaved(LocalDateTime dateSaved) { this.dateSaved = dateSaved; }
}
