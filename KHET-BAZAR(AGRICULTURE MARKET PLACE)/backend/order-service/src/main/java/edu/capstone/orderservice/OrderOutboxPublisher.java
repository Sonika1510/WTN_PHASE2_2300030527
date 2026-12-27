package edu.capstone.orderservice;

import java.time.Instant;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "orders.outbox.enabled", havingValue = "true", matchIfMissing = true)
public class OrderOutboxPublisher {
   private final OrderOutboxRepository outbox;
   private final KafkaTemplate<String, String> kafka;

   public OrderOutboxPublisher(OrderOutboxRepository outbox, KafkaTemplate<String, String> kafka) {
      this.outbox = outbox;
      this.kafka = kafka;
   }

   @Scheduled(fixedDelayString = "${orders.outbox-check-ms:1000}")
   @Transactional
   public void publish() {
      for (OrderOutboxMessage message : this.outbox.findTop100ByPublishedAtIsNullOrderByCreatedAtAsc()) {
         try {
            this.kafka.send(message.getTopic(), message.getId().toString(), message.getPayload()).get(5L, TimeUnit.SECONDS);
            message.published(Instant.now());
         } catch (Exception exception) {
            return;
         }
      }
   }
}
