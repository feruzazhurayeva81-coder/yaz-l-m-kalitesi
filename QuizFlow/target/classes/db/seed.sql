-- QuizFlow v2 Baslangic Verileri
USE quizflow_db;

INSERT IGNORE INTO admins (username, password, full_name) VALUES
('admin', 'admin123', 'Sistem Yöneticisi');

INSERT IGNORE INTO teachers (teacher_id, first_name, last_name) VALUES
('123456', 'Ahmet', 'Yılmaz');

INSERT IGNORE INTO students (student_number, first_name, last_name) VALUES
('2026000001', 'Ali', 'Kaya');

INSERT INTO questions (language, department, grade, course, question_text, option_a, option_b, option_c, option_d, correct_option) VALUES
('TR', 'Yazılım Mühendisliği', 1, 'Programlamaya Giriş', 'Java dilinde bir sınıftan nesne oluşturmak için hangi anahtar kelime kullanılır?', 'class', 'new', 'static', 'void', 'B'),
('TR', 'Yazılım Mühendisliği', 1, 'Programlamaya Giriş', 'Aşağıdakilerden hangisi Java dilinde ilkel (primitive) bir veri tipidir?', 'String', 'ArrayList', 'int', 'Scanner', 'C'),
('TR', 'Yazılım Mühendisliği', 2, 'Veri Yapıları', 'Yığın (Stack) veri yapısı hangi çalışma prensibine dayanır?', 'FIFO (İlk giren ilk çıkar)', 'LIFO (Son giren ilk çıkar)', 'Rastgele erişim', 'Öncelikli kuyruk', 'B'),
('TR', 'Yazılım Mühendisliği', 2, 'Veri Yapıları', 'İkili arama ağacında (BST) arama işleminin ortalama zaman karmaşıklığı nedir?', 'O(1)', 'O(log n)', 'O(n^2)', 'O(2^n)', 'B'),
('TR', 'Yazılım Mühendisliği', 2, 'Veritabanı', 'İlişkisel veritabanlarında her satırı benzersiz olarak tanımlayan anahtar hangisidir?', 'Foreign Key', 'Primary Key', 'Index', 'Trigger', 'B'),
('TR', 'Yazılım Mühendisliği', 2, 'Veritabanı', 'SQL dilinde tablodan veri sorgulamak için hangi komut kullanılır?', 'INSERT', 'UPDATE', 'SELECT', 'DELETE', 'C'),
('TR', 'Yazılım Mühendisliği', 3, 'Yazılım Kalitesi', 'JUnit 5 kütüphanesinde bir test metodunu işaretlemek için hangi anotasyon kullanılır?', '@Run', '@Test', '@Check', '@Verify', 'B'),
('TR', 'Yazılım Mühendisliği', 3, 'Yazılım Kalitesi', 'Kod kapsamı (Code Coverage) ölçümü için Java Maven projelerinde sıklıkla hangi araç kullanılır?', 'JaCoCo', 'XAMPP', 'Swing', 'JDBC', 'A'),
('TR', 'Yazılım Mühendisliği', 3, 'Yazılım Kalitesi', 'SQA (Software Quality Assurance) sürecinin temel amacı nedir?', 'Yalnızca arayüz tasarlamak', 'Yazılım ürün ve süreç kalitesini sistematik olarak güvence altına almak', 'Veritabanı yedeği almak', 'Sadece kod derlemek', 'B'),
('TR', 'Bilgisayar Mühendisliği', 2, 'Algoritmalar', 'Merge Sort algoritmasının en kötü durum (worst-case) zaman karmaşıklığı nedir?', 'O(n)', 'O(n log n)', 'O(n^2)', 'O(log n)', 'B'),
('TR', 'Bilgisayar Mühendisliği', 3, 'İşletim Sistemleri', 'Birden fazla sürecin birbirinin tuttuğu kaynakları beklemesi sonucu oluşan kilitlenme durumuna ne ad verilir?', 'Paging', 'Deadlock', 'Scheduling', 'Caching', 'B'),

('EN', 'Software Engineering', 1, 'Intro to Programming', 'Which keyword is used to create an object from a class in Java?', 'class', 'new', 'static', 'return', 'B'),
('EN', 'Software Engineering', 2, 'Data Structures', 'Which principle does a Stack data structure follow?', 'FIFO', 'LIFO', 'Random Access', 'Priority', 'B'),
('EN', 'Software Engineering', 2, 'Database Systems', 'Which SQL command is used to retrieve records from a table?', 'INSERT', 'DELETE', 'SELECT', 'DROP', 'C'),
('EN', 'Software Engineering', 3, 'Software Quality', 'Which annotation marks a test method in JUnit 5?', '@Test', '@Main', '@Unit', '@Assert', 'A'),
('EN', 'Software Engineering', 3, 'Software Quality', 'Which Maven plugin is commonly used to measure Java code coverage?', 'JaCoCo', 'Tomcat', 'Hibernate', 'Bootstrap', 'A'),
('EN', 'Computer Engineering', 2, 'Algorithms', 'What is the worst-case time complexity of Merge Sort?', 'O(n)', 'O(n log n)', 'O(n^2)', 'O(1)', 'B'),
('EN', 'Computer Engineering', 3, 'Operating Systems', 'What is the situation where processes wait indefinitely for resources held by each other?', 'Thrashing', 'Deadlock', 'Fragmentation', 'Spooling', 'B');
