package com.example.studentmanagement.exception;

import java.time.Instant;
import java.util.Map;

/** Consistent response body for all REST API errors. */
public record ErrorResponse(
    Instant timestamp,
    int status,
    String error,
    String message,
    String path,
    Map<String, String> validationErrors
) {
}
