package edu.capstone.orderservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "order_outbox")
public class OrderOutboxMessage {
   @Id
   @Column(columnDefinition = "BINARY(16)")
   private UUID id;
   @Column(nullable = false, length = 40)
   private String topic;
   @Column(nullable = false, columnDefinition = "JSON")
   private String payload;
   @Column(name = "created_at", nullable = false)
   private Instant createdAt;
   @Column(name = "published_at")
   private Instant publishedAt;

   protected OrderOutboxMessage() {
   }

   public OrderOutboxMessage(UUID id, String topic, String payload, Instant createdAt) {
      this.id = id;
      this.topic = topic;
      this.payload = payload;
      this.createdAt = createdAt;
   }

   public void published(Instant at) {
      this.publishedAt = at;
   }

   public UUID getId() {
      return this.id;
   }

   public String getTopic() {
      return this.topic;
   }

   public String getPayload() {
      return this.payload;
   }
}
