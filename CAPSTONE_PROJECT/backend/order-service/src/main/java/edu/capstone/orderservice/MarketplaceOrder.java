package edu.capstone.orderservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "marketplace_orders")
public class MarketplaceOrder {
   @Id
   @Column(columnDefinition = "BINARY(16)")
   private UUID id;
   @Column(name = "buyer_id", nullable = false, columnDefinition = "BINARY(16)")
   private UUID buyerId;
   @Column(name = "buyer_role", nullable = false, length = 20)
   private String buyerRole;
   @Column(name = "farmer_id", nullable = false, columnDefinition = "BINARY(16)")
   private UUID farmerId;
   @Column(nullable = false, precision = 14, scale = 2)
   private BigDecimal total;
   @Enumerated(EnumType.STRING)
   @Column(nullable = false, length = 30)
   private OrderStatus status;
   @Column(name = "created_at", nullable = false)
   private Instant createdAt;
   @Version
   private long version;

   protected MarketplaceOrder() {
   }

   public MarketplaceOrder(UUID id, UUID buyerId, String buyerRole, UUID farmerId, BigDecimal total, Instant createdAt) {
      this.id = id;
      this.buyerId = buyerId;
      this.buyerRole = buyerRole;
      this.farmerId = farmerId;
      this.total = total;
      this.createdAt = createdAt;
      this.status = OrderStatus.PENDING_STOCK;
   }

   public void changeStatus(OrderStatus next) {
      this.status = next;
   }

   public UUID getId() {
      return this.id;
   }

   public UUID getBuyerId() {
      return this.buyerId;
   }

   public UUID getFarmerId() {
      return this.farmerId;
   }

   public BigDecimal getTotal() {
      return this.total;
   }

   public OrderStatus getStatus() {
      return this.status;
   }

   public Instant getCreatedAt() {
      return this.createdAt;
   }
}
