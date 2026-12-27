USE student_db;
INSERT INTO students (id, first_name, last_name, email) VALUES
    (1, 'Ada', 'Lovelace', 'ada@example.com'),
    (2, 'Alan', 'Turing', 'alan@example.com')
ON DUPLICATE KEY UPDATE first_name = VALUES(first_name), last_name = VALUES(last_name);

USE course_db;
INSERT INTO courses (id, code, name, credits) VALUES
    (1, 'CS101', 'Computer Science', 3),
    (2, 'MATH201', 'Discrete Mathematics', 4)
ON DUPLICATE KEY UPDATE name = VALUES(name), credits = VALUES(credits);
INSERT INTO enrollments (course_id, student_id) VALUES
    (1, 1),
    (1, 2),
    (2, 1)
ON DUPLICATE KEY UPDATE student_id = VALUES(student_id);

USE marks_db;
INSERT INTO marks (id, student_id, course_id, assessment, score) VALUES
    (1, 1, 1, 'Quiz', 85),
    (2, 1, 1, 'Midterm', 90),
    (3, 1, 1, 'Final', 95),
    (4, 2, 1, 'Quiz', 72),
    (5, 2, 1, 'Final', 80),
    (6, 1, 2, 'Final', 88)
ON DUPLICATE KEY UPDATE score = VALUES(score);
