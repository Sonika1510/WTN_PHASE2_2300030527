package edu.capstone.notificationservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notification_event_receipts")
public class NotificationEventReceipt {
   @Id
   @Column(name = "event_id", columnDefinition = "BINARY(16)")
   private UUID eventId;
   @Column(nullable = false, length = 40)
   private String topic;
   @Column(name = "processed_at", nullable = false)
   private Instant processedAt;

   protected NotificationEventReceipt() {
   }

   public NotificationEventReceipt(UUID eventId, String topic) {
      this.eventId = eventId;
      this.topic = topic;
      this.processedAt = Instant.now();
   }
}
