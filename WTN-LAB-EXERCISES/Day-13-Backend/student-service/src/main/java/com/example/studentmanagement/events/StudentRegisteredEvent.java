package com.example.studentmanagement.events;

import java.time.Instant;

public record StudentRegisteredEvent(
        String eventId, Long studentId, String firstName, String lastName, String email, Instant occurredAt) {
}
