package edu.capstone.inventoryservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "stock_reservations")
public class StockReservation {
    @Id
    @Column(name = "order_id", columnDefinition = "BINARY(16)")
    private UUID orderId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ReservationStatus status;
    @Column(name = "reserved_at", nullable = false)
    private Instant reservedAt;
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
    @Column(name = "buyer_id", columnDefinition = "BINARY(16)")
    private UUID buyerId;
    @Column(name = "farmer_id", columnDefinition = "BINARY(16)")
    private UUID farmerId;
    @Version
    private long version;

    protected StockReservation() {}

    public StockReservation(UUID orderId, Instant reservedAt, Instant expiresAt) {
        this(orderId, reservedAt, expiresAt, null, null);
    }

    public StockReservation(UUID orderId, Instant reservedAt, Instant expiresAt, UUID buyerId, UUID farmerId) {
        this.orderId = orderId;
        this.status = ReservationStatus.RESERVED;
        this.reservedAt = reservedAt;
        this.expiresAt = expiresAt;
        this.buyerId = buyerId;
        this.farmerId = farmerId;
    }

    public void release() { status = ReservationStatus.RELEASED; }
    public void capture() { status = ReservationStatus.CAPTURED; }
    public UUID getOrderId() { return orderId; }
    public ReservationStatus getStatus() { return status; }
    public Instant getExpiresAt() { return expiresAt; }
    public UUID getBuyerId() { return buyerId; }
    public UUID getFarmerId() { return farmerId; }
}
