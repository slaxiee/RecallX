package com.recallx.model;

public class QuizAnswer {
    private int answerId;
    private int quizId;
    private Question question;
    private String submittedAnswer;
    private boolean isCorrect;

    public QuizAnswer(Question question, String submittedAnswer) {
        this.question = question;
        this.submittedAnswer = submittedAnswer != null ? submittedAnswer : "";
        checkAnswer();
    }

    public boolean checkAnswer() {
        if (question == null || question.getAnswer() == null) {
            this.isCorrect = false;
            return false;
        }
        String expected = question.getAnswer().trim().replaceAll("\\s+", " ");
        String actual = this.submittedAnswer.trim().replaceAll("\\s+", " ");
        this.isCorrect = !actual.isEmpty() && expected.equalsIgnoreCase(actual);
        return this.isCorrect;
    }

    public int getAnswerId() { return answerId; }
    public void setAnswerId(int answerId) { this.answerId = answerId; }
    public int getQuizId() { return quizId; }
    public void setQuizId(int quizId) { this.quizId = quizId; }
    public Question getQuestion() { return question; }
    public String getSubmittedAnswer() { return submittedAnswer; }
    public void setSubmittedAnswer(String submittedAnswer) {
        this.submittedAnswer = submittedAnswer;
        checkAnswer();
    }
    public boolean isCorrect() { return isCorrect; }
    public void setCorrect(boolean correct) { isCorrect = correct; }
}
