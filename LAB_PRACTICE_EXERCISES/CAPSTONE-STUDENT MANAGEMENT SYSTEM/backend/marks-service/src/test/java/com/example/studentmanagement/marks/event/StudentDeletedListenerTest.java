package com.example.studentmanagement.marks.event;

import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.studentmanagement.events.StudentDeletedEvent;
import com.example.studentmanagement.marks.repository.MarkRepository;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentDeletedListenerTest {
    @Mock
    private MarkRepository marks;
    @Mock
    private ProcessedEventRepository processedEvents;
    @InjectMocks
    private StudentDeletedListener listener;

    @Test
    void deletesMarksOnceForNewEvent() {
        when(processedEvents.existsById("event-1")).thenReturn(false);

        listener.onStudentDeleted(new StudentDeletedEvent("event-1", 10L, Instant.now()));

        verify(processedEvents).save(any(ProcessedEvent.class));
        verify(marks).deleteByStudentId(10L);
    }

    @Test
    void ignoresPreviouslyProcessedEvent() {
        when(processedEvents.existsById("event-1")).thenReturn(true);

        listener.onStudentDeleted(new StudentDeletedEvent("event-1", 10L, Instant.now()));

        verify(marks, never()).deleteByStudentId(10L);
        verify(processedEvents, never()).save(any(ProcessedEvent.class));
    }
}
