CREATE DATABASE IF NOT EXISTS student_db;
CREATE DATABASE IF NOT EXISTS course_db;
CREATE DATABASE IF NOT EXISTS marks_db;

USE student_db;
CREATE TABLE IF NOT EXISTS students (
    id BIGINT NOT NULL AUTO_INCREMENT,
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80) NOT NULL,
    email VARCHAR(180) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_students_email UNIQUE (email)
);

USE course_db;
CREATE TABLE IF NOT EXISTS courses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(20) NOT NULL,
    name VARCHAR(120) NOT NULL,
    credits INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_courses_code UNIQUE (code)
);
CREATE TABLE IF NOT EXISTS enrollments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    course_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_course_student UNIQUE (course_id, student_id),
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id) REFERENCES courses (id)
);
CREATE INDEX idx_enrollments_student ON enrollments (student_id);

USE marks_db;
CREATE TABLE IF NOT EXISTS marks (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    assessment VARCHAR(80) NOT NULL,
    score INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_mark_assessment UNIQUE (student_id, course_id, assessment),
    CONSTRAINT chk_mark_score CHECK (score >= 0 AND score <= 100)
);
CREATE INDEX idx_marks_student_course ON marks (student_id, course_id);
CREATE TABLE IF NOT EXISTS processed_events (
    event_id VARCHAR(255) NOT NULL,
    PRIMARY KEY (event_id)
);
