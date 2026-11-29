package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * QuizFlow uygulamasi icin MySQL veritabani baglantisini yoneten yardimci sinif.
 */
public class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/quizflow_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private DBConnection() {
    }

    /**
     * Aktif bir JDBC baglantisi dondurur.
     *
     * @return MySQL veritabani baglantisi
     * @throws SQLException baglanti kurulamazsa firlatilir
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC sürücüsü bulunamadı: " + e.getMessage(), e);
        }

        String url = getConfig("QUIZFLOW_DB_URL", DEFAULT_URL);
        String user = getConfig("QUIZFLOW_DB_USER", DEFAULT_USER);
        String password = getConfig("QUIZFLOW_DB_PASSWORD", DEFAULT_PASSWORD);

        return DriverManager.getConnection(url, user, password);
    }

    private static String getConfig(String envKey, String defaultValue) {
        String value = System.getenv(envKey);
        return (value != null && !value.isBlank()) ? value : defaultValue;
    }
}
