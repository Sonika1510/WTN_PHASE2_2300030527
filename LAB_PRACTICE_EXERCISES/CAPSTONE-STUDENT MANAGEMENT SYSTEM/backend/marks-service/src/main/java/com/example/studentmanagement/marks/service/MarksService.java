package com.example.studentmanagement.marks.service;

import com.example.studentmanagement.marks.client.CourseClient;
import com.example.studentmanagement.marks.dto.EnrollmentResponse;
import com.example.studentmanagement.marks.dto.MarkRequest;
import com.example.studentmanagement.marks.dto.MarkResponse;
import com.example.studentmanagement.marks.dto.ResultSummary;
import com.example.studentmanagement.marks.entity.Mark;
import com.example.studentmanagement.marks.exception.DependencyUnavailableException;
import com.example.studentmanagement.marks.exception.MarkNotFoundException;
import com.example.studentmanagement.marks.exception.NotEnrolledException;
import com.example.studentmanagement.marks.event.MarksEventPublisher;
import com.example.studentmanagement.marks.repository.MarkRepository;
import com.example.studentmanagement.marks.resilience.RemoteCallExecutor;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MarksService {
    private final MarkRepository marks;
    private final CourseClient courses;
    private final MarksEventPublisher events;

    public MarksService(MarkRepository marks, CourseClient courses, MarksEventPublisher events) {
        this.marks = marks;
        this.courses = courses;
        this.events = events;
    }

    public MarkResponse add(MarkRequest request) {
        verifyEnrollment(request.studentId(), request.courseId());
        MarkResponse created = MarkResponse.from(marks.save(new Mark(
                request.studentId(), request.courseId(), request.assessment(), request.score())));
        events.publishUpdated(created);
        return created;
    }

    public MarkResponse update(Long id, MarkRequest request) {
        Mark mark = findMark(id);
        verifyEnrollment(request.studentId(), request.courseId());
        mark.update(request.studentId(), request.courseId(), request.assessment(), request.score());
        MarkResponse updated = MarkResponse.from(marks.save(mark));
        events.publishUpdated(updated);
        return updated;
    }

    @Transactional(readOnly = true)
    public List<MarkResponse> list(Long studentId, Long courseId) {
        return marks.findByStudentIdAndCourseIdOrderByAssessment(studentId, courseId)
                .stream().map(MarkResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ResultSummary summary(Long studentId, Long courseId) {
        List<Mark> results = marks.findByStudentIdAndCourseIdOrderByAssessment(studentId, courseId);
        int total = results.stream().mapToInt(Mark::getScore).sum();
        BigDecimal percentage = results.isEmpty()
                ? BigDecimal.ZERO.setScale(2)
                : BigDecimal.valueOf(total).divide(BigDecimal.valueOf(results.size()), 2, RoundingMode.HALF_UP);
        return new ResultSummary(studentId, courseId, results.size(), total, percentage, grade(percentage));
    }

    private Mark findMark(Long id) {
        return marks.findById(id).orElseThrow(() -> new MarkNotFoundException(id));
    }

    private void verifyEnrollment(Long studentId, Long courseId) {
        try {
            EnrollmentResponse enrollment =
                    RemoteCallExecutor.executeCourseRead(() -> courses.enrollment(courseId, studentId));
            if (!enrollment.enrolled()) {
                throw new NotEnrolledException(studentId, courseId);
            }
        } catch (FeignException | CallNotPermittedException exception) {
            throw new DependencyUnavailableException();
        }
    }

    private String grade(BigDecimal percentage) {
        if (percentage.compareTo(BigDecimal.valueOf(90)) >= 0) {
            return "A";
        }
        if (percentage.compareTo(BigDecimal.valueOf(80)) >= 0) {
            return "B";
        }
        if (percentage.compareTo(BigDecimal.valueOf(70)) >= 0) {
            return "C";
        }
        if (percentage.compareTo(BigDecimal.valueOf(60)) >= 0) {
            return "D";
        }
        return "F";
    }

}
