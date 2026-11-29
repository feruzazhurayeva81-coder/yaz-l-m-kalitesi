package org.example;

/**
 * Uygulamadaki kullanici rollerini tanimlar.
 */
public enum UserRole {
    STUDENT("Öğrenci"),
    TEACHER("Öğretmen"),
    ADMIN("Admin");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    /** @return goruntulenecek rol adi */
    public String getDisplayName() {
        return displayName;
    }
}
