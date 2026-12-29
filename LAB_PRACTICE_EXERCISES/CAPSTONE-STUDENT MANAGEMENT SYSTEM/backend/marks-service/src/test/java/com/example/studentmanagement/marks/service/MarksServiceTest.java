package com.example.studentmanagement.marks.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.studentmanagement.marks.client.CourseClient;
import com.example.studentmanagement.marks.dto.EnrollmentResponse;
import com.example.studentmanagement.marks.dto.MarkRequest;
import com.example.studentmanagement.marks.entity.Mark;
import com.example.studentmanagement.marks.exception.DependencyUnavailableException;
import com.example.studentmanagement.marks.exception.MarkNotFoundException;
import com.example.studentmanagement.marks.exception.NotEnrolledException;
import com.example.studentmanagement.marks.event.MarksEventPublisher;
import com.example.studentmanagement.marks.repository.MarkRepository;
import feign.FeignException;
import feign.Request;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MarksServiceTest {
    @Mock
    private MarkRepository marks;
    @Mock
    private CourseClient courses;
    @Mock
    private MarksEventPublisher events;
    @InjectMocks
    private MarksService service;

    @Test
    void addsMarkForEnrolledStudent() {
        when(courses.enrollment(4L, 9L)).thenReturn(new EnrollmentResponse(4L, 9L, true));
        when(marks.save(any(Mark.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals(95, service.add(new MarkRequest(9L, 4L, "Final", 95)).score());
        verify(events).publishUpdated(any());
    }

    @Test
    void rejectsMarkForStudentNotEnrolledInCourse() {
        when(courses.enrollment(4L, 9L)).thenReturn(new EnrollmentResponse(4L, 9L, false));

        assertThrows(NotEnrolledException.class,
                () -> service.add(new MarkRequest(9L, 4L, "Final", 95)));
    }

    @Test
    void reportsUnavailableCourseService() {
        when(courses.enrollment(4L, 9L))
                .thenThrow(new FeignException.ServiceUnavailable("down", request(), null, Map.of()));

        assertThrows(DependencyUnavailableException.class,
                () -> service.add(new MarkRequest(9L, 4L, "Final", 95)));
    }

    @Test
    void updateRequiresExistingMark() {
        when(marks.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MarkNotFoundException.class,
                () -> service.update(99L, new MarkRequest(9L, 4L, "Final", 95)));
    }

    @Test
    void computesSummaryAndGrade() {
        when(marks.findByStudentIdAndCourseIdOrderByAssessment(9L, 4L))
                .thenReturn(List.of(new Mark(9L, 4L, "Midterm", 80), new Mark(9L, 4L, "Final", 100)));

        var summary = service.summary(9L, 4L);

        assertEquals(180, summary.total());
        assertEquals("90.00", summary.percentage().toPlainString());
        assertEquals("A", summary.grade());
    }

    @Test
    void listsMarksForStudentAndCourse() {
        when(marks.findByStudentIdAndCourseIdOrderByAssessment(9L, 4L)).thenReturn(List.of());

        service.list(9L, 4L);

        verify(marks).findByStudentIdAndCourseIdOrderByAssessment(9L, 4L);
    }

    private Request request() {
        return Request.create(Request.HttpMethod.GET,
                "http://course-service/api/courses/4/students/9/enrollment",
                Map.of(), null, StandardCharsets.UTF_8);
    }
}
