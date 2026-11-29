package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Soru filtreleme, karistirma, cevap dogrulama ve 100 uzerinden puanlama servis sinifi.
 */
public class QuizService {

    private static final Set<String> VALID_OPTIONS = Set.of("A", "B", "C", "D");
    private final QuizRepository repository;

    public QuizService(QuizRepository repository) {
        this.repository = repository;
    }

    public List<Question> getQuizQuestions(String language, String department, int grade, String course, boolean shuffle) {
        if (language == null || (!language.equals("TR") && !language.equals("EN"))) {
            throw new IllegalArgumentException("Dil 'TR' veya 'EN' olmalıdır.");
        }
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Bölüm seçilmelidir.");
        }
        if (grade < 1 || grade > 4) {
            throw new IllegalArgumentException("Sınıf 1 ile 4 arasında olmalıdır.");
        }

        List<Question> fetched = repository.findQuestions(language, department, grade, course);
        List<Question> questions = new ArrayList<>(fetched != null ? fetched : List.of());
        if (shuffle) {
            Collections.shuffle(questions);
        }
        return questions;
    }

    public void validateAnswer(String answer) {
        if (answer == null || answer.isBlank()) {
            throw new InvalidAnswerException("Cevap boş veya null olamaz.");
        }
        String normalized = answer.trim().toUpperCase();
        if (!VALID_OPTIONS.contains(normalized)) {
            throw new InvalidAnswerException("Geçersiz seçenek: '" + answer + "'. Yalnızca A, B, C veya D kabul edilir.");
        }
    }

    public int calculateScore(List<Question> questions, List<String> userAnswers) {
        if (questions == null) {
            throw new InvalidAnswerException("Soru listesi null olamaz.");
        }
        if (userAnswers == null) {
            throw new InvalidAnswerException("Cevap listesi null olamaz.");
        }

        int score = 0;
        int limit = Math.min(questions.size(), userAnswers.size());
        for (int i = 0; i < limit; i++) {
            String given = userAnswers.get(i);
            validateAnswer(given);

            String correct = questions.get(i).getCorrectAnswer();
            if (correct != null && correct.trim().equalsIgnoreCase(given.trim())) {
                score++;
            }
        }
        return score;
    }

    public double calculatePercentageScore(List<Question> questions, List<String> userAnswers) {
        if (questions == null) {
            throw new InvalidAnswerException("Soru listesi null olamaz.");
        }
        if (userAnswers == null) {
            throw new InvalidAnswerException("Cevap listesi null olamaz.");
        }
        if (questions.isEmpty()) {
            return 0.0;
        }
        int correctCount = calculateScore(questions, userAnswers);
        return calculatePercentageScore(correctCount, questions.size());
    }

    public double calculatePercentageScore(int correctCount, int totalQuestions) {
        if (totalQuestions < 0 || correctCount < 0) {
            throw new IllegalArgumentException("Doğru sayısı ve toplam soru sayısı negatif olamaz.");
        }
        if (totalQuestions == 0) {
            return 0.0;
        }
        if (correctCount > totalQuestions) {
            throw new IllegalArgumentException("Doğru sayısı toplam soru sayısından büyük olamaz.");
        }
        return Math.round((correctCount * 10000.0) / totalQuestions) / 100.0;
    }
}
