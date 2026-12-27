package edu.capstone.inventoryservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "reservation_items")
public class ReservationItem {
    @Id
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;
    @Column(name = "order_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID orderId;
    @Column(name = "product_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID productId;
    @Column(name = "quantity_kg", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantityKg;

    protected ReservationItem() {}

    public ReservationItem(UUID orderId, UUID productId, BigDecimal quantityKg) {
        this.id = UUID.randomUUID();
        this.orderId = orderId;
        this.productId = productId;
        this.quantityKg = quantityKg;
    }

    public UUID getProductId() { return productId; }
    public BigDecimal getQuantityKg() { return quantityKg; }
}
