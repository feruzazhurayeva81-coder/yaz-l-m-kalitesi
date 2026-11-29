package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * {@code quiz_results} tablosu uzerinde sinav sonuclari ve ogretmen not/aciklama
 * islemlerini gerceklestiren veri erisim sinifi.
 */
public class QuizResultRepository {

    public void saveResult(
            String studentNumber,
            String studentName,
            String language,
            String department,
            int grade,
            String course,
            int score,
            int totalQuestions,
            double percentageScore
    ) throws SQLException {
        String sql = "INSERT INTO quiz_results "
                + "(student_number, student_name, language, department, grade, course, score, total_questions, percentage_score) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentNumber);
            ps.setString(2, studentName);
            ps.setString(3, language);
            ps.setString(4, department);
            ps.setInt(5, grade);
            ps.setString(6, course);
            ps.setInt(7, score);
            ps.setInt(8, totalQuestions);
            ps.setDouble(9, percentageScore);
            ps.executeUpdate();
        }
    }

    /**
     * Ogretmen veya admin tarafindan mevcut bir sonuc kaydina not ve aciklama ekler/gunceller.
     *
     * @param resultId     sonuc kayit kimligi
     * @param teacherGrade ogretmenin verdigi not (0-100, bos birakilabilir)
     * @param teacherNote  ogretmen aciklama/geri bildirim notu
     * @throws SQLException veritabani hatasi olusursa
     */
    public void updateTeacherGradeAndNote(int resultId, Double teacherGrade, String teacherNote) throws SQLException {
        String sql = "UPDATE quiz_results SET teacher_grade = ?, teacher_note = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (teacherGrade == null) {
                ps.setNull(1, Types.DECIMAL);
            } else {
                ps.setDouble(1, teacherGrade);
            }
            ps.setString(2, teacherNote != null ? teacherNote.trim() : "");
            ps.setInt(3, resultId);
            ps.executeUpdate();
        }
    }

    /**
     * Ogretmen veya adminin sinav disinda dogrudan ogrenciye yeni not/aciklama kaydi eklemesini saglar.
     *
     * @param studentNumber 10 haneli ogrenci numarasi
     * @param studentName   ogrenci ad soyad
     * @param course        ders adi
     * @param teacherGrade  verilen not (0-100)
     * @param teacherNote   aciklama/not metni
     * @throws SQLException veritabani hatasi olusursa
     */
    public void addManualGrade(String studentNumber, String studentName, String course,
                               double teacherGrade, String teacherNote) throws SQLException {
        String sql = "INSERT INTO quiz_results "
                + "(student_number, student_name, language, department, grade, course, score, total_questions, percentage_score, teacher_grade, teacher_note) "
                + "VALUES (?, ?, 'TR', 'Genel', 1, ?, 0, 0, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentNumber.trim());
            ps.setString(2, studentName.trim());
            ps.setString(3, course.trim());
            ps.setDouble(4, teacherGrade);
            ps.setDouble(5, teacherGrade);
            ps.setString(6, teacherNote != null ? teacherNote.trim() : "");
            ps.executeUpdate();
        }
    }

    public List<QuizResult> findAllResults() throws SQLException {
        List<QuizResult> results = new ArrayList<>();
        String sql = "SELECT id, student_number, student_name, language, department, grade, course, "
                + "score, total_questions, percentage_score, teacher_grade, teacher_note, created_at "
                + "FROM quiz_results ORDER BY created_at DESC, id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(mapRow(rs));
            }
        }
        return results;
    }

    public List<QuizResult> findResultsByStudentNumber(String studentNumber) throws SQLException {
        List<QuizResult> results = new ArrayList<>();
        String sql = "SELECT id, student_number, student_name, language, department, grade, course, "
                + "score, total_questions, percentage_score, teacher_grade, teacher_note, created_at "
                + "FROM quiz_results WHERE student_number = ? ORDER BY created_at DESC, id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    public List<QuizResult> searchResults(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return findAllResults();
        }
        List<QuizResult> results = new ArrayList<>();
        String sql = "SELECT id, student_number, student_name, language, department, grade, course, "
                + "score, total_questions, percentage_score, teacher_grade, teacher_note, created_at "
                + "FROM quiz_results WHERE student_number LIKE ? OR LOWER(student_name) LIKE LOWER(?) "
                + "ORDER BY created_at DESC, id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword.trim() + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    private QuizResult mapRow(ResultSet rs) throws SQLException {
        Object tgObj = rs.getObject("teacher_grade");
        Double teacherGrade = tgObj != null ? rs.getDouble("teacher_grade") : null;
        return new QuizResult(
                rs.getInt("id"),
                rs.getString("student_number"),
                rs.getString("student_name"),
                rs.getString("language"),
                rs.getString("department"),
                rs.getInt("grade"),
                rs.getString("course"),
                rs.getInt("score"),
                rs.getInt("total_questions"),
                rs.getDouble("percentage_score"),
                teacherGrade,
                rs.getString("teacher_note"),
                rs.getTimestamp("created_at")
        );
    }
}
