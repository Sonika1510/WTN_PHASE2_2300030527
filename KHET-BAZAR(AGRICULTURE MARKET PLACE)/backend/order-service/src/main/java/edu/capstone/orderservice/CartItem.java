package edu.capstone.orderservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "cart_items")
public class CartItem {
   @Id
   @Column(columnDefinition = "BINARY(16)")
   private UUID id;
   @Column(name = "buyer_id", nullable = false, columnDefinition = "BINARY(16)")
   private UUID buyerId;
   @Column(name = "product_id", nullable = false, columnDefinition = "BINARY(16)")
   private UUID productId;
   @Column(name = "quantity_kg", nullable = false, precision = 12, scale = 3)
   private BigDecimal quantityKg;
   @Column(name = "updated_at", nullable = false)
   private Instant updatedAt;

   protected CartItem() {
   }

   public CartItem(UUID buyerId, UUID productId, BigDecimal quantityKg) {
      this.id = UUID.randomUUID();
      this.buyerId = buyerId;
      this.productId = productId;
      this.quantityKg = quantityKg;
      this.updatedAt = Instant.now();
   }

   public void setQuantity(BigDecimal value) {
      this.quantityKg = value;
      this.updatedAt = Instant.now();
   }

   public UUID getId() {
      return this.id;
   }

   public UUID getBuyerId() {
      return this.buyerId;
   }

   public UUID getProductId() {
      return this.productId;
   }

   public BigDecimal getQuantityKg() {
      return this.quantityKg;
   }
}
