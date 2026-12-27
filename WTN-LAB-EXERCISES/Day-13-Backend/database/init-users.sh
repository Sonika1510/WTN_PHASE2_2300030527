#!/bin/bash
set -e

mysql --protocol=socket -uroot -p"${MYSQL_ROOT_PASSWORD}" <<SQL
CREATE USER IF NOT EXISTS 'student_app'@'%' IDENTIFIED BY '${STUDENT_DB_PASSWORD}';
CREATE USER IF NOT EXISTS 'course_app'@'%' IDENTIFIED BY '${COURSE_DB_PASSWORD}';
CREATE USER IF NOT EXISTS 'marks_app'@'%' IDENTIFIED BY '${MARKS_DB_PASSWORD}';
GRANT ALL PRIVILEGES ON student_db.* TO 'student_app'@'%';
GRANT ALL PRIVILEGES ON course_db.* TO 'course_app'@'%';
GRANT ALL PRIVILEGES ON marks_db.* TO 'marks_app'@'%';
FLUSH PRIVILEGES;
SQL
