package com.example.studentmanagement.events;

import java.time.Instant;

public record MarksUpdatedEvent(
        String eventId, Long markId, Long studentId, Long courseId, String assessment, int score, Instant occurredAt) {
}
