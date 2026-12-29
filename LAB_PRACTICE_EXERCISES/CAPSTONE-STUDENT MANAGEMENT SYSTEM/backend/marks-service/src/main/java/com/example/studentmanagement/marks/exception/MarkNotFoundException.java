package com.example.studentmanagement.marks.exception;

public class MarkNotFoundException extends RuntimeException {
    public MarkNotFoundException(Long id) {
        super("Mark not found: " + id);
    }
}
