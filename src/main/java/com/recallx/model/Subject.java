package com.recallx.model;

public class Subject {
    private int subjectId;
    private int studentId;
    private String name;
    private String description;

    public Subject() {}
    public Subject(int subjectId, int studentId, String name, String description) {
        this.subjectId = subjectId;
        this.studentId = studentId;
        this.name = name;
        this.description = description;
    }

    public int getSubjectId() { return subjectId; }
    public void setSubjectId(int subjectId) { this.subjectId = subjectId; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    @Override public String toString() { return name; }
}
