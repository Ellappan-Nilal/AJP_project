-- ====================================================================
-- DailyDiary - Database Creation and Schema Script
-- Database: MySQL 8.x
-- ====================================================================

CREATE DATABASE IF NOT EXISTS daily_diary
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE daily_diary;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS diary_entries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    content TEXT NOT NULL,
    mood VARCHAR(30) NOT NULL DEFAULT 'Neutral',
    entry_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_diary_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    KEY idx_diary_user_date (user_id, entry_date),
    KEY idx_diary_user_mood (user_id, mood),
    KEY idx_diary_user_title (user_id, title)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO users (name, email, password_hash, created_at)
VALUES ('Demo User', 'demo@dailydiary.local', '$2a$10$L7JGW1dZwp2Q4k5Z1k3FieT3GvNsPy2.7h3h3XEzhl2zK2b0c0w4O', NOW())
ON DUPLICATE KEY UPDATE email = email;

INSERT INTO diary_entries (user_id, title, content, mood, entry_date, created_at, updated_at)
VALUES
(1, 'First Day at Work', 'Started my new job today as a software engineer. The team was super welcoming and I configured my development environment!', 'Excited', '2026-10-15', NOW(), NOW()),
(1, 'Rainy Evening Reflections', 'It poured heavily this evening. Sat by the balcony, sipping filter coffee and reading a novel on design patterns.', 'Neutral', '2026-10-16', NOW(), NOW()),
(1, 'Completed Hibernate Module', 'Finally mastered Hibernate ORM SessionFactory, Entity lifecycle, and HQL queries today! Feeling accomplished.', 'Happy', '2026-10-18', NOW(), NOW())
ON DUPLICATE KEY UPDATE title = VALUES(title);
