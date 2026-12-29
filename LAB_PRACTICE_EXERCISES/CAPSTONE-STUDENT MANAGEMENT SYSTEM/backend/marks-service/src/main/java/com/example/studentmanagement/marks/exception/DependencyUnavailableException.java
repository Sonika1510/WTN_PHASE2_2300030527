package com.example.studentmanagement.marks.exception;

public class DependencyUnavailableException extends RuntimeException {
    public DependencyUnavailableException() {
        super("Course service is unavailable");
    }
}
