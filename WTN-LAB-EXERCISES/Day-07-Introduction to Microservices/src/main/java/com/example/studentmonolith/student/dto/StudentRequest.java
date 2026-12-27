package com.example.studentmonolith.student.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StudentRequest(
    @NotBlank(message = "Student name is required") String name,
    @NotBlank(message = "Student email is required") @Email(message = "Student email must be valid") String email,
    @NotNull(message = "Department ID is required") @Positive Long departmentId
) {
}
