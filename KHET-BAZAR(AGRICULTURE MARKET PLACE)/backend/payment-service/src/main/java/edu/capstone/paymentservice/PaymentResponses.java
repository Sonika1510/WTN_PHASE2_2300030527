package edu.capstone.paymentservice;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class PaymentResponses {
    private PaymentResponses() {}
    public record Result(UUID orderId, BigDecimal amount, PaymentMethod method, DemoOutcome outcome,
            Instant createdAt, boolean testMode, String label) {}
    public record TestMode(boolean testMode, String label, List<PaymentMethod> methods, List<DemoOutcome> outcomes) {}
    public record Refund(UUID orderId, BigDecimal amount, boolean testMode, String label) {}
}
