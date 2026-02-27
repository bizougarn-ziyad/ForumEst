-- University Forum MySQL schema
-- Run this script in MySQL Workbench or mysql CLI.

CREATE DATABASE IF NOT EXISTS university_forum;
USE university_forum;

CREATE TABLE IF NOT EXISTS students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    card_id VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    first_name VARCHAR(60) NOT NULL,
    last_name VARCHAR(60) NOT NULL,
    school_email VARCHAR(160) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Upgrade path for older students table versions (if table already existed)
SET @first_name_exists := (
    SELECT COUNT(1)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'students'
      AND column_name = 'first_name'
);
SET @add_first_name_sql := IF(@first_name_exists = 0,
    'ALTER TABLE students ADD COLUMN first_name VARCHAR(60) NULL AFTER full_name',
    'SELECT 1');
PREPARE stmt_first_name FROM @add_first_name_sql;
EXECUTE stmt_first_name;
DEALLOCATE PREPARE stmt_first_name;

SET @last_name_exists := (
    SELECT COUNT(1)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'students'
      AND column_name = 'last_name'
);
SET @add_last_name_sql := IF(@last_name_exists = 0,
    'ALTER TABLE students ADD COLUMN last_name VARCHAR(60) NULL AFTER first_name',
    'SELECT 1');
PREPARE stmt_last_name FROM @add_last_name_sql;
EXECUTE stmt_last_name;
DEALLOCATE PREPARE stmt_last_name;

SET @school_email_exists := (
    SELECT COUNT(1)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'students'
      AND column_name = 'school_email'
);
SET @add_school_email_sql := IF(@school_email_exists = 0,
    'ALTER TABLE students ADD COLUMN school_email VARCHAR(160) NULL AFTER last_name',
    'SELECT 1');
PREPARE stmt_school_email FROM @add_school_email_sql;
EXECUTE stmt_school_email;
DEALLOCATE PREPARE stmt_school_email;

UPDATE students
SET first_name = COALESCE(NULLIF(first_name, ''), SUBSTRING_INDEX(full_name, ' ', 1))
WHERE first_name IS NULL OR first_name = '';

UPDATE students
SET last_name = COALESCE(NULLIF(last_name, ''),
    TRIM(SUBSTRING(full_name, LENGTH(SUBSTRING_INDEX(full_name, ' ', 1)) + 1)))
WHERE last_name IS NULL OR last_name = '';

UPDATE students
SET last_name = 'Student'
WHERE last_name IS NULL OR last_name = '';

UPDATE students
SET school_email = LOWER(CONCAT(card_id, '@university.edu'))
WHERE school_email IS NULL OR school_email = '';

ALTER TABLE students MODIFY COLUMN first_name VARCHAR(60) NOT NULL;
ALTER TABLE students MODIFY COLUMN last_name VARCHAR(60) NOT NULL;
ALTER TABLE students MODIFY COLUMN school_email VARCHAR(160) NOT NULL;

SET @school_email_index_exists := (
    SELECT COUNT(1)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'students'
      AND index_name = 'uq_students_school_email'
);
SET @create_school_email_index_sql := IF(@school_email_index_exists = 0,
    'ALTER TABLE students ADD UNIQUE KEY uq_students_school_email (school_email)',
    'SELECT 1');
PREPARE stmt FROM @create_school_email_index_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS modules (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS threads (
    id INT AUTO_INCREMENT PRIMARY KEY,
    module_id INT NOT NULL,
    student_id INT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_threads_module
        FOREIGN KEY (module_id) REFERENCES modules(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_threads_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS replies (
    id INT AUTO_INCREMENT PRIMARY KEY,
    thread_id INT NOT NULL,
    parent_reply_id INT NULL,
    student_id INT NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_replies_thread
        FOREIGN KEY (thread_id) REFERENCES threads(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_replies_parent_reply
        FOREIGN KEY (parent_reply_id) REFERENCES replies(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_replies_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE CASCADE
);

-- Upgrade path for older replies table versions
SET @parent_reply_exists := (
    SELECT COUNT(1)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'replies'
      AND column_name = 'parent_reply_id'
);
SET @add_parent_reply_sql := IF(@parent_reply_exists = 0,
    'ALTER TABLE replies ADD COLUMN parent_reply_id INT NULL AFTER thread_id',
    'SELECT 1');
PREPARE stmt_parent_reply FROM @add_parent_reply_sql;
EXECUTE stmt_parent_reply;
DEALLOCATE PREPARE stmt_parent_reply;

SET @parent_reply_index_exists := (
    SELECT COUNT(1)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'replies'
      AND column_name = 'parent_reply_id'
);
SET @add_parent_reply_index_sql := IF(@parent_reply_index_exists = 0,
    'CREATE INDEX idx_replies_parent_reply ON replies(parent_reply_id)',
    'SELECT 1');
PREPARE stmt_parent_reply_idx FROM @add_parent_reply_index_sql;
EXECUTE stmt_parent_reply_idx;
DEALLOCATE PREPARE stmt_parent_reply_idx;

SET @parent_reply_fk_exists := (
    SELECT COUNT(1)
    FROM information_schema.table_constraints
    WHERE table_schema = DATABASE()
      AND table_name = 'replies'
      AND constraint_name = 'fk_replies_parent_reply'
      AND constraint_type = 'FOREIGN KEY'
);
SET @add_parent_reply_fk_sql := IF(@parent_reply_fk_exists = 0,
    'ALTER TABLE replies ADD CONSTRAINT fk_replies_parent_reply FOREIGN KEY (parent_reply_id) REFERENCES replies(id) ON DELETE CASCADE',
    'SELECT 1');
PREPARE stmt_parent_reply_fk FROM @add_parent_reply_fk_sql;
EXECUTE stmt_parent_reply_fk;
DEALLOCATE PREPARE stmt_parent_reply_fk;

-- Seed module groups
INSERT INTO modules (name, description) VALUES
('AI', 'Artificial Intelligence topics and assignments'),
('Python', 'Python coding discussions'),
('C', 'C programming concepts and lab support'),
('Databases', 'SQL, design, and DBMS course discussions'),
('Java', 'Java fundamentals and OOP discussions'),
('Web Development', 'HTML, CSS, JS, Servlet, and JSP topics')
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- Sample students (plain passwords for demo only)
INSERT INTO students (card_id, full_name, first_name, last_name, school_email, password) VALUES
('S10001', 'Alice Johnson', 'Alice', 'Johnson', 'alice.johnson@university.edu', 'pass123'),
('S10002', 'Omar Hassan', 'Omar', 'Hassan', 'omar.hassan@university.edu', 'pass123'),
('S10003', 'Mina Adel', 'Mina', 'Adel', 'mina.adel@university.edu', 'pass123')
ON DUPLICATE KEY UPDATE
    full_name = VALUES(full_name),
    first_name = VALUES(first_name),
    last_name = VALUES(last_name),
    school_email = VALUES(school_email),
    password = VALUES(password);
