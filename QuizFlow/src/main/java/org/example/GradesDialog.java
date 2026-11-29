package org.example;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Ogrencilerin kendi notlarini gormesini; ogretmen ve adminlerin ise tum ogrenci
 * notlarini goruntuleyip not/aciklama eklemesini ve PDF'e aktarmasini saglayan pencere.
 */
public class GradesDialog extends JDialog {

    private final UserSession session;
    private final QuizResultRepository resultRepository;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<QuizResult> displayedResults = new ArrayList<>();

    private final JTextField searchField = new JTextField(16);

    // Ogretmen / Admin not ekleme ve guncelleme alanlari
    private final JTextField studentNoInput = new JTextField();
    private final JTextField studentNameInput = new JTextField();
    private final JTextField courseInput = new JTextField();
    private final JTextField gradeInput = new JTextField();
    private final JTextField noteInput = new JTextField();
    private Integer selectedResultId = null;

    public GradesDialog(JFrame parent, UserSession session, QuizResultRepository resultRepository) {
        super(parent,
                session.getRole() == UserRole.STUDENT
                        ? "QuizFlow - Notlarım (" + session.getFullName() + ")"
                        : "QuizFlow - Not Ekleme ve Görüntüleme Paneli",
                true);
        this.session = session;
        this.resultRepository = resultRepository;

        boolean canEdit = session.getRole() != UserRole.STUDENT;
        setSize(980, canEdit ? 600 : 480);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout(10, 10));

        // Ust Cubuk
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBackground(Theme.BG_HEADER);

        if (canEdit) {
            topPanel.add(Theme.createLabel("Öğrenci No / Ad Ara:"));
            Theme.styleTextField(searchField);
            topPanel.add(searchField);

            JButton searchBtn = new JButton("Ara");
            Theme.styleButton(searchBtn, Theme.PRIMARY, Color.WHITE);
            searchBtn.addActionListener(e -> loadResults(searchField.getText().trim()));

            JButton allBtn = new JButton("Tümünü Göster");
            Theme.styleButton(allBtn, Theme.NEUTRAL_BTN, Theme.TEXT_PRIMARY);
            allBtn.addActionListener(e -> {
                searchField.setText("");
                loadResults("");
            });

            topPanel.add(searchBtn);
            topPanel.add(allBtn);
        } else {
            JLabel infoLabel = Theme.createLabel(
                    "Öğrenci: " + session.getFullName() + " | Numara: " + session.getUserId() + " (Yalnızca kendi notlarınız listelenir)"
            );
            topPanel.add(infoLabel);
        }

        JButton pdfBtn = new JButton("PDF Olarak Aktar");
        Theme.styleButton(pdfBtn, Theme.ACCENT, Color.WHITE);
        pdfBtn.addActionListener(e -> exportTableToPdf());
        topPanel.add(pdfBtn);

        // Tablo
        String[] columns = {"ID", "Öğrenci No", "Ad Soyad", "Ders", "Doğru/Top.", "Quiz Puanı", "Öğrt. Notu", "Öğretmen Açıklaması", "Tarih"};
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
        table.getColumnModel().getColumn(0).setMaxWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(95);
        table.getColumnModel().getColumn(7).setPreferredWidth(210);

        if (canEdit) {
            table.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    populateSelection();
                }
            });
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        if (canEdit) {
            add(createTeacherGradePanel(), BorderLayout.SOUTH);
        } else {
            JPanel closePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
            closePanel.setBackground(Theme.BG_HEADER);
            JButton closeBtn = new JButton("Kapat");
            Theme.styleButton(closeBtn, Theme.NEUTRAL_BTN, Theme.TEXT_PRIMARY);
            closeBtn.addActionListener(e -> dispose());
            closePanel.add(closeBtn);
            add(closePanel, BorderLayout.SOUTH);
        }

        loadResults("");
    }

    private JPanel createTeacherGradePanel() {
        JPanel container = new JPanel(new BorderLayout(8, 8));
        container.setBackground(Theme.BG_MAIN);
        container.setBorder(BorderFactory.createEmptyBorder(6, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBackground(Theme.BG_CARD);
        form.setBorder(Theme.cardBorder(10, 12));

        Theme.styleTextField(studentNoInput);
        Theme.styleTextField(studentNameInput);
        Theme.styleTextField(courseInput);
        Theme.styleTextField(gradeInput);
        Theme.styleTextField(noteInput);

        form.add(Theme.createLabel("Öğrenci No (10 Hane):"));
        form.add(studentNoInput);
        form.add(Theme.createLabel("Öğrenci Ad Soyad:"));
        form.add(studentNameInput);
        form.add(Theme.createLabel("Ders Adı:"));
        form.add(courseInput);
        form.add(Theme.createLabel("Verilen Not (0-100):"));
        form.add(gradeInput);
        form.add(Theme.createLabel("Öğretmen Açıklaması:"));
        form.add(noteInput);
        form.add(new JLabel(""));
        form.add(new JLabel(""));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        btns.setBackground(Theme.BG_MAIN);

        JButton updateSelectedBtn = new JButton("Seçili Kayda Not/Açıklama Kaydet");
        Theme.styleButton(updateSelectedBtn, Theme.WARNING, Color.WHITE);
        updateSelectedBtn.addActionListener(e -> handleUpdateSelected());

        JButton addNewBtn = new JButton("Yeni Not Ekle");
        Theme.styleButton(addNewBtn, Theme.SUCCESS, Color.WHITE);
        addNewBtn.addActionListener(e -> handleAddManualGrade());

        JButton closeBtn = new JButton("Kapat");
        Theme.styleButton(closeBtn, Theme.NEUTRAL_BTN, Theme.TEXT_PRIMARY);
        closeBtn.addActionListener(e -> dispose());

        btns.add(updateSelectedBtn);
        btns.add(addNewBtn);
        btns.add(closeBtn);

        container.add(form, BorderLayout.CENTER);
        container.add(btns, BorderLayout.SOUTH);
        return container;
    }

    private void populateSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        selectedResultId = (Integer) tableModel.getValueAt(row, 0);
        studentNoInput.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        studentNameInput.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        courseInput.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        String tg = String.valueOf(tableModel.getValueAt(row, 6));
        gradeInput.setText("-".equals(tg) ? "" : tg);
        String note = String.valueOf(tableModel.getValueAt(row, 7));
        noteInput.setText("-".equals(note) ? "" : note);
    }

    private void handleUpdateSelected() {
        if (selectedResultId == null) {
            JOptionPane.showMessageDialog(this, "Lütfen tablodan güncellemek istediğiniz kaydı seçin.");
            return;
        }
        Double gradeVal = parseGradeOrNull(gradeInput.getText().trim());
        if (gradeVal != null && (gradeVal < 0 || gradeVal > 100)) {
            JOptionPane.showMessageDialog(this, "Not 0 ile 100 arasında olmalıdır.");
            return;
        }
        try {
            resultRepository.updateTeacherGradeAndNote(selectedResultId, gradeVal, noteInput.getText().trim());
            loadResults(searchField.getText().trim());
            JOptionPane.showMessageDialog(this, "Not ve açıklama güncellendi.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Güncelleme hatası: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAddManualGrade() {
        String stNo = studentNoInput.getText().trim();
        String stName = studentNameInput.getText().trim();
        String course = courseInput.getText().trim();
        Double gradeVal = parseGradeOrNull(gradeInput.getText().trim());

        if (!ValidationService.isValidStudentNumber(stNo)) {
            JOptionPane.showMessageDialog(this, "Öğrenci numarası 10 haneli rakamlardan oluşmalıdır.");
            return;
        }
        if (stName.isEmpty() || course.isEmpty() || gradeVal == null || gradeVal < 0 || gradeVal > 100) {
            JOptionPane.showMessageDialog(this, "Lütfen öğrenci adı, ders ve 0-100 arası geçerli bir not girin.");
            return;
        }
        try {
            resultRepository.addManualGrade(stNo, stName, course, gradeVal, noteInput.getText().trim());
            loadResults(searchField.getText().trim());
            JOptionPane.showMessageDialog(this, "Yeni not kaydı eklendi.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Kayıt hatası: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Double parseGradeOrNull(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(text.replace(",", "."));
        } catch (NumberFormatException e) {
            return -1.0;
        }
    }

    private void loadResults(String keyword) {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        try {
            if (session.getRole() == UserRole.STUDENT) {
                displayedResults = resultRepository.findResultsByStudentNumber(session.getUserId());
            } else {
                displayedResults = keyword.isEmpty()
                        ? resultRepository.findAllResults()
                        : resultRepository.searchResults(keyword);
            }

            for (QuizResult r : displayedResults) {
                tableModel.addRow(new Object[]{
                        r.getId(),
                        r.getStudentNumber(),
                        r.getStudentName(),
                        r.getCourse(),
                        r.getScore() + " / " + r.getTotalQuestions(),
                        String.format("%.2f", r.getPercentageScore()),
                        r.getTeacherGrade() != null ? String.format("%.2f", r.getTeacherGrade()) : "-",
                        r.getTeacherNote() != null && !r.getTeacherNote().isBlank() ? r.getTeacherNote() : "-",
                        r.getCreatedAt() != null ? sdf.format(r.getCreatedAt()) : "-"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Notlar yüklenemedi: " + ex.getMessage(), "Veritabanı Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportTableToPdf() {
        if (displayedResults.isEmpty()) {
            JOptionPane.showMessageDialog(this, "PDF olarak aktarılacak kayıt bulunmuyor.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Not Raporunu PDF Olarak Kaydet");
        chooser.setFileFilter(new FileNameExtensionFilter("PDF Dosyası (*.pdf)", "pdf"));
        chooser.setSelectedFile(new File("QuizFlow_Not_Raporu_" + session.getUserId() + ".pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".pdf")) {
                file = new File(file.getAbsolutePath() + ".pdf");
            }
            try {
                String title = session.getRole() == UserRole.STUDENT
                        ? "QuizFlow - Öğrenci Not Raporu (" + session.getFullName() + " - " + session.getUserId() + ")"
                        : "QuizFlow - Genel Sınav ve Not Raporu";
                PdfExporter.exportGradesReport(file, title, displayedResults);
                JOptionPane.showMessageDialog(this, "PDF başarıyla oluşturuldu:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "PDF oluşturma hatası: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
