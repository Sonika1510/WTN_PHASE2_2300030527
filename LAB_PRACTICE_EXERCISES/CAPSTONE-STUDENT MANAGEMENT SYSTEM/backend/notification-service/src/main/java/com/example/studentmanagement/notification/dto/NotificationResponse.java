package com.example.studentmanagement.notification.dto;

import com.example.studentmanagement.notification.entity.Notification;
import java.time.Instant;

public record NotificationResponse(
        Long id, Long studentId, String message, Instant createdAt, Instant readAt) {
    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getStudentId(),
                notification.getMessage(),
                notification.getCreatedAt(),
                notification.getReadAt());
    }
}
