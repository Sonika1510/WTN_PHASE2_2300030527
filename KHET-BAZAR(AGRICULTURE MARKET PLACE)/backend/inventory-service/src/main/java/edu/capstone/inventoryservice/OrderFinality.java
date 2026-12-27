package edu.capstone.inventoryservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "order_finality")
public class OrderFinality {
    @Id
    @Column(name = "order_id", columnDefinition = "BINARY(16)")
    private UUID orderId;
    @Column(nullable = false, length = 16)
    private String status;
    @Column(name = "first_seen_at", nullable = false)
    private Instant firstSeenAt;

    protected OrderFinality() {}

    public OrderFinality(UUID orderId, String status, Instant firstSeenAt) {
        this.orderId = orderId;
        this.status = status;
        this.firstSeenAt = firstSeenAt;
    }

    public UUID getOrderId() { return orderId; }
    public String getStatus() { return status; }
    public Instant getFirstSeenAt() { return firstSeenAt; }
}
