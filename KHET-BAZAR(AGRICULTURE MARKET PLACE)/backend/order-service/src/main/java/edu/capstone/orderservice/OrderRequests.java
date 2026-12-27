package edu.capstone.orderservice;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public final class OrderRequests {
   private OrderRequests() {
   }

   public record AddCartItem(@NotNull UUID productId, @NotNull @DecimalMin("0.001") BigDecimal quantityKg) {
   }

   public record Quantity(@NotNull @DecimalMin("0.001") BigDecimal quantityKg) {
   }
}
