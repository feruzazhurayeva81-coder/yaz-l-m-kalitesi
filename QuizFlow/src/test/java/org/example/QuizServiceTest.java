package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class QuizServiceTest {

    private QuizService service;
    private List<Question> sampleQuestions;

    static class FakeQuizRepository extends QuizRepository {
        @Override
        public List<Question> findQuestions(String language, String department, int grade, String course) {
            return List.of(
                    new Question(1, language, department, grade, "Veri Yapıları",
                            "Stack hangi mantıkla çalışır?", "FIFO", "LIFO", "Random", "Queue", "B"),
                    new Question(2, language, department, grade, "Veritabanı",
                            "Primary Key ne işe yarar?", "Tekil kayıt", "Yedekleme", "Şifreleme", "Silme", "A"),
                    new Question(3, language, department, grade, "Yazılım Kalitesi",
                            "JUnit 5 test anotasyonu hangisidir?", "@Run", "@Verify", "@Test", "@Check", "C"),
                    new Question(4, language, department, grade, "Yazılım Kalitesi",
                            "Kod kapsamı aracı hangisidir?", "Swing", "JDBC", "XAMPP", "JaCoCo", "D")
            );
        }
    }

    @BeforeEach
    void setUp() {
        service = new QuizService(new FakeQuizRepository());
        sampleQuestions = service.getQuizQuestions("TR", "Yazılım Mühendisliği", 2, "TÜMÜ", false);
    }

    @Test
    void shouldCalculatePerfectZeroAndPartialScores() {
        assertEquals(100.0, service.calculatePercentageScore(sampleQuestions, List.of("B", "A", "C", "D")), 0.001);
        assertEquals(0.0, service.calculatePercentageScore(sampleQuestions, List.of("A", "B", "D", "A")), 0.001);
        assertEquals(50.0, service.calculatePercentageScore(sampleQuestions, List.of("b", "a", "A", "B")), 0.001);
    }

    @Test
    void shouldRejectNullBlankOrInvalidAnswers() {
        assertThrows(InvalidAnswerException.class, () ->
                service.calculateScore(sampleQuestions, Arrays.asList("B", null, "C", "D")));
        assertThrows(InvalidAnswerException.class, () ->
                service.calculatePercentageScore(sampleQuestions, List.of("B", " ", "C", "D")));
        assertThrows(InvalidAnswerException.class, () ->
                service.calculateScore(sampleQuestions, List.of("B", "E", "C", "D")));
    }

    @Test
    void shouldPreserveQuestionsWhenShuffled() {
        List<Question> shuffled = service.getQuizQuestions("TR", "Yazılım Mühendisliği", 2, "TÜMÜ", true);
        assertEquals(sampleQuestions.size(), shuffled.size());
        Set<Integer> expected = sampleQuestions.stream().map(Question::getId).collect(Collectors.toSet());
        Set<Integer> actual = shuffled.stream().map(Question::getId).collect(Collectors.toSet());
        assertEquals(expected, actual);
    }
}
