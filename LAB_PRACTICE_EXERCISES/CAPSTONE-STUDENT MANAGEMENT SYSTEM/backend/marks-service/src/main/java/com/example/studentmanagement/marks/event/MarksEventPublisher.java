package com.example.studentmanagement.marks.event;

import com.example.studentmanagement.events.MarksUpdatedEvent;
import com.example.studentmanagement.marks.dto.MarkResponse;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class MarksEventPublisher {
    private final KafkaTemplate<Object, Object> kafka;

    public MarksEventPublisher(KafkaTemplate<Object, Object> kafka) {
        this.kafka = kafka;
    }

    public void publishUpdated(MarkResponse mark) {
        MarksUpdatedEvent event = new MarksUpdatedEvent(
                UUID.randomUUID().toString(), mark.id(), mark.studentId(), mark.courseId(),
                mark.assessment(), mark.score(), Instant.now());
        try {
            kafka.send("marks.updated", mark.studentId().toString(), event).get(5, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new EventPublishException(exception);
        } catch (ExecutionException | TimeoutException exception) {
            throw new EventPublishException(exception);
        }
    }
}
