package com.example.studentmanagement.exception;

/** Signals that student marks are outside the allowed range. */
public class InvalidMarksException extends RuntimeException {
    public InvalidMarksException(String message) {
        super(message);
    }
}
