package com.example.studentmanagement.course.exception;

public class DependencyUnavailableException extends RuntimeException {
    public DependencyUnavailableException(String dependency) {
        super(dependency + " is unavailable");
    }
}
