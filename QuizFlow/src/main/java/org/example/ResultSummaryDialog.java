package org.example;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

/**
 * Sinav tamamlandiginda 100 uzerinden puani, yanlis/bos sorularin tablosunu ve
 * sonucu PDF olarak disari aktarma butonunu gosteren pencere.
 */
public class ResultSummaryDialog extends JDialog {

    public ResultSummaryDialog(
            JFrame parent,
            UserSession session,
            String course,
            List<Question> questions,
            List<String> userAnswers,
            int correctCount,
            double percentageScore,
            String dbStatusMessage
    ) {
        super(parent, "QuizFlow - Sınav Sonuç Özeti", true);
        setSize(800, 500);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout(10, 10));

        int total = questions.size();
        int wrongOrBlank = total - correctCount;

        // Ust Ozet Karti
        JPanel headerPanel = new JPanel(new GridLayout(3, 2, 10, 6));
        headerPanel.setBackground(Theme.BG_HEADER);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        headerPanel.add(createInfo("Kullanıcı: " + session.getFullName() + " (" + session.getUserId() + ")", Theme.TEXT_PRIMARY, Font.BOLD, 13));
        headerPanel.add(createInfo(String.format("100 Üzerinden Puan: %.2f / 100", percentageScore),
                percentageScore >= 50.0 ? Theme.SUCCESS : Theme.DANGER, Font.BOLD, 16));
        headerPanel.add(createInfo("Doğru Sayısı: " + correctCount + " / " + total, Theme.SUCCESS, Font.BOLD, 13));
        headerPanel.add(createInfo("Yanlış / Boş: " + wrongOrBlank, Theme.DANGER, Font.BOLD, 13));
        headerPanel.add(createInfo("Ders: " + course, Theme.TEXT_MUTED, Font.PLAIN, 12));
        headerPanel.add(createInfo(dbStatusMessage, Theme.PRIMARY, Font.PLAIN, 12));

        // Sorular Ozeti Tablosu
        String[] columns = {"#", "Soru", "Sizin Cevabınız", "Doğru Cevap", "Durum"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String given = (i < userAnswers.size() && userAnswers.get(i) != null && !userAnswers.get(i).isBlank())
                    ? userAnswers.get(i).trim().toUpperCase()
                    : "BOŞ";
            String correct = q.getCorrectAnswer().trim().toUpperCase();
            boolean isCorrect = given.equalsIgnoreCase(correct);

            String givenDisplay = given.equals("BOŞ") ? "BOŞ" : given + ") " + q.getOptionText(given);
            String correctDisplay = correct + ") " + q.getOptionText(correct);
            model.addRow(new Object[]{i + 1, q.getQuestionText(), givenDisplay, correctDisplay, isCorrect ? "Doğru" : "Yanlış"});
        }

        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(Theme.FONT_REGULAR);
        table.getColumnModel().getColumn(0).setMaxWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(300);
        table.getColumnModel().getColumn(4).setMaxWidth(75);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));

        // Alt Butonlar (PDF Aktar + Kapat)
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footerPanel.setBackground(Theme.BG_HEADER);

        JButton pdfBtn = new JButton("Sonucu PDF Aktar");
        Theme.styleButton(pdfBtn, Theme.PRIMARY, Color.WHITE);
        pdfBtn.addActionListener(e -> exportPdf(session, course, questions, userAnswers, correctCount, percentageScore));

        JButton closeBtn = new JButton("Kapat");
        Theme.styleButton(closeBtn, Theme.NEUTRAL_BTN, Theme.TEXT_PRIMARY);
        closeBtn.addActionListener(e -> dispose());

        footerPanel.add(pdfBtn);
        footerPanel.add(closeBtn);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);
    }

    private void exportPdf(UserSession session, String course, List<Question> questions,
                           List<String> userAnswers, int correctCount, double percentageScore) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Sınav Sonucunu PDF Olarak Kaydet");
        chooser.setFileFilter(new FileNameExtensionFilter("PDF Dosyası (*.pdf)", "pdf"));
        chooser.setSelectedFile(new File("QuizFlow_Sonuc_" + session.getUserId() + ".pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".pdf")) {
                file = new File(file.getAbsolutePath() + ".pdf");
            }
            try {
                PdfExporter.exportExamResult(file, session, course, questions, userAnswers, correctCount, percentageScore);
                JOptionPane.showMessageDialog(this, "PDF başarıyla kaydedildi:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "PDF oluşturma hatası: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JLabel createInfo(String text, Color color, int style, int size) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(new Font("SansSerif", style, size));
        return label;
    }
}
