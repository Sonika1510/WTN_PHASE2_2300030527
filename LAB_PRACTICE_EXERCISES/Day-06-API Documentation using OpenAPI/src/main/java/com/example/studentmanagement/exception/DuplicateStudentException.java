package com.example.studentmanagement.exception;

/** Signals that a student email or identifier is already in use. */
public class DuplicateStudentException extends RuntimeException {
    public DuplicateStudentException(String message) {
        super(message);
    }
}
