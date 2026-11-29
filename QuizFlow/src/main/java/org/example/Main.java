package org.example;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            QuizRepository quizRepository = new QuizRepository();
            QuizService quizService = new QuizService(quizRepository);
            LoginFrame loginFrame = new LoginFrame(quizService, quizRepository);
            loginFrame.setVisible(true);
        });
    }
}
