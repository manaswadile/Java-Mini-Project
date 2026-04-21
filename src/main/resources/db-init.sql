-- ============================================================
-- E-Learning Platform - Database Initialization Script
-- Run this ONCE before starting the application if you prefer
-- manual setup. The JPA (Hibernate) will auto-create tables.
-- ============================================================

-- Create database (if not done via application.properties)
CREATE DATABASE IF NOT EXISTS elearning_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE elearning_db;

-- ============================================================
-- Sample Data: Insert after running the Spring Boot app ONCE
-- (Tables are auto-created by Hibernate with ddl-auto=update)
-- ============================================================

-- NOTE: The DataInitializer.java bean auto-creates:
--   - ROLE_ADMIN, ROLE_STUDENT roles
--   - Default admin user: admin / admin123 (BCrypt hashed)
-- So you only need to add sample courses/lessons below.

-- ============================================================
-- Sample Courses (Run after app starts and admin user is seeded)
-- Replace '1' with the actual admin user ID from your DB.
-- ============================================================

/*
INSERT INTO courses (title, description, category, level, active, created_at, created_by_id)
VALUES
  ('Basic Mathematics', 'Learn fractions, decimals and basic algebra for Class 6-8', 'Math', 'BEGINNER', 1, NOW(), 1),
  ('General Science Fundamentals', 'Physics, Chemistry and Biology basics for rural students', 'Science', 'BEGINNER', 1, NOW(), 1),
  ('English Grammar & Writing', 'Improve your English reading and writing skills', 'Language', 'BEGINNER', 1, NOW(), 1),
  ('Introduction to Computers', 'Learn MS Office, Internet basics and digital literacy', 'Computer', 'BEGINNER', 1, NOW(), 1),
  ('Indian History and Civics', 'Learn about Indian independence, Constitution and government', 'Social Studies', 'INTERMEDIATE', 1, NOW(), 1);

-- Sample Lessons for Course 1 (Basic Mathematics)
INSERT INTO lessons (title, description, video_url, duration_minutes, lesson_order, course_id)
VALUES
  ('Introduction to Fractions', 'Understanding numerator and denominator', 'https://www.youtube.com/embed/n0FZhQ_GkKw', 15, 1, 1),
  ('Adding and Subtracting Fractions', 'Step-by-step fraction addition', 'https://www.youtube.com/embed/52ZlXsFJULI', 20, 2, 1),
  ('Multiplication of Fractions', 'Multiply fractions the easy way', 'https://www.youtube.com/embed/W0un69hifPc', 18, 3, 1);

-- Sample Quiz for Course 1
INSERT INTO quizzes (title, description, time_limit_minutes, passing_percentage, course_id)
VALUES ('Fractions Quiz', 'Test your knowledge of fractions', 15, 50, 1);

-- Sample Questions for Quiz 1
INSERT INTO questions (question_text, option_a, option_b, option_c, option_d, correct_answer, marks, quiz_id)
VALUES
  ('What is 1/2 + 1/4?', '1/6', '3/4', '2/6', '1/3', 'B', 1, 1),
  ('What is the numerator in the fraction 3/5?', '5', '3', '8', '2', 'B', 1, 1),
  ('Which fraction is the smallest?', '3/4', '1/2', '2/3', '1/4', 'D', 1, 1);
*/

-- ============================================================
-- Useful Report Queries (for testing JDBC PreparedStatement)
-- ============================================================

-- View all enrolled students with their course:
-- SELECT u.full_name, u.email, c.title AS course, e.progress_percentage, e.completed
-- FROM enrollments e
-- JOIN users u ON e.user_id = u.id
-- JOIN courses c ON e.course_id = c.id;

-- View quiz results with scores:
-- SELECT u.full_name, q.title AS quiz, r.score, r.total_marks, r.percentage, r.passed
-- FROM results r
-- JOIN users u ON r.user_id = u.id
-- JOIN quizzes q ON r.quiz_id = q.id
-- ORDER BY r.percentage DESC;
