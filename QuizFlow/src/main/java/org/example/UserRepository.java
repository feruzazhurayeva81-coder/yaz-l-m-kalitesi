package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Ogrenci, ogretmen ve admin hesaplarinin veritabani kayit ve dogrulama islemlerini yonetir.
 */
public class UserRepository {

    /**
     * Ogrenciyi veritabanina kaydeder; zaten varsa ad/soyad bilgilerini gunceller.
     *
     * @param studentNumber 10 haneli ogrenci numarasi
     * @param firstName     ad
     * @param lastName      soyad
     * @throws SQLException veritabani hatasi olusursa
     */
    public void saveOrUpdateStudent(String studentNumber, String firstName, String lastName) throws SQLException {
        String sql = "INSERT INTO students (student_number, first_name, last_name) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE first_name = VALUES(first_name), last_name = VALUES(last_name)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentNumber.trim());
            ps.setString(2, firstName.trim());
            ps.setString(3, lastName.trim());
            ps.executeUpdate();
        }
    }

    /**
     * Ogrenci numarasina gore kayitli ogrenciyi getirir.
     *
     * @param studentNumber 10 haneli ogrenci numarasi
     * @return kayit varsa UserSession
     * @throws SQLException veritabani hatasi olusursa
     */
    public Optional<UserSession> findStudentByNumber(String studentNumber) throws SQLException {
        String sql = "SELECT student_number, first_name, last_name FROM students WHERE student_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new UserSession(
                            UserRole.STUDENT,
                            rs.getString("student_number"),
                            rs.getString("first_name"),
                            rs.getString("last_name")
                    ));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Ogretmeni veritabanina kaydeder veya bilgilerini gunceller.
     *
     * @param teacherId 6 haneli ogretmen ID
     * @param firstName ad
     * @param lastName  soyad
     * @throws SQLException veritabani hatasi olusursa
     */
    public void saveOrUpdateTeacher(String teacherId, String firstName, String lastName) throws SQLException {
        String sql = "INSERT INTO teachers (teacher_id, first_name, last_name) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE first_name = VALUES(first_name), last_name = VALUES(last_name)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, teacherId.trim());
            ps.setString(2, firstName.trim());
            ps.setString(3, lastName.trim());
            ps.executeUpdate();
        }
    }

    /**
     * Admin kullanici adi ve sifresini veritabanindan dogrular.
     *
     * @param username kullanici adi
     * @param password sifre
     * @return dogrulama basariliysa Admin oturumu
     * @throws SQLException veritabani hatasi olusursa
     */
    public Optional<UserSession> authenticateAdmin(String username, String password) throws SQLException {
        String sql = "SELECT username, full_name FROM admins WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new UserSession(
                            UserRole.ADMIN,
                            rs.getString("username"),
                            rs.getString("full_name"),
                            ""
                    ));
                }
            }
        }
        return Optional.empty();
    }
}
