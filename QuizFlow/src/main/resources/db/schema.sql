-- QuizFlow v2 Veritabani Semasi (MySQL)

CREATE DATABASE IF NOT EXISTS quizflow_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE quizflow_db;

CREATE TABLE IF NOT EXISTS students (
    student_number VARCHAR(10) PRIMARY KEY,
    first_name VARCHAR(60) NOT NULL,
    last_name VARCHAR(60) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS teachers (
    teacher_id VARCHAR(6) PRIMARY KEY,
    first_name VARCHAR(60) NOT NULL,
    last_name VARCHAR(60) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS admins (
    username VARCHAR(50) PRIMARY KEY,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS questions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    language VARCHAR(5) NOT NULL,
    department VARCHAR(100) NOT NULL,
    grade INT NOT NULL,
    course VARCHAR(100) NOT NULL,
    question_text TEXT NOT NULL,
    option_a VARCHAR(255) NOT NULL,
    option_b VARCHAR(255) NOT NULL,
    option_c VARCHAR(255) NOT NULL,
    option_d VARCHAR(255) NOT NULL,
    correct_option CHAR(1) NOT NULL,
    CONSTRAINT chk_language CHECK (language IN ('TR', 'EN')),
    CONSTRAINT chk_grade CHECK (grade BETWEEN 1 AND 4),
    CONSTRAINT chk_correct_option CHECK (correct_option IN ('A', 'B', 'C', 'D'))
);

CREATE TABLE IF NOT EXISTS quiz_results (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_number VARCHAR(10) NOT NULL,
    student_name VARCHAR(120) NOT NULL,
    language VARCHAR(5) NOT NULL,
    department VARCHAR(100) NOT NULL,
    grade INT NOT NULL,
    course VARCHAR(100) NOT NULL,
    score INT NOT NULL,
    total_questions INT NOT NULL,
    percentage_score DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    teacher_grade DECIMAL(5,2) NULL,
    teacher_note TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
