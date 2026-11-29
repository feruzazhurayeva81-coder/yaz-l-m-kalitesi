# Sınıf Diyagramı ve Veri Katmanı Teknik Dokümanı

## 1. Veri Katmanı ve Model Sınıfları
- **`DBConnection`**: MySQL (`quizflow_db`) veritabanı bağlantısını yöneten merkezi bağlantı sınıfıdır.
- **`Question`**: Sınav sorularının kimlik, soru metni, şıklar ve doğru cevap alanlarını tutan model sınıfıdır.
- **`QuizResult`**: Öğrencilerin sınav sonuçlarını ve puan bilgilerini tutan model sınıfıdır.
- **`QuizRepository`**: Soruların veritabanından okunması, eklenmesi ve güncellenmesi işlemlerini yürütür.
- **`QuizResultRepository`**: Sınav sonuçlarının veritabanına kaydedilmesini ve sorgulanmasını sağlar.
- **`UserRepository`**: Kullanıcı (öğrenci, öğretmen, yönetici) doğrulama ve veri erişim işlemlerini yönetir.

## 2. Sınıf İlişkileri (Özet Diyagram)
```text
[QuizFrame / LoginFrame]
          │
          ▼
    [QuizService] ──► [ValidationService]
          │
          ├──► [QuizRepository] ──────► [Question]
          ├──► [QuizResultRepository] ► [QuizResult]
          └──► [UserRepository]
                     │
                     ▼
              [DBConnection] ─────────► (MySQL: quizflow_db)
