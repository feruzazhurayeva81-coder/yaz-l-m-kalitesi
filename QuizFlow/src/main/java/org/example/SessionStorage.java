package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.Properties;

/**
 * Bir ogrenci giris yaptiktan sonra bilgilerini yerel olarak kaydeder;
 * boylece ayni ogrenci her seferinde ad, soyad ve numarasini tekrar girmek zorunda kalmaz.
 */
public final class SessionStorage {

    private static final Path STORAGE_FILE = Paths.get(System.getProperty("user.home"), ".quizflow_student.properties");

    private SessionStorage() {
    }

    /**
     * Ogrenci bilgilerini yerel dosyaya kaydeder.
     *
     * @param studentNumber 10 haneli ogrenci numarasi
     * @param firstName     ogrenci adi
     * @param lastName      ogrenci soyadi
     */
    public static void saveStudent(String studentNumber, String firstName, String lastName) {
        Properties props = new Properties();
        props.setProperty("studentNumber", studentNumber.trim());
        props.setProperty("firstName", firstName.trim());
        props.setProperty("lastName", lastName.trim());

        try (OutputStream out = Files.newOutputStream(STORAGE_FILE)) {
            props.store(out, "QuizFlow Kayitli Ogrenci Oturumu");
        } catch (IOException ignored) {
            // Yerel yazma basarisiz olursa uygulama akisini bozmaz
        }
    }

    /**
     * Daha once kaydedilmis ogrenci oturumunu yukler.
     *
     * @return kayitli ogrenci oturumu varsa Optional icinde doner
     */
    public static Optional<UserSession> loadSavedStudent() {
        if (!Files.exists(STORAGE_FILE)) {
            return Optional.empty();
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(STORAGE_FILE)) {
            props.load(in);
            String no = props.getProperty("studentNumber", "").trim();
            String first = props.getProperty("firstName", "").trim();
            String last = props.getProperty("lastName", "").trim();
            if (ValidationService.isValidStudentNumber(no) && !first.isBlank() && !last.isBlank()) {
                return Optional.of(new UserSession(UserRole.STUDENT, no, first, last));
            }
        } catch (IOException ignored) {
            return Optional.empty();
        }
        return Optional.empty();
    }

    /**
     * Kayitli ogrenci bilgilerini temizler.
     */
    public static void clearSavedStudent() {
        try {
            Files.deleteIfExists(STORAGE_FILE);
        } catch (IOException ignored) {
        }
    }
}
