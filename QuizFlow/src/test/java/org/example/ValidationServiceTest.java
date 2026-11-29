package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 6 haneli ogretmen ID, 10 haneli ogrenci numarasi ve ogrenci numarasi ile
 * ogretmen girisinin engellenmesi kurallarini dogrulayan birim testleri.
 */
class ValidationServiceTest {

    @Test
    void shouldAcceptValid10DigitStudentNumber() {
        assertTrue(ValidationService.isValidStudentNumber("2026000001"));
        assertDoesNotThrow(() -> ValidationService.validateStudentLogin("2026000001", "Ali", "Kaya"));
    }

    @Test
    void shouldRejectInvalidStudentNumbers() {
        assertFalse(ValidationService.isValidStudentNumber("123456"));
        assertFalse(ValidationService.isValidStudentNumber("123456789A"));
        assertThrows(IllegalArgumentException.class,
                () -> ValidationService.validateStudentLogin("123456", "Ali", "Kaya"));
    }

    @Test
    void shouldAcceptValid6DigitTeacherId() {
        assertTrue(ValidationService.isValidTeacherId("123456"));
        assertDoesNotThrow(() -> ValidationService.validateTeacherLogin("123456", "Ahmet", "Yılmaz"));
    }

    @Test
    void shouldBlockStudentNumberOnTeacherLogin() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ValidationService.validateTeacherLogin("2026000001", "Ali", "Kaya"));
        assertTrue(ex.getMessage().contains("Öğrenci numarası"));
    }

    @Test
    void shouldRejectNon6DigitTeacherId() {
        assertThrows(IllegalArgumentException.class,
                () -> ValidationService.validateTeacherLogin("12345", "Ahmet", "Yılmaz"));
        assertThrows(IllegalArgumentException.class,
                () -> ValidationService.validateTeacherLogin("1234567", "Ahmet", "Yılmaz"));
    }
}
