package com.recallx.model;

public class Topic {
    private int topicId;
    private int subjectId;
    private String title;
    private int questionCount;

    public Topic() {}
    public Topic(int topicId, int subjectId, String title) {
        this.topicId = topicId;
        this.subjectId = subjectId;
        this.title = title;
    }

    public int getTopicId() { return topicId; }
    public void setTopicId(int topicId) { this.topicId = topicId; }
    public int getSubjectId() { return subjectId; }
    public void setSubjectId(int subjectId) { this.subjectId = subjectId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getQuestionCount() { return questionCount; }
    public void setQuestionCount(int questionCount) { this.questionCount = questionCount; }
    @Override public String toString() { return title; }
}
