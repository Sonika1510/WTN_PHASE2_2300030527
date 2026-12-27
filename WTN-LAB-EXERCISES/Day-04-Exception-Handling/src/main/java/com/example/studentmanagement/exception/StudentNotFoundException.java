package com.example.studentmanagement.exception;

/** Signals that a requested student does not exist. */
public class StudentNotFoundException extends RuntimeException {
    public StudentNotFoundException(String message) {
        super(message);
    }
}
