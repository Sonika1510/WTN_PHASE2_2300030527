package edu.capstone.notificationservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class InAppNotification {
   @Id
   @Column(columnDefinition = "BINARY(16)")
   private UUID id;
   @Column(name = "event_id", nullable = false, columnDefinition = "BINARY(16)")
   private UUID eventId;
   @Column(name = "recipient_id", nullable = false, columnDefinition = "BINARY(16)")
   private UUID recipientId;
   @Column(name = "recipient_role", nullable = false, length = 20)
   private String recipientRole;
   @Column(name = "order_id", nullable = false, columnDefinition = "BINARY(16)")
   private UUID orderId;
   @Column(nullable = false, length = 40)
   private String type;
   @Column(nullable = false, length = 240)
   private String message;
   @Column(name = "created_at", nullable = false)
   private Instant createdAt;
   @Column(name = "read_at")
   private Instant readAt;

   protected InAppNotification() {
   }

   public InAppNotification(UUID eventId, UUID recipientId, String recipientRole, UUID orderId, String type, String message) {
      this.id = UUID.randomUUID();
      this.eventId = eventId;
      this.recipientId = recipientId;
      this.recipientRole = recipientRole;
      this.orderId = orderId;
      this.type = type;
      this.message = message;
      this.createdAt = Instant.now();
   }

   public void markRead() {
      if (this.readAt == null) {
         this.readAt = Instant.now();
      }
   }

   public UUID getId() {
      return this.id;
   }

   public UUID getEventId() {
      return this.eventId;
   }

   public UUID getRecipientId() {
      return this.recipientId;
   }

   public UUID getOrderId() {
      return this.orderId;
   }

   public String getType() {
      return this.type;
   }

   public String getMessage() {
      return this.message;
   }

   public Instant getCreatedAt() {
      return this.createdAt;
   }

   public Instant getReadAt() {
      return this.readAt;
   }
}
