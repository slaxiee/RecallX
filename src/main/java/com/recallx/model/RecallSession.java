package com.recallx.model;

import java.time.LocalDateTime;
import java.util.List;

public class RecallSession {
    private int sessionId;
    private int studentId;
    private LocalDateTime dateStarted;
    private int rememberedCount;
    private int reviewCount;
    private List<Question> questions;
    private int currentIndex = 0;

    public RecallSession(int studentId, List<Question> questions) {
        this.studentId = studentId;
        this.questions = questions;
        this.dateStarted = LocalDateTime.now();
    }

    public Question showQuestion() {
        if (questions == null || currentIndex >= questions.size()) return null;
        return questions.get(currentIndex);
    }

    public String revealAnswer() {
        Question q = showQuestion();
        return q != null ? q.getAnswer() : "";
    }

    public void markResult(boolean remembered) {
        Question q = showQuestion();
        if (q != null) {
            if (remembered) {
                rememberedCount++;
                q.setRecallStatus("Remembered");
            } else {
                reviewCount++;
                q.setRecallStatus("Needs Review");
            }
            currentIndex++;
        }
    }

    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }
    public int getStudentId() { return studentId; }
    public int getRememberedCount() { return rememberedCount; }
    public int getReviewCount() { return reviewCount; }
    public int getCurrentIndex() { return currentIndex; }
    public int getTotalQuestions() { return questions != null ? questions.size() : 0; }
}
