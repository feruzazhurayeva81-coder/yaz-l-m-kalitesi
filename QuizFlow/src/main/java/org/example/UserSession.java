package org.example;

/**
 * Giris yapmis aktif kullanicinin oturum bilgilerini tutar.
 */
public class UserSession {
    private final UserRole role;
    private final String userId;
    private final String firstName;
    private final String lastName;

    /**
     * Yeni bir kullanici oturumu olusturur.
     *
     * @param role      kullanici rolu
     * @param userId    ogrenci no (10 hane), ogretmen ID (6 hane) veya admin kullanici adi
     * @param firstName ad
     * @param lastName  soyad
     */
    public UserSession(UserRole role, String userId, String firstName, String lastName) {
        this.role = role;
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public UserRole getRole() {
        return role;
    }

    public String getUserId() {
        return userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    /** @return ad ve soyadin birlesik hali */
    public String getFullName() {
        return (firstName + " " + lastName).trim();
    }
}
