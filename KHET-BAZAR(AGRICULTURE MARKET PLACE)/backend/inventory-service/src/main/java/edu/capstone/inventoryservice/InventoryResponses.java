package edu.capstone.inventoryservice;

import java.math.BigDecimal;
import java.util.UUID;

public final class InventoryResponses {
    private InventoryResponses() {}

    public record Stock(UUID productId, UUID farmerId, BigDecimal availableKg, BigDecimal reservedKg) {
        static Stock from(ProductStock stock) {
            return new Stock(stock.getProductId(), stock.getFarmerId(), stock.getAvailableKg(), stock.getReservedKg());
        }
    }

    public record BuyerStock(UUID productId, BigDecimal availableKg) {}

    public record ProductOwner(UUID id, UUID farmerId) {}
}
