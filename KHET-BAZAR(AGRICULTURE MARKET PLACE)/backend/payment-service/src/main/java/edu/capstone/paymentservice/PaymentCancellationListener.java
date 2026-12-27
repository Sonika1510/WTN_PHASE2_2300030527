package edu.capstone.paymentservice;

import edu.capstone.events.MarketplaceEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentCancellationListener {
    private final PaymentService payments;
    private final tools.jackson.databind.ObjectMapper json;

    public PaymentCancellationListener(PaymentService payments, tools.jackson.databind.ObjectMapper json) {
        this.payments = payments;
        this.json = json;
    }

    @KafkaListener(topics = "order.cancelled", groupId = "payment-service-cancellation", concurrency = "1")
    public void consume(ConsumerRecord<String, String> record) {
        var event = json.readValue(record.value(), MarketplaceEvent.class);
        payments.refundForCancellation(event.orderId());
    }
}
