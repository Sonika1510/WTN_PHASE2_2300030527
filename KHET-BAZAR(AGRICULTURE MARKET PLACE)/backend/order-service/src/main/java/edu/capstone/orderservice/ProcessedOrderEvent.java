package edu.capstone.orderservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processed_events")
public class ProcessedOrderEvent {
   @Id
   @Column(name = "event_id", columnDefinition = "BINARY(16)")
   private UUID eventId;
   @Column(nullable = false, length = 40)
   private String topic;
   @Column(name = "processed_at", nullable = false)
   private Instant processedAt;

   protected ProcessedOrderEvent() {
   }

   public ProcessedOrderEvent(UUID eventId, String topic, Instant processedAt) {
      this.eventId = eventId;
      this.topic = topic;
      this.processedAt = processedAt;
   }
}
