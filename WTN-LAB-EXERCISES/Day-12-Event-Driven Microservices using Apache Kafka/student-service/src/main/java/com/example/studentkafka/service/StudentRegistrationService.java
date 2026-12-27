package com.example.studentkafka.service;

import com.example.studentkafka.event.StudentRegisteredEvent;
import com.example.studentkafka.model.StudentRegistrationRequest;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class StudentRegistrationService {
    private final KafkaTemplate<String, StudentRegisteredEvent> kafkaTemplate;
    private final String topic;
    private final AtomicLong nextStudentId = new AtomicLong(1);

    public StudentRegistrationService(KafkaTemplate<String, StudentRegisteredEvent> kafkaTemplate,
            @Value("${app.kafka.topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public StudentRegisteredEvent register(StudentRegistrationRequest request) {
        StudentRegisteredEvent event = new StudentRegisteredEvent(
                nextStudentId.getAndIncrement(), request.name(), request.email(), request.department());
        try {
            kafkaTemplate.send(topic, event.studentId().toString(), event).get(10, TimeUnit.SECONDS);
            return event;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while publishing student registration", exception);
        } catch (ExecutionException | TimeoutException exception) {
            throw new IllegalStateException("Could not publish student registration to Kafka", exception);
        }
    }
}
