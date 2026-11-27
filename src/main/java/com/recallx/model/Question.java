package com.recallx.model;

public class Question {
    private int questionId;
    private int topicId;
    private String topicTitle;
    private String subjectName;
    private String questionText;
    private String answer;
    private String difficulty;
    private String recallStatus;

    public Question() {}
    public Question(int questionId, int topicId, String questionText, String answer, String difficulty, String recallStatus) {
        this.questionId = questionId;
        this.topicId = topicId;
        this.questionText = questionText;
        this.answer = answer;
        this.difficulty = difficulty;
        this.recallStatus = recallStatus;
    }

    public int getQuestionId() { return questionId; }
    public void setQuestionId(int questionId) { this.questionId = questionId; }
    public int getTopicId() { return topicId; }
    public void setTopicId(int topicId) { this.topicId = topicId; }
    public String getTopicTitle() { return topicTitle; }
    public void setTopicTitle(String topicTitle) { this.topicTitle = topicTitle; }
    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public String getRecallStatus() { return recallStatus; }
    public void setRecallStatus(String recallStatus) { this.recallStatus = recallStatus; }
}
