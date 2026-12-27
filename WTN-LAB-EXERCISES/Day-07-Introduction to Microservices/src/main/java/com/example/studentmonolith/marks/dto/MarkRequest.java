package com.example.studentmonolith.marks.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MarkRequest(
    @NotNull(message = "Student ID is required") @Positive Long studentId,
    @NotNull(message = "Course ID is required") @Positive Long courseId,
    @NotNull(message = "Score is required")
    @Min(value = 0, message = "Score must be between 0 and 100")
    @Max(value = 100, message = "Score must be between 0 and 100")
    Double score
) {
}
