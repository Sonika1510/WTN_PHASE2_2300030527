package com.example.studentkafka.event;

public record StudentRegisteredEvent(Long studentId, String name, String email, String department) {
}
