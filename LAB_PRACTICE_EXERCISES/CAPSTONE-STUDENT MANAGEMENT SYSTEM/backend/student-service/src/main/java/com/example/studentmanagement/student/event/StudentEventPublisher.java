package com.example.studentmanagement.student.event;

import com.example.studentmanagement.events.StudentDeletedEvent;
import com.example.studentmanagement.events.StudentRegisteredEvent;
import com.example.studentmanagement.student.dto.StudentResponse;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class StudentEventPublisher {
    public static final String STUDENT_REGISTERED_TOPIC = "student.registered";
    public static final String STUDENT_DELETED_TOPIC = "student.deleted";

    private final KafkaTemplate<Object, Object> kafka;

    public StudentEventPublisher(KafkaTemplate<Object, Object> kafka) {
        this.kafka = kafka;
    }

    public void publishRegistered(StudentResponse student) {
        StudentRegisteredEvent event = new StudentRegisteredEvent(
                UUID.randomUUID().toString(), student.id(), student.firstName(), student.lastName(),
                student.email(), Instant.now());
        send(STUDENT_REGISTERED_TOPIC, student.id().toString(), event);
    }

    public void publishDeleted(Long studentId) {
        StudentDeletedEvent event =
                new StudentDeletedEvent(UUID.randomUUID().toString(), studentId, Instant.now());
        send(STUDENT_DELETED_TOPIC, studentId.toString(), event);
    }

    private void send(String topic, String key, Object event) {
        try {
            kafka.send(topic, key, event).get(5, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new EventPublishException(exception);
        } catch (ExecutionException | TimeoutException exception) {
            throw new EventPublishException(exception);
        }
    }
}
