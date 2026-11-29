package org.example;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Ogrenci (10 haneli numara), Ogretmen (6 haneli ID) ve Admin rolleri icin
 * giris ekrani. Numara ve sifre alanlari varsayilan olarak gizlidir; satirin
 * sonundaki goz simgeli goster/gizle dugmesiyle kontrol edilebilir.
 */
public class LoginFrame extends JFrame {

    private static final char MASK_CHAR = '\u2022';

    private final UserRepository userRepository = new UserRepository();
    private final QuizRepository quizRepository;
    private final QuizService quizService;
    private final QuizResultRepository resultRepository = new QuizResultRepository();

    // Ogrenci alanlari (numara varsayilan gizli)
    private final JPasswordField studentNoField = new JPasswordField();
    private final JTextField studentFirstField = new JTextField();
    private final JTextField studentLastField = new JTextField();
    private final JLabel savedStudentInfoLabel = new JLabel(" ");

    // Ogretmen alanlari (ID varsayilan gizli)
    private final JPasswordField teacherIdField = new JPasswordField();
    private final JTextField teacherFirstField = new JTextField();
    private final JTextField teacherLastField = new JTextField();

    // Admin alanlari
    private final JTextField adminUserField = new JTextField("admin");
    private final JPasswordField adminPassField = new JPasswordField();

    public LoginFrame(QuizService quizService, QuizRepository quizRepository) {
        this.quizService = quizService;
        this.quizRepository = quizRepository;

        setTitle("QuizFlow - Giriş Ekranı");
        setSize(580, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout(10, 10));

        // Ust Baslik
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel("QuizFlow - Sınav ve Not Yönetim Sistemi");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Lütfen rolünüzü seçerek giriş yapın");
        subtitle.setFont(Theme.FONT_REGULAR);
        subtitle.setForeground(Theme.TEXT_MUTED);

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_SUBTITLE);
        tabs.setBackground(Theme.BG_CARD);
        tabs.setForeground(Theme.TEXT_PRIMARY);

        tabs.addTab("Öğrenci Girişi", createStudentPanel());
        tabs.addTab("Öğretmen Girişi", createTeacherPanel());
        tabs.addTab("Admin Girişi", createAdminPanel());

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Theme.BG_MAIN);
        wrapper.setBorder(BorderFactory.createEmptyBorder(8, 16, 16, 16));
        wrapper.add(tabs, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(wrapper, BorderLayout.CENTER);

        prefillSavedStudent();
    }

    /**
     * Gizlenebilir metin/numara alani ile satirin sagina yerlestirilmis
     * goz simgeli Goster/Gizle dugmesini birlestiren panel olusturur.
     */
    private JPanel createSecretFieldPanel(JPasswordField field, String tooltip) {
        field.setEchoChar(MASK_CHAR);
        field.setToolTipText(tooltip);
        Theme.styleTextField(field);

        Icon closedEye = new EyeIcon(false);
        Icon openEye = new EyeIcon(true);

        JToggleButton toggleBtn = new JToggleButton("Göster", closedEye);
        toggleBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        toggleBtn.setBackground(Theme.NEUTRAL_BTN);
        toggleBtn.setForeground(Theme.TEXT_PRIMARY);
        toggleBtn.setFocusPainted(false);
        toggleBtn.setOpaque(true);
        toggleBtn.setContentAreaFilled(true);
        toggleBtn.setBorderPainted(false);
        toggleBtn.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        toggleBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggleBtn.setToolTipText("Yazdığınızı görmek veya gizlemek için tıklayın");

        toggleBtn.addActionListener(e -> {
            if (toggleBtn.isSelected()) {
                field.setEchoChar((char) 0);
                toggleBtn.setIcon(openEye);
                toggleBtn.setText("Gizle");
                toggleBtn.setBackground(Theme.BG_HEADER);
            } else {
                field.setEchoChar(MASK_CHAR);
                toggleBtn.setIcon(closedEye);
                toggleBtn.setText("Göster");
                toggleBtn.setBackground(Theme.NEUTRAL_BTN);
            }
        });

        JPanel container = new JPanel(new BorderLayout(4, 0));
        container.setBackground(Theme.BG_CARD);
        container.add(field, BorderLayout.CENTER);
        container.add(toggleBtn, BorderLayout.EAST);
        return container;
    }

    /**
     * Tum isletim sistemlerinde ve yazi tiplerinde sorunsuz gorunen vektor goz ikonu.
     * {@code open == false} iken kapali (uzeri cizili) goz, {@code true} iken acik goz cizer.
     */
    private static class EyeIcon implements Icon {
        private final boolean open;

        EyeIcon(boolean open) {
            this.open = open;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.TEXT_PRIMARY);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int w = getIconWidth();
            int h = getIconHeight();

            // Goz dis konturu
            g2.drawArc(x + 1, y + 3, w - 2, h - 6, 0, 180);
            g2.drawArc(x + 1, y + 3, w - 2, h - 6, 180, 180);

            // Goz bebegi
            int pupilSize = 4;
            g2.fillOval(x + (w - pupilSize) / 2, y + (h - pupilSize) / 2, pupilSize, pupilSize);

            // Kapali goz ise capraz cizgi ekle
            if (!open) {
                g2.setColor(Theme.DANGER);
                g2.drawLine(x + 2, y + h - 2, x + w - 2, y + 2);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 16;
        }

        @Override
        public int getIconHeight() {
            return 14;
        }
    }

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Theme.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBackground(Theme.BG_CARD);

        Theme.styleTextField(studentFirstField);
        Theme.styleTextField(studentLastField);

        JPanel studentNoPanel = createSecretFieldPanel(studentNoField, "10 haneli öğrenci numaranızı girin");

        form.add(Theme.createLabel("Öğrenci Numarası (10 Hane):"));
        form.add(studentNoPanel);
        form.add(Theme.createLabel("Öğrenci Adı:"));
        form.add(studentFirstField);
        form.add(Theme.createLabel("Öğrenci Soyadı:"));
        form.add(studentLastField);

        savedStudentInfoLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        savedStudentInfoLabel.setForeground(Theme.SUCCESS);
        form.add(new JLabel(""));
        form.add(savedStudentInfoLabel);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(Theme.BG_CARD);

        JButton clearSavedBtn = new JButton("Farklı Öğrenci");
        Theme.styleButton(clearSavedBtn, Theme.NEUTRAL_BTN, Theme.TEXT_PRIMARY);
        clearSavedBtn.addActionListener(e -> {
            SessionStorage.clearSavedStudent();
            studentNoField.setText("");
            studentFirstField.setText("");
            studentLastField.setText("");
            savedStudentInfoLabel.setText("Kayıtlı öğrenci bilgisi temizlendi.");
        });

        JButton loginBtn = new JButton("Öğrenci Girişi Yap");
        Theme.styleButton(loginBtn, Theme.PRIMARY, Color.WHITE);
        loginBtn.addActionListener(e -> handleStudentLogin());

        btnPanel.add(clearSavedBtn);
        btnPanel.add(loginBtn);

        panel.add(form, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createTeacherPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Theme.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBackground(Theme.BG_CARD);

        Theme.styleTextField(teacherFirstField);
        Theme.styleTextField(teacherLastField);

        JPanel teacherIdPanel = createSecretFieldPanel(teacherIdField, "6 haneli öğretmen ID girin (Örn: 123456)");

        form.add(Theme.createLabel("Öğretmen ID (6 Hane):"));
        form.add(teacherIdPanel);
        form.add(Theme.createLabel("Öğretmen Adı:"));
        form.add(teacherFirstField);
        form.add(Theme.createLabel("Öğretmen Soyadı:"));
        form.add(teacherLastField);

        JLabel info = new JLabel("Not: Öğrenci numarası ile öğretmen girişi yapılamaz.");
        info.setFont(new Font("SansSerif", Font.ITALIC, 11));
        info.setForeground(Theme.TEXT_MUTED);
        form.add(new JLabel(""));
        form.add(info);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(Theme.BG_CARD);

        JButton loginBtn = new JButton("Öğretmen Girişi Yap");
        Theme.styleButton(loginBtn, Theme.SUCCESS, Color.WHITE);
        loginBtn.addActionListener(e -> handleTeacherLogin());
        btnPanel.add(loginBtn);

        panel.add(form, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Theme.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 12));
        form.setBackground(Theme.BG_CARD);

        Theme.styleTextField(adminUserField);
        JPanel adminPassPanel = createSecretFieldPanel(adminPassField, "Admin şifresini girin");

        form.add(Theme.createLabel("Admin Kullanıcı Adı:"));
        form.add(adminUserField);
        form.add(Theme.createLabel("Admin Şifre:"));
        form.add(adminPassPanel);

        JLabel hint = new JLabel("Varsayılan: admin / admin123");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setForeground(Theme.TEXT_MUTED);
        form.add(new JLabel(""));
        form.add(hint);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(Theme.BG_CARD);

        JButton loginBtn = new JButton("Admin Girişi Yap");
        Theme.styleButton(loginBtn, Theme.ACCENT, Color.WHITE);
        loginBtn.addActionListener(e -> handleAdminLogin());
        btnPanel.add(loginBtn);

        panel.add(form, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void prefillSavedStudent() {
        Optional<UserSession> saved = SessionStorage.loadSavedStudent();
        if (saved.isPresent()) {
            UserSession s = saved.get();
            studentNoField.setText(s.getUserId());
            studentFirstField.setText(s.getFirstName());
            studentLastField.setText(s.getLastName());
            savedStudentInfoLabel.setText("Önceki giriş bilgileriniz otomatik yüklendi.");
        }
    }

    private void handleStudentLogin() {
        String studentNo = new String(studentNoField.getPassword()).trim();
        String firstName = studentFirstField.getText().trim();
        String lastName = studentLastField.getText().trim();

        try {
            ValidationService.validateStudentLogin(studentNo, firstName, lastName);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Geçersiz Bilgi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            userRepository.saveOrUpdateStudent(studentNo, firstName, lastName);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Veritabanına kayıt sırasında uyarı oluştu (yerel oturum yine de kaydedildi):\n" + ex.getMessage(),
                    "Veritabanı Uyarısı",
                    JOptionPane.WARNING_MESSAGE
            );
        }

        SessionStorage.saveStudent(studentNo, firstName, lastName);
        openMainFrame(new UserSession(UserRole.STUDENT, studentNo, firstName, lastName));
    }

    private void handleTeacherLogin() {
        String teacherId = new String(teacherIdField.getPassword()).trim();
        String firstName = teacherFirstField.getText().trim();
        String lastName = teacherLastField.getText().trim();

        try {
            ValidationService.validateTeacherLogin(teacherId, firstName, lastName);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erişim Engellendi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            userRepository.saveOrUpdateTeacher(teacherId, firstName, lastName);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Öğretmen kaydı sırasında veritabanı uyarısı:\n" + ex.getMessage(),
                    "Veritabanı Uyarısı",
                    JOptionPane.WARNING_MESSAGE
            );
        }

        openMainFrame(new UserSession(UserRole.TEACHER, teacherId, firstName, lastName));
    }

    private void handleAdminLogin() {
        String user = adminUserField.getText().trim();
        String pass = new String(adminPassField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kullanıcı adı ve şifre boş bırakılamaz.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Optional<UserSession> adminSession = userRepository.authenticateAdmin(user, pass);
            if (adminSession.isPresent()) {
                openMainFrame(adminSession.get());
                return;
            }
            JOptionPane.showMessageDialog(this, "Hatalı admin kullanıcı adı veya şifre!", "Giriş Başarısız", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            if ("admin".equals(user) && "admin123".equals(pass)) {
                openMainFrame(new UserSession(UserRole.ADMIN, "admin", "Sistem", "Yöneticisi"));
            } else {
                JOptionPane.showMessageDialog(this, "Veritabanı hatası: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openMainFrame(UserSession session) {
        QuizFrame quizFrame = new QuizFrame(session, quizService, quizRepository, resultRepository);
        quizFrame.setVisible(true);
        dispose();
    }
}
