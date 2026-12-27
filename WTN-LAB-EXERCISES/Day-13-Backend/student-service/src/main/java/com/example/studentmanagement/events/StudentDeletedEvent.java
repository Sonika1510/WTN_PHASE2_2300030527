package com.example.studentmanagement.events;

import java.time.Instant;

public record StudentDeletedEvent(String eventId, Long studentId, Instant occurredAt) {
}
