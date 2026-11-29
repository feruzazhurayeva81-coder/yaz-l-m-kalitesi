package org.example;

import java.sql.Timestamp;

/**
 * Bir ogrencinin sinav sonucunu, 100 uzerinden puanini ve ogretmen not/aciklamasini tutan model sinifi.
 */
public class QuizResult {
    private final int id;
    private final String studentNumber;
    private final String studentName;
    private final String language;
    private final String department;
    private final int grade;
    private final String course;
    private final int score;
    private final int totalQuestions;
    private final double percentageScore;
    private final Double teacherGrade;
    private final String teacherNote;
    private final Timestamp createdAt;

    public QuizResult(int id, String studentNumber, String studentName, String language, String department,
                      int grade, String course, int score, int totalQuestions,
                      double percentageScore, Double teacherGrade, String teacherNote, Timestamp createdAt) {
        this.id = id;
        this.studentNumber = studentNumber;
        this.studentName = studentName;
        this.language = language;
        this.department = department;
        this.grade = grade;
        this.course = course;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.percentageScore = percentageScore;
        this.teacherGrade = teacherGrade;
        this.teacherNote = teacherNote;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getStudentNumber() { return studentNumber; }
    public String getStudentName() { return studentName; }
    public String getLanguage() { return language; }
    public String getDepartment() { return department; }
    public int getGrade() { return grade; }
    public String getCourse() { return course; }
    public int getScore() { return score; }
    public int getTotalQuestions() { return totalQuestions; }
    public double getPercentageScore() { return percentageScore; }
    public Double getTeacherGrade() { return teacherGrade; }
    public String getTeacherNote() { return teacherNote; }
    public Timestamp getCreatedAt() { return createdAt; }
}
