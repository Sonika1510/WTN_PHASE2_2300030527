package edu.capstone.orderservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Entity
@Table(name = "order_lines")
public class OrderLine {
   @Id
   @Column(columnDefinition = "BINARY(16)")
   private UUID id;
   @Column(name = "order_id", nullable = false, columnDefinition = "BINARY(16)")
   private UUID orderId;
   @Column(name = "product_id", nullable = false, columnDefinition = "BINARY(16)")
   private UUID productId;
   @Column(name = "product_name", nullable = false, length = 160)
   private String productName;
   @Column(nullable = false, precision = 12, scale = 3)
   private BigDecimal quantityKg;
   @Column(name = "price_per_kg", nullable = false, precision = 12, scale = 2)
   private BigDecimal pricePerKg;
   @Column(nullable = false, precision = 14, scale = 2)
   private BigDecimal subtotal;

   protected OrderLine() {
   }

   public OrderLine(UUID orderId, UUID productId, String productName, BigDecimal quantityKg, BigDecimal pricePerKg) {
      this.id = UUID.randomUUID();
      this.orderId = orderId;
      this.productId = productId;
      this.productName = productName;
      this.quantityKg = quantityKg;
      this.pricePerKg = pricePerKg;
      this.subtotal = quantityKg.multiply(pricePerKg).setScale(2, RoundingMode.HALF_UP);
   }

   public UUID getOrderId() {
      return this.orderId;
   }

   public UUID getProductId() {
      return this.productId;
   }

   public String getProductName() {
      return this.productName;
   }

   public BigDecimal getQuantityKg() {
      return this.quantityKg;
   }

   public BigDecimal getPricePerKg() {
      return this.pricePerKg;
   }

   public BigDecimal getSubtotal() {
      return this.subtotal;
   }
}
