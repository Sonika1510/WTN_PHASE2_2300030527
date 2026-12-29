package com.example.studentmanagement.marks.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MarkRequest(
        @NotNull @Positive Long studentId,
        @NotNull @Positive Long courseId,
        @NotBlank @Size(max = 80) String assessment,
        @Min(0) @Max(100) int score) {
}
