package edu.capstone.notificationservice;

import java.time.Instant;
import java.util.UUID;

public final class NotificationResponses {
   private NotificationResponses() {
   }

   public record Item(UUID id, UUID orderId, String type, String message, Instant createdAt, boolean read, Instant readAt) {
      static NotificationResponses.Item from(InAppNotification notification) {
         return new NotificationResponses.Item(
            notification.getId(),
            notification.getOrderId(),
            notification.getType(),
            notification.getMessage(),
            notification.getCreatedAt(),
            notification.getReadAt() != null,
            notification.getReadAt()
         );
      }
   }
}
