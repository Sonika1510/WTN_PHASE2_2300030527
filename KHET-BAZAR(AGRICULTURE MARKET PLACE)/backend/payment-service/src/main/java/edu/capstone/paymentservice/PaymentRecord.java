package edu.capstone.paymentservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments")
public class PaymentRecord {
    @Id @Column(columnDefinition = "BINARY(16)") private UUID id;
    @Column(name = "order_id", nullable = false, unique = true, columnDefinition = "BINARY(16)") private UUID orderId;
    @Column(name = "buyer_id", nullable = false, columnDefinition = "BINARY(16)") private UUID buyerId;
    @Column(nullable = false, precision = 14, scale = 2) private BigDecimal amount;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private PaymentMethod method;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private DemoOutcome outcome;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Enumerated(EnumType.STRING)
    @Column(name = "settlement_status", nullable = false, length = 20)
    private PaymentSettlementStatus settlementStatus;
    @Column(name = "settlement_at")
    private Instant settlementAt;

    protected PaymentRecord() {}
    public PaymentRecord(UUID orderId, UUID buyerId, BigDecimal amount, PaymentMethod method, DemoOutcome outcome) {
        id = UUID.randomUUID(); this.orderId=orderId; this.buyerId=buyerId; this.amount=amount;
        this.method=method; this.outcome=outcome; createdAt=Instant.now();
        this.settlementStatus = outcome == DemoOutcome.SUCCESS ? PaymentSettlementStatus.CAPTURED : PaymentSettlementStatus.NONE;
    }
    public UUID getOrderId() { return orderId; }
    public UUID getBuyerId() { return buyerId; }
    public BigDecimal getAmount() { return amount; }
    public PaymentMethod getMethod() { return method; }
    public DemoOutcome getOutcome() { return outcome; }
    public Instant getCreatedAt() { return createdAt; }
    public PaymentSettlementStatus getSettlementStatus() { return settlementStatus; }
    public Instant getSettlementAt() { return settlementAt; }

    public boolean refund() {
        if (outcome != DemoOutcome.SUCCESS || settlementStatus == PaymentSettlementStatus.REFUND_PENDING
                || settlementStatus == PaymentSettlementStatus.REFUNDED) {
            return false;
        }
        settlementStatus = PaymentSettlementStatus.REFUNDED;
        settlementAt = Instant.now();
        return true;
    }
}
