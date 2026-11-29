package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * {@code questions} tablosu uzerinde soru filtreleme ve uygulama icinden CRUD
 * islemlerini gerceklestiren veri erisim sinifi.
 */
public class QuizRepository {

    public List<Question> findQuestions(String language, String department, int grade, String course) {
        List<Question> list = new ArrayList<>();
        boolean filterByCourse = course != null
                && !course.isBlank()
                && !course.equalsIgnoreCase("ALL")
                && !course.equalsIgnoreCase("TÜMÜ");

        String sql = filterByCourse
                ? "SELECT id, language, department, grade, course, question_text, option_a, option_b, option_c, option_d, correct_option "
                + "FROM questions WHERE language = ? AND department = ? AND grade = ? AND course = ?"
                : "SELECT id, language, department, grade, course, question_text, option_a, option_b, option_c, option_d, correct_option "
                + "FROM questions WHERE language = ? AND department = ? AND grade = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, language);
            ps.setString(2, department);
            ps.setInt(3, grade);
            if (filterByCourse) {
                ps.setString(4, course);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Sorular çekilirken hata oluştu: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Question> findAllQuestions() {
        List<Question> list = new ArrayList<>();
        String sql = "SELECT id, language, department, grade, course, question_text, option_a, option_b, option_c, option_d, correct_option "
                + "FROM questions ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Tüm sorular listelenirken hata oluştu: " + e.getMessage(), e);
        }
        return list;
    }

    public void addQuestion(Question question) throws SQLException {
        String sql = "INSERT INTO questions "
                + "(language, department, grade, course, question_text, option_a, option_b, option_c, option_d, correct_option) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindQuestionParams(ps, question);
            ps.executeUpdate();
        }
    }

    public void updateQuestion(Question question) throws SQLException {
        String sql = "UPDATE questions "
                + "SET language = ?, department = ?, grade = ?, course = ?, "
                + "question_text = ?, option_a = ?, option_b = ?, option_c = ?, option_d = ?, correct_option = ? "
                + "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindQuestionParams(ps, question);
            ps.setInt(11, question.getId());
            ps.executeUpdate();
        }
    }

    public void deleteQuestion(int questionId) throws SQLException {
        String sql = "DELETE FROM questions WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            ps.executeUpdate();
        }
    }

    private void bindQuestionParams(PreparedStatement ps, Question question) throws SQLException {
        ps.setString(1, question.getLanguage());
        ps.setString(2, question.getDepartment());
        ps.setInt(3, question.getGrade());
        ps.setString(4, question.getCourse());
        ps.setString(5, question.getQuestionText());
        ps.setString(6, question.getOptionA());
        ps.setString(7, question.getOptionB());
        ps.setString(8, question.getOptionC());
        ps.setString(9, question.getOptionD());
        ps.setString(10, question.getCorrectAnswer().trim().toUpperCase());
    }

    private Question mapRow(ResultSet rs) throws SQLException {
        return new Question(
                rs.getInt("id"),
                rs.getString("language"),
                rs.getString("department"),
                rs.getInt("grade"),
                rs.getString("course"),
                rs.getString("question_text"),
                rs.getString("option_a"),
                rs.getString("option_b"),
                rs.getString("option_c"),
                rs.getString("option_d"),
                rs.getString("correct_option")
        );
    }
}
