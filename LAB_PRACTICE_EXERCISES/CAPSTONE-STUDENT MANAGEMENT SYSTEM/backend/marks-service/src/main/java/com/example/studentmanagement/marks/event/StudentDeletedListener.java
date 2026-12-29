package com.example.studentmanagement.marks.event;

import com.example.studentmanagement.events.StudentDeletedEvent;
import com.example.studentmanagement.marks.repository.MarkRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class StudentDeletedListener {
    private final MarkRepository marks;
    private final ProcessedEventRepository processedEvents;

    public StudentDeletedListener(MarkRepository marks, ProcessedEventRepository processedEvents) {
        this.marks = marks;
        this.processedEvents = processedEvents;
    }

    @KafkaListener(topics = "student.deleted", groupId = "marks-service")
    @Transactional
    public void onStudentDeleted(StudentDeletedEvent event) {
        if (processedEvents.existsById(event.eventId())) {
            return;
        }
        processedEvents.save(new ProcessedEvent(event.eventId()));
        marks.deleteByStudentId(event.studentId());
    }
}
