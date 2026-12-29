package com.example.studentmanagement.student.event;

public class EventPublishException extends RuntimeException {
    public EventPublishException(Throwable cause) {
        super("Could not publish student event", cause);
    }
}
