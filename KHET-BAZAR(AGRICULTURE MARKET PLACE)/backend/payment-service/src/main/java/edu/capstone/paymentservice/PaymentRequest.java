package edu.capstone.paymentservice;

import jakarta.validation.constraints.NotNull;

public record PaymentRequest(@NotNull PaymentMethod method, @NotNull DemoOutcome outcome) {}
