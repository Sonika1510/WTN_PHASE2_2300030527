package com.example.studentmanagement.exception;

import java.time.Instant;
import java.util.Map;
import io.swagger.v3.oas.annotations.media.Schema;

/** Consistent response body for all REST API errors. */
@Schema(name = "ErrorResponse", description = "Standard error returned by the API.")
public record ErrorResponse(
    @Schema(description = "Time the error occurred", example = "2026-12-20T12:00:00Z")
    Instant timestamp,
    @Schema(description = "HTTP status code", example = "404")
    int status,
    @Schema(description = "HTTP status text", example = "Not Found")
    String error,
    @Schema(description = "Readable error description", example = "Student not found: 42")
    String message,
    @Schema(description = "Request path", example = "/students/42")
    String path,
    @Schema(description = "Field validation errors, if any")
    Map<String, String> validationErrors
) {
}
