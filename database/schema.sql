-- RecallX: Supabase (PostgreSQL) Schema
DROP TABLE IF EXISTS app_info CASCADE;
DROP TABLE IF EXISTS report CASCADE;
DROP TABLE IF EXISTS quiz_result CASCADE;
DROP TABLE IF EXISTS quiz_answer CASCADE;
DROP TABLE IF EXISTS quiz CASCADE;
DROP TABLE IF EXISTS recall_session_question CASCADE;
DROP TABLE IF EXISTS recall_session CASCADE;
DROP TABLE IF EXISTS question CASCADE;
DROP TABLE IF EXISTS topic CASCADE;
DROP TABLE IF EXISTS subject CASCADE;
DROP TABLE IF EXISTS admin CASCADE;
DROP TABLE IF EXISTS student CASCADE;
DROP TABLE IF EXISTS users CASCADE;

CREATE TABLE users (
    user_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    account_status VARCHAR(15) NOT NULL DEFAULT 'Active' CHECK (account_status IN ('Active', 'Deactivated')),
    date_registered TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_login TIMESTAMPTZ NULL
);

CREATE TABLE student (
    user_id INT PRIMARY KEY REFERENCES users(user_id) ON DELETE CASCADE,
    course VARCHAR(100) NOT NULL
);

CREATE TABLE admin (
    user_id INT PRIMARY KEY REFERENCES users(user_id) ON DELETE CASCADE,
    admin_role VARCHAR(50) NOT NULL DEFAULT 'Administrator'
);

CREATE TABLE subject (
    subject_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id INT NOT NULL REFERENCES student(user_id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255) NULL
);

CREATE TABLE topic (
    topic_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    subject_id INT NOT NULL REFERENCES subject(subject_id) ON DELETE CASCADE,
    title VARCHAR(100) NOT NULL
);

CREATE TABLE question (
    question_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    topic_id INT NOT NULL REFERENCES topic(topic_id) ON DELETE CASCADE,
    question_text TEXT NOT NULL,
    answer TEXT NOT NULL,
    difficulty VARCHAR(10) NOT NULL CHECK (difficulty IN ('Easy', 'Medium', 'Hard')),
    recall_status VARCHAR(15) NULL CHECK (recall_status IN ('Remembered', 'Needs Review')),
    date_created TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE recall_session (
    session_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id INT NOT NULL REFERENCES student(user_id) ON DELETE CASCADE,
    date_started TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    remembered_count INT NOT NULL DEFAULT 0,
    review_count INT NOT NULL DEFAULT 0
);

CREATE TABLE recall_session_question (
    session_id INT NOT NULL REFERENCES recall_session(session_id) ON DELETE CASCADE,
    question_id INT NOT NULL REFERENCES question(question_id) ON DELETE CASCADE,
    result VARCHAR(15) NOT NULL CHECK (result IN ('Remembered', 'Needs Review')),
    PRIMARY KEY (session_id, question_id)
);

CREATE TABLE quiz (
    quiz_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id INT NOT NULL REFERENCES student(user_id) ON DELETE CASCADE,
    subject_id INT NOT NULL REFERENCES subject(subject_id) ON DELETE CASCADE,
    date_taken TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE quiz_answer (
    answer_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    quiz_id INT NOT NULL REFERENCES quiz(quiz_id) ON DELETE CASCADE,
    question_id INT NULL REFERENCES question(question_id) ON DELETE SET NULL,
    submitted_answer TEXT NOT NULL,
    is_correct BOOLEAN NOT NULL
);

CREATE TABLE quiz_result (
    result_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    quiz_id INT NOT NULL UNIQUE REFERENCES quiz(quiz_id) ON DELETE CASCADE,
    score INT NOT NULL,
    total_items INT NOT NULL,
    percentage INT NOT NULL,
    date_saved TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE report (
    report_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    question_id INT NULL REFERENCES question(question_id) ON DELETE SET NULL,
    student_id INT NOT NULL REFERENCES student(user_id) ON DELETE CASCADE,
    reviewed_by INT NULL REFERENCES admin(user_id) ON DELETE SET NULL,
    reason VARCHAR(255) NOT NULL,
    question_snapshot TEXT NOT NULL,
    date_reported TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    status VARCHAR(10) NOT NULL DEFAULT 'Pending' CHECK (status IN ('Pending', 'Dismissed', 'Resolved')),
    date_reviewed TIMESTAMPTZ NULL
);

CREATE TABLE app_info (
    info_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    admin_id INT NULL REFERENCES admin(user_id) ON DELETE SET NULL,
    info_type VARCHAR(20) NOT NULL UNIQUE CHECK (info_type IN ('About', 'Help', 'Announcement', 'Contact')),
    title VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    last_updated TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO users (full_name, email, password, account_status)
VALUES
    ('System Administrator', 'admin@recallx.com', 'admin123', 'Active'),
    ('Maria Santos', 'maria@email.com', 'password123', 'Active');

INSERT INTO admin (user_id, admin_role) VALUES (1, 'Administrator');
INSERT INTO student (user_id, course) VALUES (2, 'BSIT');

INSERT INTO subject (student_id, name, description)
VALUES
    (2, 'Object-Oriented Programming 2', 'Java and OOP principles'),
    (2, 'Data Analytics 1', 'Cleaning, statistics, charts');

INSERT INTO topic (subject_id, title)
VALUES
    (1, 'Classes and Objects'),
    (1, 'Inheritance'),
    (1, 'Exception Handling'),
    (2, 'Linear Regression');

INSERT INTO question (topic_id, question_text, answer, difficulty, recall_status)
VALUES
    (1, 'What is encapsulation in OOP?', 'Bundling data and methods in a class', 'Medium', 'Remembered'),
    (2, 'Which keyword is used to inherit a class in Java?', 'extends', 'Easy', 'Remembered'),
    (3, 'What does the finally block do?', 'Runs whether or not an exception occurs', 'Medium', 'Needs Review'),
    (4, 'What does R-squared measure?', 'Proportion of variance explained by the model', 'Hard', NULL);

INSERT INTO app_info (admin_id, info_type, title, content)
VALUES
    (1, 'About', 'About RecallX', 'RecallX is an active recall study application that helps students create questions, practice recall, and take quizzes.'),
    (1, 'Help', 'Help / User Guide', '1. Create Subjects & Topics. 2. Add Questions. 3. Use Flashcards, Active Recall, or Take a Quiz to test yourself.'),
    (1, 'Announcement', 'Welcome to RecallX v1.0', 'Midterm review week is here! Organize your subjects and track your recall progress.'),
    (1, 'Contact', 'Contact Information', 'Support Email: support@recallx.edu.ph | CIT-U CCS');
