package edu.capstone.orderservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "order_timeline")
public class OrderTimelineEntry {
   @Id
   @Column(columnDefinition = "BINARY(16)")
   private UUID id;
   @Column(name = "order_id", nullable = false, columnDefinition = "BINARY(16)")
   private UUID orderId;
   @Enumerated(EnumType.STRING)
   @Column(nullable = false, length = 30)
   private OrderStatus status;
   @Column(nullable = false)
   private Instant occurredAt;
   @Column(length = 300)
   private String note;

   protected OrderTimelineEntry() {
   }

   public OrderTimelineEntry(UUID orderId, OrderStatus status, Instant time, String note) {
      this.id = UUID.randomUUID();
      this.orderId = orderId;
      this.status = status;
      this.occurredAt = time;
      this.note = note;
   }

   public OrderStatus getStatus() {
      return this.status;
   }

   public Instant getOccurredAt() {
      return this.occurredAt;
   }

   public String getNote() {
      return this.note;
   }
}
