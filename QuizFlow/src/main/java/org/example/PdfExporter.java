package org.example;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Sinav sonuclarini ve ogrenci not raporlarini OpenPDF kullanarak PDF dosyasina aktarir.
 */
public final class PdfExporter {

    private PdfExporter() {
    }

    /**
     * Tek bir sinav sonuc ozetini PDF dosyasina aktarir.
     */
    public static void exportExamResult(
            File targetFile,
            UserSession session,
            String course,
            List<Question> questions,
            List<String> userAnswers,
            int correctCount,
            double percentageScore
    ) throws Exception {
        Document document = new Document(PageSize.A4, 36, 36, 40, 36);
        PdfWriter.getInstance(document, new FileOutputStream(targetFile));
        document.open();

        BaseFont bf = loadTurkishBaseFont();
        Font titleFont = new Font(bf, 16, Font.BOLD, new Color(36, 48, 66));
        Font subFont = new Font(bf, 11, Font.BOLD, new Color(66, 114, 168));
        Font bodyFont = new Font(bf, 10, Font.NORMAL, new Color(36, 48, 66));
        Font headerFont = new Font(bf, 10, Font.BOLD, Color.WHITE);

        Paragraph title = new Paragraph("QuizFlow - Sınav Sonuç Raporu", titleFont);
        title.setSpacingAfter(8);
        document.add(title);

        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
        document.add(new Paragraph("Tarih: " + now, bodyFont));
        document.add(new Paragraph("Kullanıcı: " + session.getFullName() + " (" + session.getRole().getDisplayName() + " - " + session.getUserId() + ")", bodyFont));
        document.add(new Paragraph("Ders: " + course, bodyFont));
        document.add(new Paragraph("Doğru Sayısı: " + correctCount + " / " + questions.size(), bodyFont));
        Paragraph scorePara = new Paragraph(String.format("100 Üzerinden Puan: %.2f / 100", percentageScore), subFont);
        scorePara.setSpacingAfter(12);
        document.add(scorePara);

        PdfPTable table = new PdfPTable(new float[]{1f, 5f, 2.5f, 2.5f, 1.5f});
        table.setWidthPercentage(100);
        addHeaderCell(table, "#", headerFont);
        addHeaderCell(table, "Soru", headerFont);
        addHeaderCell(table, "Verilen Cevap", headerFont);
        addHeaderCell(table, "Doğru Cevap", headerFont);
        addHeaderCell(table, "Durum", headerFont);

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String given = (i < userAnswers.size() && userAnswers.get(i) != null && !userAnswers.get(i).isBlank())
                    ? userAnswers.get(i).trim().toUpperCase()
                    : "BOŞ";
            String correct = q.getCorrectAnswer().trim().toUpperCase();
            boolean isCorrect = given.equalsIgnoreCase(correct);

            String givenText = given.equals("BOŞ") ? "BOŞ" : given + ") " + q.getOptionText(given);
            String correctText = correct + ") " + q.getOptionText(correct);

            addBodyCell(table, String.valueOf(i + 1), bodyFont);
            addBodyCell(table, q.getQuestionText(), bodyFont);
            addBodyCell(table, givenText, bodyFont);
            addBodyCell(table, correctText, bodyFont);
            addBodyCell(table, isCorrect ? "Doğru" : "Yanlış", bodyFont);
        }

        document.add(table);
        document.close();
    }

    /**
     * Notlar / gecmis sonuclar listesini PDF dosyasina aktarir.
     */
    public static void exportGradesReport(File targetFile, String reportTitle, List<QuizResult> results) throws Exception {
        Document document = new Document(PageSize.A4.rotate(), 30, 30, 36, 30);
        PdfWriter.getInstance(document, new FileOutputStream(targetFile));
        document.open();

        BaseFont bf = loadTurkishBaseFont();
        Font titleFont = new Font(bf, 15, Font.BOLD, new Color(36, 48, 66));
        Font bodyFont = new Font(bf, 9, Font.NORMAL, new Color(36, 48, 66));
        Font headerFont = new Font(bf, 9, Font.BOLD, Color.WHITE);

        Paragraph title = new Paragraph(reportTitle, titleFont);
        title.setSpacingAfter(6);
        document.add(title);

        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
        Paragraph datePara = new Paragraph("Oluşturulma Tarihi: " + now, bodyFont);
        datePara.setSpacingAfter(10);
        document.add(datePara);

        PdfPTable table = new PdfPTable(new float[]{1.8f, 2.4f, 2.2f, 1.3f, 1.3f, 1.4f, 3.0f, 1.8f});
        table.setWidthPercentage(100);
        addHeaderCell(table, "Öğrenci No", headerFont);
        addHeaderCell(table, "Ad Soyad", headerFont);
        addHeaderCell(table, "Ders", headerFont);
        addHeaderCell(table, "Doğru/Top.", headerFont);
        addHeaderCell(table, "Quiz Puanı", headerFont);
        addHeaderCell(table, "Öğrt. Notu", headerFont);
        addHeaderCell(table, "Öğretmen Açıklaması", headerFont);
        addHeaderCell(table, "Tarih", headerFont);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        for (QuizResult r : results) {
            addBodyCell(table, r.getStudentNumber(), bodyFont);
            addBodyCell(table, r.getStudentName(), bodyFont);
            addBodyCell(table, r.getCourse(), bodyFont);
            addBodyCell(table, r.getScore() + " / " + r.getTotalQuestions(), bodyFont);
            addBodyCell(table, String.format("%.2f", r.getPercentageScore()), bodyFont);
            addBodyCell(table, r.getTeacherGrade() != null ? String.format("%.2f", r.getTeacherGrade()) : "-", bodyFont);
            addBodyCell(table, r.getTeacherNote() != null && !r.getTeacherNote().isBlank() ? r.getTeacherNote() : "-", bodyFont);
            addBodyCell(table, r.getCreatedAt() != null ? sdf.format(r.getCreatedAt()) : "-", bodyFont);
        }

        document.add(table);
        document.close();
    }

    private static void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new Color(66, 114, 168));
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
    }

    private static void addBodyCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "", font));
        cell.setPadding(5);
        cell.setBorderColor(new Color(210, 220, 232));
        table.addCell(cell);
    }

    private static BaseFont loadTurkishBaseFont() throws Exception {
        String[] candidates = {
                "C:/Windows/Fonts/arial.ttf",
                "C:/Windows/Fonts/segoeui.ttf",
                "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
                "/Library/Fonts/Arial.ttf"
        };
        for (String path : candidates) {
            File f = new File(path);
            if (f.exists()) {
                return BaseFont.createFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            }
        }
        return BaseFont.createFont(BaseFont.HELVETICA, "Cp1254", BaseFont.NOT_EMBEDDED);
    }
}
