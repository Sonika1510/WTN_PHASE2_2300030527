package com.example.studentkafka.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record StudentRegistrationRequest(
        @NotBlank String name,
        @Email @NotBlank String email,
        @NotBlank String department) {
}
