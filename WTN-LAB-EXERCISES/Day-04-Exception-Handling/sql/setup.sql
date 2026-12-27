CREATE DATABASE IF NOT EXISTS studentdb_advanced;
USE studentdb_advanced;

-- Hibernate creates the tables on first run. Add lookup data after the tables exist.
INSERT INTO departments (name) VALUES ('CSE'), ('ECE'), ('IT');
INSERT INTO courses (name) VALUES ('Java'), ('Spring Boot'), ('Database Systems');
