package edu.capstone.orderservice;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductSnapshot(UUID id, UUID farmerId, String name, BigDecimal pricePerKg, BigDecimal minimumOrderQuantityKg) {
}
