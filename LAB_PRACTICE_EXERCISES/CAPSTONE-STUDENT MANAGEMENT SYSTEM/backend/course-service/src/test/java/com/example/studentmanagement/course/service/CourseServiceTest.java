package com.example.studentmanagement.course.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.studentmanagement.course.client.StudentClient;
import com.example.studentmanagement.course.dto.CourseRequest;
import com.example.studentmanagement.course.dto.StudentSummary;
import com.example.studentmanagement.course.entity.Course;
import com.example.studentmanagement.course.exception.ConflictException;
import com.example.studentmanagement.course.exception.CourseNotFoundException;
import com.example.studentmanagement.course.exception.DependencyUnavailableException;
import com.example.studentmanagement.course.exception.StudentNotFoundException;
import com.example.studentmanagement.course.repository.CourseRepository;
import com.example.studentmanagement.course.repository.EnrollmentRepository;
import feign.FeignException;
import feign.Request;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {
    @Mock
    private CourseRepository courses;
    @Mock
    private EnrollmentRepository enrollments;
    @Mock
    private StudentClient students;
    @InjectMocks
    private CourseService service;

    @Test
    void createsCourse() {
        when(courses.save(any(Course.class))).thenReturn(new Course("CS101", "Computing", 3));

        assertEquals("CS101", service.create(new CourseRequest("CS101", "Computing", 3)).code());
    }

    @Test
    void rejectsDuplicateCourseCode() {
        when(courses.existsByCodeIgnoreCase("CS101")).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> service.create(new CourseRequest("CS101", "Computing", 3)));
    }

    @Test
    void rejectsEnrollmentWhenStudentDoesNotExist() {
        when(courses.findById(3L)).thenReturn(Optional.of(new Course("CS101", "Computing", 3)));
        when(students.getStudent(8L)).thenThrow(FeignException.NotFound.class);

        assertThrows(StudentNotFoundException.class, () -> service.enroll(3L, 8L));
    }

    @Test
    void reportsStudentServiceUnavailable() {
        when(courses.findById(3L)).thenReturn(Optional.of(new Course("CS101", "Computing", 3)));
        when(students.getStudent(8L))
                .thenThrow(new FeignException.ServiceUnavailable(
                        "Student service unavailable", request(), null, Map.of()));

        assertThrows(DependencyUnavailableException.class, () -> service.enroll(3L, 8L));
    }

    @Test
    void rejectsDuplicateEnrollment() {
        when(courses.findById(3L)).thenReturn(Optional.of(new Course("CS101", "Computing", 3)));
        when(students.getStudent(8L)).thenReturn(new StudentSummary(8L, "Ada", "Lovelace", "ada@example.com"));
        when(enrollments.existsByCourseIdAndStudentId(3L, 8L)).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.enroll(3L, 8L));
    }

    @Test
    void deletingCourseRemovesLocalEnrollments() {
        when(courses.findById(3L)).thenReturn(Optional.of(new Course("CS101", "Computing", 3)));

        service.delete(3L);

        verify(enrollments).deleteByCourseId(3L);
    }

    private Request request() {
        return Request.create(Request.HttpMethod.GET,
                "http://student-service/api/students/8", Map.of(), null, StandardCharsets.UTF_8);
    }
}
