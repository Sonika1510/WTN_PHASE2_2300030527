package edu.capstone.paymentservice;

import java.time.Instant;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "payments.outbox.enabled", havingValue = "true", matchIfMissing = true)
public class PaymentOutboxPublisher {
    private final PaymentOutboxRepository outbox;
    private final KafkaTemplate<String, String> kafka;
    public PaymentOutboxPublisher(PaymentOutboxRepository outbox, KafkaTemplate<String, String> kafka) { this.outbox=outbox; this.kafka=kafka; }
    @Scheduled(fixedDelayString = "${payments.outbox-check-ms:1000}")
    @Transactional
    public void publish() {
        for (var message : outbox.findTop100ByPublishedAtIsNullOrderByCreatedAtAsc()) {
            try {
                kafka.send(message.getTopic(), message.getId().toString(), message.getPayload()).get(5, TimeUnit.SECONDS);
                message.published(Instant.now());
            } catch (Exception exception) { return; }
        }
    }
}
