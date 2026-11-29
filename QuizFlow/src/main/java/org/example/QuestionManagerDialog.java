package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Ogretmen ve Admin kullanicilarinin veritabanina manuel girmeden arayuz uzerinden
 * soru ekleme, guncelleme ve silme islemlerini yapmasini saglayan panel.
 */
public class QuestionManagerDialog extends JDialog {

    private final QuizRepository quizRepository;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JComboBox<String> langBox = new JComboBox<>(new String[]{"TR", "EN"});
    private final JTextField deptField = new JTextField("Yazılım Mühendisliği");
    private final JComboBox<Integer> gradeBox = new JComboBox<>(new Integer[]{1, 2, 3, 4});
    private final JTextField courseField = new JTextField("Yazılım Kalitesi");
    private final JTextField questionField = new JTextField();
    private final JTextField optAField = new JTextField();
    private final JTextField optBField = new JTextField();
    private final JTextField optCField = new JTextField();
    private final JTextField optDField = new JTextField();
    private final JComboBox<String> correctBox = new JComboBox<>(new String[]{"A", "B", "C", "D"});

    private Integer selectedQuestionId = null;

    public QuestionManagerDialog(JFrame parent, QuizRepository quizRepository) {
        super(parent, "QuizFlow - Soru Ekleme ve Yönetim Paneli", true);
        this.quizRepository = quizRepository;

        setSize(980, 620);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout(10, 10));

        String[] columns = {"ID", "Dil", "Bölüm", "Sınıf", "Ders", "Soru", "A", "B", "C", "D", "Doğru"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setFont(Theme.FONT_REGULAR);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));

        JPanel formPanel = new JPanel(new GridLayout(5, 4, 8, 8));
        formPanel.setBackground(Theme.BG_CARD);
        formPanel.setBorder(Theme.cardBorder(12, 14));

        Theme.styleComboBox(langBox);
        Theme.styleTextField(deptField);
        Theme.styleComboBox(gradeBox);
        Theme.styleTextField(courseField);
        Theme.styleTextField(questionField);
        Theme.styleComboBox(correctBox);
        Theme.styleTextField(optAField);
        Theme.styleTextField(optBField);
        Theme.styleTextField(optCField);
        Theme.styleTextField(optDField);

        addPair(formPanel, "Dil:", langBox);
        addPair(formPanel, "Bölüm:", deptField);
        addPair(formPanel, "Sınıf:", gradeBox);
        addPair(formPanel, "Ders:", courseField);
        addPair(formPanel, "Soru Metni:", questionField);
        addPair(formPanel, "Doğru Şık:", correctBox);
        addPair(formPanel, "Şık A:", optAField);
        addPair(formPanel, "Şık B:", optBField);
        addPair(formPanel, "Şık C:", optCField);
        addPair(formPanel, "Şık D:", optDField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttonPanel.setBackground(Theme.BG_MAIN);

        JButton addBtn = new JButton("Yeni Soru Ekle");
        JButton updateBtn = new JButton("Güncelle");
        JButton deleteBtn = new JButton("Sil");
        JButton clearBtn = new JButton("Temizle");
        JButton closeBtn = new JButton("Kapat");

        Theme.styleButton(addBtn, Theme.SUCCESS, Color.WHITE);
        Theme.styleButton(updateBtn, Theme.WARNING, Color.WHITE);
        Theme.styleButton(deleteBtn, Theme.DANGER, Color.WHITE);
        Theme.styleButton(clearBtn, Theme.NEUTRAL_BTN, Theme.TEXT_PRIMARY);
        Theme.styleButton(closeBtn, Theme.NEUTRAL_BTN, Theme.TEXT_PRIMARY);

        addBtn.addActionListener(e -> handleAdd());
        updateBtn.addActionListener(e -> handleUpdate());
        deleteBtn.addActionListener(e -> handleDelete());
        clearBtn.addActionListener(e -> clearForm());
        closeBtn.addActionListener(e -> dispose());

        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(closeBtn);

        JPanel south = new JPanel(new BorderLayout(6, 6));
        south.setBackground(Theme.BG_MAIN);
        south.setBorder(BorderFactory.createEmptyBorder(0, 12, 10, 12));
        south.add(formPanel, BorderLayout.CENTER);
        south.add(buttonPanel, BorderLayout.SOUTH);

        add(scrollPane, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        loadQuestions();
    }

    private void addPair(JPanel panel, String text, JComponent comp) {
        panel.add(Theme.createLabel(text));
        panel.add(comp);
    }

    private void loadQuestions() {
        tableModel.setRowCount(0);
        try {
            List<Question> questions = quizRepository.findAllQuestions();
            for (Question q : questions) {
                tableModel.addRow(new Object[]{
                        q.getId(), q.getLanguage(), q.getDepartment(), q.getGrade(),
                        q.getCourse(), q.getQuestionText(),
                        q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD(),
                        q.getCorrectAnswer()
                });
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedQuestionId = (Integer) tableModel.getValueAt(row, 0);
        langBox.setSelectedItem(tableModel.getValueAt(row, 1));
        deptField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        gradeBox.setSelectedItem(tableModel.getValueAt(row, 3));
        courseField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        questionField.setText(String.valueOf(tableModel.getValueAt(row, 5)));
        optAField.setText(String.valueOf(tableModel.getValueAt(row, 6)));
        optBField.setText(String.valueOf(tableModel.getValueAt(row, 7)));
        optCField.setText(String.valueOf(tableModel.getValueAt(row, 8)));
        optDField.setText(String.valueOf(tableModel.getValueAt(row, 9)));
        correctBox.setSelectedItem(tableModel.getValueAt(row, 10));
    }

    private Question buildQuestionFromForm(int id) {
        String dept = deptField.getText().trim();
        String course = courseField.getText().trim();
        String text = questionField.getText().trim();
        String a = optAField.getText().trim();
        String b = optBField.getText().trim();
        String c = optCField.getText().trim();
        String d = optDField.getText().trim();

        if (dept.isEmpty() || course.isEmpty() || text.isEmpty()
                || a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen tüm alanları eksiksiz doldurun.", "Eksik Bilgi", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return new Question(
                id,
                (String) langBox.getSelectedItem(),
                dept,
                gradeBox.getSelectedItem() != null ? (Integer) gradeBox.getSelectedItem() : 1,
                course, text, a, b, c, d,
                (String) correctBox.getSelectedItem()
        );
    }

    private void handleAdd() {
        Question q = buildQuestionFromForm(0);
        if (q == null) return;
        try {
            quizRepository.addQuestion(q);
            loadQuestions();
            clearForm();
            JOptionPane.showMessageDialog(this, "Soru başarıyla eklendi.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Ekleme hatası: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdate() {
        if (selectedQuestionId == null) {
            JOptionPane.showMessageDialog(this, "Güncellemek için tablodan bir soru seçin.");
            return;
        }
        Question q = buildQuestionFromForm(selectedQuestionId);
        if (q == null) return;
        try {
            quizRepository.updateQuestion(q);
            loadQuestions();
            clearForm();
            JOptionPane.showMessageDialog(this, "Soru başarıyla güncellendi.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Güncelleme hatası: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelete() {
        if (selectedQuestionId == null) {
            JOptionPane.showMessageDialog(this, "Silmek için tablodan bir soru seçin.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Seçili soruyu silmek istediğinize emin misiniz?", "Onay", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            quizRepository.deleteQuestion(selectedQuestionId);
            loadQuestions();
            clearForm();
            JOptionPane.showMessageDialog(this, "Soru silindi.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Silme hatası: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        selectedQuestionId = null;
        table.clearSelection();
        questionField.setText("");
        optAField.setText("");
        optBField.setText("");
        optCField.setText("");
        optDField.setText("");
        correctBox.setSelectedIndex(0);
    }
}
