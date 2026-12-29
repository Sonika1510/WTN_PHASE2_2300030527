package com.example.studentmanagement.notification.service;

import com.example.studentmanagement.events.MarksUpdatedEvent;
import com.example.studentmanagement.events.StudentRegisteredEvent;
import com.example.studentmanagement.notification.dto.NotificationResponse;
import com.example.studentmanagement.notification.entity.Notification;
import com.example.studentmanagement.notification.repository.NotificationRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {
    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @KafkaListener(topics = "student.registered", groupId = "notification-service")
    @Transactional
    public void onStudentRegistered(StudentRegisteredEvent event) {
        saveOnce(
                event.eventId(),
                event.studentId(),
                "Welcome " + event.firstName() + " " + event.lastName() + "! Your student account is ready.",
                event.occurredAt());
    }

    @KafkaListener(topics = "marks.updated", groupId = "notification-service")
    @Transactional
    public void onMarksUpdated(MarksUpdatedEvent event) {
        saveOnce(
                event.eventId(),
                event.studentId(),
                event.assessment() + " mark updated to " + event.score() + "%.",
                event.occurredAt());
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> list(Long studentId) {
        return notifications.findByStudentIdOrderByCreatedAtDesc(studentId).stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @Transactional
    public NotificationResponse markRead(Long id, Long studentId) {
        Notification notification = notifications.findByIdAndStudentId(id, studentId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found."));
        notification.markRead();
        return NotificationResponse.from(notification);
    }

    private void saveOnce(String eventId, Long studentId, String message, Instant occurredAt) {
        if (!notifications.existsByEventId(eventId)) {
            notifications.save(new Notification(eventId, studentId, message, occurredAt));
        }
    }
}
