package com.recallx.model;

public class Student extends User {
    private String course;
    public Student() {}
    public Student(int userId, String fullName, String email, String password, String accountStatus, String course) {
        super(userId, fullName, email, password, accountStatus);
        this.course = course;
    }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
}
