# QuizFlow v2 - Sınav ve Not Yönetim Sistemi

Java Swing, JDBC, MySQL, OpenPDF ve JUnit 5 kullanılarak geliştirilmiş rol tabanlı quiz uygulaması.

## Özellikler
- **3 Rol Destekli Giriş (`LoginFrame`)**:
  - **Öğrenci Girişi:** 10 haneli öğrenci numarası + ad + soyad. Giriş sonrası bilgiler kaydedilir (`students` tablosu + yerel oturum), sonraki girişlerde otomatik doldurulur.
  - **Öğretmen Girişi:** 6 haneli öğretmen ID + ad + soyad. 10 haneli öğrenci numarası ile öğretmen girişi engellenir.
  - **Admin Girişi:** Kullanıcı adı ve şifre (varsayılan: `admin` / `admin123`).
- **Sınav Akışı (`QuizFrame`)**:
  - Sınav başladıktan sonra **Sınavı Başlat** butonu devre dışı kalır.
  - Şık seçildiğinde cevap anında kilitlenir (değiştirilemez) ve otomatik olarak sonraki soruya geçilir.
- **Veritabanına Girmeden Soru Yönetimi (`QuestionManagerDialog`)**: Öğretmen ve Admin rollerinde arayüzden soru ekleme, güncelleme ve silme.
- **Not Ekleme ve Gösterme (`GradesDialog`)**: Öğretmen/Admin tüm notları görüp not ve açıklama ekleyebilir; öğrenci yalnızca kendi notlarını görebilir.
- **PDF Aktarma (`PdfExporter`)**: Hem sınav sonuç özeti hem de not raporları Türkçe karakter destekli PDF olarak dışa aktarılabilir.
- **Göz Yormayan Arayüz (`Theme`)**: Yumuşak açık gri-mavi tonlu düşük kontrastlı tema.

## Kurulum
1. MySQL / phpMyAdmin üzerinde `src/main/resources/db/schema.sql` ve `src/main/resources/db/seed.sql` dosyalarını çalıştırın.
2. IntelliJ IDEA ile `QuizFlow/pom.xml` dosyasını açıp Maven bağımlılıklarını yükleyin.
3. `org.example.Main` sınıfını çalıştırın.
4. Testler için: `mvn clean test`
