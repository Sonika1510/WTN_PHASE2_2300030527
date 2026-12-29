package edu.capstone.inventoryservice;

import edu.capstone.events.MarketplaceEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryKafkaListener {
    private final InventoryEventHandler handler;
    private final tools.jackson.databind.ObjectMapper objectMapper;

    public InventoryKafkaListener(InventoryEventHandler handler, tools.jackson.databind.ObjectMapper objectMapper) {
        this.handler = handler;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = {"order.created", "payment.failed", "payment.completed", "payment.refunded", "order.cancelled", "order.status.changed"},
            groupId = "inventory-service", concurrency = "3")
    public void consume(org.apache.kafka.clients.consumer.ConsumerRecord<String, String> record) {
        var event = objectMapper.readValue(record.value(), MarketplaceEvent.class);
        handler.handle(event, record.topic());
    }
}
