package edu.capstone.orderservice;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class OrderResponses {
   private OrderResponses() {
   }

   public record CartLine(UUID productId, BigDecimal quantityKg) {
   }

   public record FarmerReport(
      BigDecimal totalRevenue,
      Map<OrderStatus, Long> ordersByStatus,
      List<OrderResponses.MonthlySale> monthlySales,
      List<OrderResponses.TopProduct> topProducts
   ) {
   }

   public record Line(UUID productId, String productName, BigDecimal quantityKg, BigDecimal pricePerKg, BigDecimal subtotal) {
   }

   public record MonthlySale(String month, BigDecimal revenue) {
   }

   public record Order(
      UUID id,
      UUID buyerId,
      UUID farmerId,
      BigDecimal total,
      OrderStatus status,
      Instant createdAt,
      List<OrderResponses.Line> items,
      List<OrderResponses.Timeline> timeline
   ) {
   }

   public record Timeline(OrderStatus status, Instant occurredAt, String note) {
   }

   public record TopProduct(UUID productId, String productName, BigDecimal quantityKg, BigDecimal revenue) {
   }
}
