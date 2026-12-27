package edu.capstone.orderservice;

import edu.capstone.events.MarketplaceEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class OrderKafkaListener {
   private final OrderService service;
   private final ObjectMapper json;

   public OrderKafkaListener(OrderService service, ObjectMapper json) {
      this.service = service;
      this.json = json;
   }

   @KafkaListener(
      topics = {"stock.reserved", "stock.rejected", "payment.completed", "payment.failed", "order.cancelled"},
      groupId = "order-service",
      concurrency = "3"
   )
   public void consume(ConsumerRecord<String, String> record) {
      this.service.process((MarketplaceEvent)this.json.readValue((String)record.value(), MarketplaceEvent.class), record.topic());
   }
}
