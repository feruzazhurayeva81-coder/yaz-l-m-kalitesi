package org.example;

/**
 * Ogrenci numarasi (10 hane), ogretmen ID (6 hane) ve giris alanlari icin
 * dogrulama kurallarini yoneten sinif.
 */
public final class ValidationService {

    private ValidationService() {
    }

    /**
     * Ogrenci numarasinin tam olarak 10 haneli rakamlardan olusup olusmadigini kontrol eder.
     *
     * @param studentNumber kontrol edilecek ogrenci numarasi
     * @return gecerliyse {@code true}
     */
    public static boolean isValidStudentNumber(String studentNumber) {
        return studentNumber != null && studentNumber.trim().matches("^\\d{10}$");
    }

    /**
     * Ogretmen ID degerinin tam olarak 6 haneli rakamlardan olusup olusmadigini kontrol eder.
     *
     * @param teacherId kontrol edilecek ogretmen ID
     * @return gecerliyse {@code true}
     */
    public static boolean isValidTeacherId(String teacherId) {
        return teacherId != null && teacherId.trim().matches("^\\d{6}$");
    }

    /**
     * Ogrenci giris bilgilerini dogrular.
     *
     * @param studentNumber 10 haneli ogrenci numarasi
     * @param firstName     ogrenci adi
     * @param lastName      ogrenci soyadi
     * @throws IllegalArgumentException alanlar bos veya ogrenci numarasi 10 haneli degilse
     */
    public static void validateStudentLogin(String studentNumber, String firstName, String lastName) {
        if (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Lütfen öğrenci adı ve soyadını eksiksiz girin.");
        }
        if (!isValidStudentNumber(studentNumber)) {
            throw new IllegalArgumentException("Öğrenci numarası tam olarak 10 haneli rakamlardan oluşmalıdır.");
        }
    }

    /**
     * Ogretmen giris bilgilerini dogrular.
     * 10 haneli ogrenci numarasi ile ogretmen girisi yapilmasini acikca engeller.
     *
     * @param teacherId 6 haneli ogretmen ID
     * @param firstName ogretmen adi
     * @param lastName  ogretmen soyadi
     * @throws IllegalArgumentException ogrenci numarasi girilirse veya ID 6 haneli degilse
     */
    public static void validateTeacherLogin(String teacherId, String firstName, String lastName) {
        if (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Lütfen öğretmen adı ve soyadını eksiksiz girin.");
        }
        String trimmedId = teacherId == null ? "" : teacherId.trim();
        if (isValidStudentNumber(trimmedId)) {
            throw new IllegalArgumentException("Öğrenci numarası (10 haneli) ile öğretmen girişi yapılamaz!");
        }
        if (!isValidTeacherId(trimmedId)) {
            throw new IllegalArgumentException("Öğretmen ID tam olarak 6 haneli rakamlardan oluşmalıdır.");
        }
    }
}
