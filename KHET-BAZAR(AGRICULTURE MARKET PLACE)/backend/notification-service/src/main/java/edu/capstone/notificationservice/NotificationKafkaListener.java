package edu.capstone.notificationservice;

import edu.capstone.events.MarketplaceEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class NotificationKafkaListener {
   private final NotificationService service;
   private final ObjectMapper json;

   public NotificationKafkaListener(NotificationService service, ObjectMapper json) {
      this.service = service;
      this.json = json;
   }

   @KafkaListener(
      topics = {"order.created", "stock.reserved", "stock.rejected", "payment.completed", "payment.failed", "order.cancelled", "order.status.changed"},
      groupId = "notification-service",
      concurrency = "3"
   )
   public void consume(ConsumerRecord<String, String> record) {
      this.service.consume((MarketplaceEvent)this.json.readValue((String)record.value(), MarketplaceEvent.class), record.topic());
   }
}
