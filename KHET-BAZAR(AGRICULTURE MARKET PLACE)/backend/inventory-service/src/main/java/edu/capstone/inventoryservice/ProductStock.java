package edu.capstone.inventoryservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "product_stock")
public class ProductStock {
    @Id
    @Column(name = "product_id", columnDefinition = "BINARY(16)")
    private UUID productId;
    @Column(name = "farmer_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID farmerId;
    @Column(name = "available_kg", nullable = false, precision = 12, scale = 3)
    private BigDecimal availableKg;
    @Column(name = "reserved_kg", nullable = false, precision = 12, scale = 3)
    private BigDecimal reservedKg;
    @Version
    private long version;

    protected ProductStock() {}

    public ProductStock(UUID productId, UUID farmerId, BigDecimal availableKg) {
        this.productId = productId;
        this.farmerId = farmerId;
        this.availableKg = availableKg;
        this.reservedKg = BigDecimal.ZERO;
    }

    public void correctAvailable(BigDecimal quantityKg) { availableKg = quantityKg; }

    public boolean reserve(BigDecimal quantityKg) {
        if (availableKg.compareTo(quantityKg) < 0) return false;
        availableKg = availableKg.subtract(quantityKg);
        reservedKg = reservedKg.add(quantityKg);
        return true;
    }

    public void release(BigDecimal quantityKg) {
        reservedKg = reservedKg.subtract(quantityKg);
        availableKg = availableKg.add(quantityKg);
    }

    public void capture(BigDecimal quantityKg) { reservedKg = reservedKg.subtract(quantityKg); }
    public void restoreCaptured(BigDecimal quantityKg) { availableKg = availableKg.add(quantityKg); }

    public UUID getProductId() { return productId; }
    public UUID getFarmerId() { return farmerId; }
    public BigDecimal getAvailableKg() { return availableKg; }
    public BigDecimal getReservedKg() { return reservedKg; }
    public long getVersion() { return version; }
}
