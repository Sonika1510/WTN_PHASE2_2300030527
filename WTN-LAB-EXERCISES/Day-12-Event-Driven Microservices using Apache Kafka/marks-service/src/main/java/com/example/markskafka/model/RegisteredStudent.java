package com.example.markskafka.model;

import com.example.markskafka.event.StudentRegisteredEvent;

public record RegisteredStudent(StudentRegisteredEvent event, String marksStatus) {
}
