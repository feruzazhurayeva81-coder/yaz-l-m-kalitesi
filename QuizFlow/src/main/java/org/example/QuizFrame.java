package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class QuizFrame extends JFrame {

    private final UserSession session;
    private final QuizService quizService;
    private final QuizRepository quizRepository;
    private final QuizResultRepository resultRepository;

    private final JComboBox<String> langBox = new JComboBox<>(new String[]{"TR", "EN"});
    private final JComboBox<String> deptBox = new JComboBox<>();
    private final JComboBox<Integer> gradeBox = new JComboBox<>(new Integer[]{1, 2, 3, 4});
    private final JComboBox<String> courseBox = new JComboBox<>();

    private final JLabel questionLabel = new JLabel(
            "Filtreleri seçip 'Sınavı Başlat' butonuna basın. Cevap verdiğinizde otomatik sonraki soruya geçilir."
    );
    private final JRadioButton optA = new JRadioButton();
    private final JRadioButton optB = new JRadioButton();
    private final JRadioButton optC = new JRadioButton();
    private final JRadioButton optD = new JRadioButton();
    private final ButtonGroup optionGroup = new ButtonGroup();
    private final JLabel statusLabel = new JLabel(" ");

    private final JButton startBtn = new JButton("Sınavı Başlat");
    private final JButton finishBtn = new JButton("Sınavı Bitir");
    private final JButton gradesBtn = new JButton();
    private final JButton questionMgrBtn = new JButton("Soru Ekle / Yönet");
    private final JButton switchAccountBtn = new JButton("Hesap Değiştir");

    private final Map<String, List<String>> trDeptCourses = Map.of(
            "Yazılım Mühendisliği", List.of("TÜMÜ", "Programlamaya Giriş", "Veri Yapıları", "Yazılım Kalitesi", "Veritabanı"),
            "Bilgisayar Mühendisliği", List.of("TÜMÜ", "Algoritmalar", "Bilgisayar Mimarisi", "İşletim Sistemleri")
    );

    private final Map<String, List<String>> enDeptCourses = Map.of(
            "Software Engineering", List.of("ALL", "Intro to Programming", "Data Structures", "Software Quality", "Database Systems"),
            "Computer Engineering", List.of("ALL", "Algorithms", "Computer Architecture", "Operating Systems")
    );

    private List<Question> currentQuestions = new ArrayList<>();
    private List<String> userAnswers = new ArrayList<>();
    private int currentIndex = 0;
    private boolean examActive = false;
    private boolean answerLocked = false;
    private Timer autoAdvanceTimer;

    public QuizFrame(UserSession session, QuizService quizService,
                     QuizRepository quizRepository, QuizResultRepository resultRepository) {
        this.session = session;
        this.quizService = quizService;
        this.quizRepository = quizRepository;
        this.resultRepository = resultRepository;

        setTitle("QuizFlow - " + session.getRole().getDisplayName() + " Paneli");
        setSize(960, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout(10, 10));

        optionGroup.add(optA);
        optionGroup.add(optB);
        optionGroup.add(optC);
        optionGroup.add(optD);

        // Ust Bilgi ve Filtre Alani
        JPanel northContainer = new JPanel(new BorderLayout(0, 8));
        northContainer.setBackground(Theme.BG_MAIN);
        northContainer.setBorder(BorderFactory.createEmptyBorder(10, 14, 0, 14));

        JPanel userBar = new JPanel(new BorderLayout());
        userBar.setBackground(Theme.BG_HEADER);
        userBar.setBorder(Theme.cardBorder(8, 12));

        String idLabel = switch (session.getRole()) {
            case STUDENT -> "Öğrenci No: " + session.getUserId();
            case TEACHER -> "Öğretmen ID: " + session.getUserId();
            case ADMIN -> "Admin: " + session.getUserId();
        };
        JLabel userInfo = new JLabel("Hoş geldiniz, " + session.getFullName() + "  |  " + idLabel + "  (" + session.getRole().getDisplayName() + ")");
        userInfo.setFont(Theme.FONT_SUBTITLE);
        userInfo.setForeground(Theme.TEXT_PRIMARY);

        Theme.styleButton(switchAccountBtn, Theme.NEUTRAL_BTN, Theme.TEXT_PRIMARY);
        switchAccountBtn.addActionListener(e -> switchAccount());

        userBar.add(userInfo, BorderLayout.WEST);
        userBar.add(switchAccountBtn, BorderLayout.EAST);

        JPanel filterPanel = new JPanel(new GridLayout(2, 4, 10, 6));
        filterPanel.setBackground(Theme.BG_CARD);
        filterPanel.setBorder(Theme.cardBorder(10, 12));

        filterPanel.add(Theme.createLabel("Dil / Language:"));
        filterPanel.add(Theme.createLabel("Bölüm / Department:"));
        filterPanel.add(Theme.createLabel("Sınıf / Grade:"));
        filterPanel.add(Theme.createLabel("Ders / Course:"));

        Theme.styleComboBox(langBox);
        Theme.styleComboBox(deptBox);
        Theme.styleComboBox(gradeBox);
        Theme.styleComboBox(courseBox);

        filterPanel.add(langBox);
        filterPanel.add(deptBox);
        filterPanel.add(gradeBox);
        filterPanel.add(courseBox);

        northContainer.add(userBar, BorderLayout.NORTH);
        northContainer.add(filterPanel, BorderLayout.SOUTH);

        // Orta Soru Karti
        JPanel centerCard = new JPanel(new GridLayout(6, 1, 8, 8));
        centerCard.setBackground(Theme.BG_CARD);
        centerCard.setBorder(Theme.cardBorder(18, 22));

        questionLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        questionLabel.setForeground(Theme.TEXT_PRIMARY);

        styleOptionRadio(optA);
        styleOptionRadio(optB);
        styleOptionRadio(optC);
        styleOptionRadio(optD);
        setOptionsEnabled(false);

        statusLabel.setFont(new Font("SansSerif", Font.ITALIC, 13));
        statusLabel.setForeground(Theme.PRIMARY);

        centerCard.add(questionLabel);
        centerCard.add(optA);
        centerCard.add(optB);
        centerCard.add(optC);
        centerCard.add(optD);
        centerCard.add(statusLabel);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(Theme.BG_MAIN);
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));
        centerWrapper.add(centerCard, BorderLayout.CENTER);

        // Alt Buton Cubugu
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottomPanel.setBackground(Theme.BG_HEADER);

        gradesBtn.setText(session.getRole() == UserRole.STUDENT ? "Notlarım" : "Not Ekle / Göster");
        Theme.styleButton(gradesBtn, Theme.ACCENT, Color.WHITE);
        Theme.styleButton(questionMgrBtn, Theme.PRIMARY, Color.WHITE);
        Theme.styleButton(startBtn, Theme.SUCCESS, Color.WHITE);
        Theme.styleButton(finishBtn, Theme.WARNING, Color.WHITE);

        finishBtn.setEnabled(false);

        // Soru ekleme sadece Ogretmen ve Admin rollerine gorunur
        if (session.getRole() == UserRole.TEACHER || session.getRole() == UserRole.ADMIN) {
            bottomPanel.add(questionMgrBtn);
        }
        bottomPanel.add(gradesBtn);
        bottomPanel.add(startBtn);
        bottomPanel.add(finishBtn);

        add(northContainer, BorderLayout.NORTH);
        add(centerWrapper, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Dinleyiciler
        ActionListener optionClickListener = e -> handleOptionSelected();
        optA.addActionListener(optionClickListener);
        optB.addActionListener(optionClickListener);
        optC.addActionListener(optionClickListener);
        optD.addActionListener(optionClickListener);

        langBox.addActionListener(e -> refreshDepartments());
        deptBox.addActionListener(e -> refreshCourses());
        startBtn.addActionListener(e -> startQuiz());
        finishBtn.addActionListener(e -> finishQuiz());
        gradesBtn.addActionListener(e -> openGradesDialog());
        questionMgrBtn.addActionListener(e -> openQuestionManager());

        refreshDepartments();
    }

    private void styleOptionRadio(JRadioButton rb) {
        rb.setBackground(Theme.BG_CARD);
        rb.setForeground(Theme.TEXT_PRIMARY);
        rb.setFont(Theme.FONT_OPTION);
        rb.setFocusPainted(false);
    }

    private void setOptionsEnabled(boolean enabled) {
        optA.setEnabled(enabled);
        optB.setEnabled(enabled);
        optC.setEnabled(enabled);
        optD.setEnabled(enabled);
    }

    private void setFiltersEnabled(boolean enabled) {
        langBox.setEnabled(enabled);
        deptBox.setEnabled(enabled);
        gradeBox.setEnabled(enabled);
        courseBox.setEnabled(enabled);
    }

    private String getSelectedOption() {
        return optA.isSelected() ? "A" :
                optB.isSelected() ? "B" :
                        optC.isSelected() ? "C" :
                                optD.isSelected() ? "D" : "";
    }

    private void refreshDepartments() {
        String lang = (String) langBox.getSelectedItem();
        deptBox.removeAllItems();
        Map<String, List<String>> map = "EN".equals(lang) ? enDeptCourses : trDeptCourses;
        for (String dept : map.keySet()) {
            deptBox.addItem(dept);
        }
        refreshCourses();
    }

    private void refreshCourses() {
        String lang = (String) langBox.getSelectedItem();
        String dept = (String) deptBox.getSelectedItem();
        courseBox.removeAllItems();
        if (dept == null) return;
        Map<String, List<String>> map = "EN".equals(lang) ? enDeptCourses : trDeptCourses;
        for (String c : map.getOrDefault(dept, List.of())) {
            courseBox.addItem(c);
        }
    }

    private void startQuiz() {
        if (examActive) {
            return;
        }
        String lang = (String) langBox.getSelectedItem();
        String dept = (String) deptBox.getSelectedItem();
        Integer grade = (Integer) gradeBox.getSelectedItem();
        String course = (String) courseBox.getSelectedItem();

        try {
            currentQuestions = quizService.getQuizQuestions(lang, dept, grade != null ? grade : 1, course, true);
            userAnswers = new ArrayList<>();
            currentIndex = 0;

            if (currentQuestions.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Seçilen filtreye uygun soru bulunamadı.");
                return;
            }

            examActive = true;
            startBtn.setEnabled(false);
            setFiltersEnabled(false);
            finishBtn.setEnabled(true);
            showQuestion(0);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showQuestion(int index) {
        answerLocked = false;
        Question q = currentQuestions.get(index);
        questionLabel.setText("Soru " + (index + 1) + " / " + currentQuestions.size() + " — " + q.getQuestionText());
        optA.setText("A) " + q.getOptionA());
        optB.setText("B) " + q.getOptionB());
        optC.setText("C) " + q.getOptionC());
        optD.setText("D) " + q.getOptionD());
        optionGroup.clearSelection();
        setOptionsEnabled(true);
        statusLabel.setText("Bir şık seçtiğinizde cevabınız kilitlenir ve otomatik sonraki soruya geçilir.");
    }


    private void handleOptionSelected() {
        if (!examActive || answerLocked) {
            return;
        }
        String selected = getSelectedOption();
        if (selected.isEmpty()) {
            return;
        }

        answerLocked = true;
        setOptionsEnabled(false);
        userAnswers.add(selected);

        String correct = currentQuestions.get(currentIndex).getCorrectAnswer();
        if (selected.equalsIgnoreCase(correct)) {
            statusLabel.setForeground(Theme.SUCCESS);
            statusLabel.setText("✓ Doğru! (" + selected + ") — Sonraki soruya geçiliyor...");
        } else {
            statusLabel.setForeground(Theme.DANGER);
            statusLabel.setText("✕ Yanlış! Doğru cevap: " + correct + " — Sonraki soruya geçiliyor...");
        }

        if (autoAdvanceTimer != null && autoAdvanceTimer.isRunning()) {
            autoAdvanceTimer.stop();
        }
        autoAdvanceTimer = new Timer(1100, e -> {
            currentIndex++;
            if (currentIndex < currentQuestions.size()) {
                showQuestion(currentIndex);
            } else {
                finishQuiz();
            }
        });
        autoAdvanceTimer.setRepeats(false);
        autoAdvanceTimer.start();
    }

    private void finishQuiz() {
        if (!examActive) {
            return;
        }
        if (autoAdvanceTimer != null && autoAdvanceTimer.isRunning()) {
            autoAdvanceTimer.stop();
        }

        examActive = false;
        answerLocked = true;
        setOptionsEnabled(false);
        finishBtn.setEnabled(false);
        startBtn.setEnabled(true);
        setFiltersEnabled(true);

        int score = quizService.calculateScore(currentQuestions, userAnswers);
        double percentageScore = quizService.calculatePercentageScore(score, currentQuestions.size());

        String lang = (String) langBox.getSelectedItem();
        String dept = (String) deptBox.getSelectedItem();
        int grade = gradeBox.getSelectedItem() != null ? (Integer) gradeBox.getSelectedItem() : 1;
        String course = (String) courseBox.getSelectedItem();

        String dbStatusMessage;
        try {
            resultRepository.saveResult(
                    session.getUserId(),
                    session.getFullName(),
                    lang != null ? lang : "TR",
                    dept != null ? dept : "",
                    grade,
                    course != null ? course : "",
                    score,
                    currentQuestions.size(),
                    percentageScore
            );
            dbStatusMessage = "Sonuç veritabanına kaydedildi.";
        } catch (Exception ex) {
            dbStatusMessage = "Kayıt uyarısı: " + ex.getMessage();
        }

        statusLabel.setText("Sınav tamamlandı. Yeni bir sınav başlatabilirsiniz.");

        ResultSummaryDialog summaryDialog = new ResultSummaryDialog(
                this,
                session,
                course != null ? course : "",
                currentQuestions,
                userAnswers,
                score,
                percentageScore,
                dbStatusMessage
        );
        summaryDialog.setVisible(true);
    }

    private void openGradesDialog() {
        GradesDialog dialog = new GradesDialog(this, session, resultRepository);
        dialog.setVisible(true);
    }

    private void openQuestionManager() {
        QuestionManagerDialog dialog = new QuestionManagerDialog(this, quizRepository);
        dialog.setVisible(true);
    }

    private void switchAccount() {
        if (examActive) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Aktif bir sınav devam ediyor. Çıkarsanız mevcut sınav iptal edilecektir. Devam edilsin mi?",
                    "Uyarı",
                    JOptionPane.YES_NO_OPTION
            );
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            if (autoAdvanceTimer != null) {
                autoAdvanceTimer.stop();
            }
        }
        LoginFrame loginFrame = new LoginFrame(quizService, quizRepository);
        loginFrame.setVisible(true);
        dispose();
    }
}
