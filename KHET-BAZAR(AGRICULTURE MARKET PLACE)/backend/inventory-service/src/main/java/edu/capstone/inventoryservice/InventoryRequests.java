package edu.capstone.inventoryservice;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public final class InventoryRequests {
    private InventoryRequests() {}

    static final String MAX_KG = "999999999.999";

    public record Stock(@NotNull @DecimalMin("0.000") @DecimalMax(MAX_KG) BigDecimal availableKg) {}
}
