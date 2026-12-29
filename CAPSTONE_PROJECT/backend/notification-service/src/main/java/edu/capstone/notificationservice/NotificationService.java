package edu.capstone.notificationservice;

import edu.capstone.events.MarketplaceEvent;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NotificationService {
   private final NotificationRepository notifications;
   private final NotificationEventReceiptRepository receipts;

   public NotificationService(NotificationRepository notifications, NotificationEventReceiptRepository receipts) {
      this.notifications = notifications;
      this.receipts = receipts;
   }

   @Transactional
   public void consume(MarketplaceEvent event, String topic) {
      if (event.eventId() != null && event.orderId() != null) {
         if (!this.receipts.existsById(event.eventId())) {
            this.receipts.save(new NotificationEventReceipt(event.eventId(), topic));
            if (event.buyerId() != null) {
               this.notifications
                  .save(new InAppNotification(event.eventId(), event.buyerId(), "BUYER", event.orderId(), topic, this.message(topic, event.reason(), false)));
            }

            if (event.farmerId() != null) {
               this.notifications
                  .save(new InAppNotification(event.eventId(), event.farmerId(), "FARMER", event.orderId(), topic, this.message(topic, event.reason(), true)));
            }
         }
      } else {
         throw new IllegalArgumentException("Notification events require eventId and orderId");
      }
   }

   @Transactional(readOnly = true)
   public List<NotificationResponses.Item> list(UUID recipientId, boolean unreadOnly) {
      List<InAppNotification> result = this.notifications.findByRecipientIdOrderByCreatedAtDesc(recipientId);
      return result.stream().filter(item -> !unreadOnly || item.getReadAt() == null).map(NotificationResponses.Item::from).toList();
   }

   @Transactional
   public NotificationResponses.Item markRead(UUID recipientId, UUID notificationId) {
      InAppNotification notification = this.notifications
         .findByIdAndRecipientId(notificationId, recipientId)
         .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found"));
      notification.markRead();
      return NotificationResponses.Item.from(notification);
   }

   @Transactional
   public void markAllRead(UUID recipientId) {
      this.notifications.findByRecipientIdOrderByCreatedAtDesc(recipientId).forEach(InAppNotification::markRead);
   }

   private String message(String topic, String reason, boolean farmer) {
      return switch (topic) {
         case "order.created" -> farmer ? "A buyer placed an order" : "Your order was placed";
         case "stock.reserved" -> farmer ? "Stock was reserved for an order" : "Stock reserved; payment is pending";
         case "stock.rejected" -> farmer ? "Stock could not be reserved for an order" : "Your order could not be fulfilled";
         case "payment.completed" -> farmer ? "A buyer paid for an order" : "Your payment completed";
         case "payment.failed" -> farmer ? "Payment failed for an order" : "Your payment failed; the order was cancelled";
         case "order.cancelled" -> farmer ? "An order was cancelled" : "Your order was cancelled";
         case "order.status.changed" -> "Order status changed to " + (reason == null ? "updated" : reason);
         default -> "Order update received";
      };
   }
}
