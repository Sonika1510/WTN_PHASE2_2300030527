package com.example.studentmanagement.marks.event;

public class EventPublishException extends RuntimeException {
    public EventPublishException(Throwable cause) {
        super("Could not publish marks event", cause);
    }
}
