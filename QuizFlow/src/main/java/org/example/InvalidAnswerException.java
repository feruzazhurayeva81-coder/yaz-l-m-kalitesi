package org.example;

/**
 * Gecersiz, bos veya null cevap verildiginde firlatilan ozel istisna sinifi.
 */
public class InvalidAnswerException extends IllegalArgumentException {

    public InvalidAnswerException(String message) {
        super(message);
    }
}
