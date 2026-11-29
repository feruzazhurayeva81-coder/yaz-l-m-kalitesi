package org.example;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * QuizFlow arayuzu icin goz yormayan, yumusak kontrastli renk paleti ve
 * ortak bilesen stilleri.
 */
public final class Theme {

    public static final Color BG_MAIN = new Color(240, 244, 249);
    public static final Color BG_CARD = new Color(255, 255, 255);
    public static final Color BG_HEADER = new Color(224, 234, 246);
    public static final Color BORDER_SOFT = new Color(198, 212, 228);

    public static final Color TEXT_PRIMARY = new Color(34, 46, 66);
    public static final Color TEXT_MUTED = new Color(92, 108, 132);

    public static final Color PRIMARY = new Color(58, 110, 168);
    public static final Color SUCCESS = new Color(54, 142, 108);
    public static final Color WARNING = new Color(202, 140, 52);
    public static final Color DANGER = new Color(192, 82, 92);
    public static final Color ACCENT = new Color(106, 94, 168);
    public static final Color NEUTRAL_BTN = new Color(216, 226, 238);

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_REGULAR = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_OPTION = new Font("SansSerif", Font.PLAIN, 14);

    private Theme() {
    }

    /**
     * Yumusak kenarlikli kart stili olusturur.
     *
     * @param padV dikey ic bosluk
     * @param padH yatay ic bosluk
     * @return birlesik kenarlik
     */
    public static Border cardBorder(int padV, int padH) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(padV, padH, padV, padH)
        );
    }

    /**
     * Butona goz yormayan standart stil uygular.
     *
     * @param btn stil uygulanacak buton
     * @param bg  arka plan rengi
     * @param fg  yazi rengi
     */
    public static void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /**
     * Metin alanina okunakli stil uygular.
     *
     * @param field metin kutusu
     */
    public static void styleTextField(JTextField field) {
        field.setBackground(BG_CARD);
        field.setForeground(TEXT_PRIMARY);
        field.setFont(FONT_REGULAR);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
    }

    /**
     * Acilir kutuya stil uygular.
     *
     * @param box acilir kutu
     * @param <T> oge tipi
     */
    public static <T> void styleComboBox(JComboBox<T> box) {
        box.setBackground(BG_CARD);
        box.setForeground(TEXT_PRIMARY);
        box.setFont(FONT_REGULAR);
    }

    /**
     * Etikete stil uygular.
     *
     * @param text etiket metni
     * @return stillendirilmis JLabel
     */
    public static JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(TEXT_PRIMARY);
        lbl.setFont(FONT_SUBTITLE);
        return lbl;
    }
}
