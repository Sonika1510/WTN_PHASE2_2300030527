package com.example.marksservice.service;

import com.example.marksservice.client.CourseClient;
import com.example.marksservice.client.StudentClient;
import com.example.marksservice.model.CourseSummary;
import com.example.marksservice.model.Mark;
import com.example.marksservice.model.MarkDetails;
import com.example.marksservice.model.StudentSummary;
import com.example.marksservice.repository.MarkRepository;
import feign.FeignException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MarkService {
    private final MarkRepository marks;
    private final StudentClient students;
    private final CourseClient courses;

    public MarkService(MarkRepository marks, StudentClient students, CourseClient courses) {
        this.marks = marks;
        this.students = students;
        this.courses = courses;
    }

    public List<Mark> findAll() {
        return marks.findAll();
    }

    public Mark findById(Long id) {
        return marks.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mark not found: " + id));
    }

    public MarkDetails findDetails(Long id) {
        Mark mark = findById(id);
        return new MarkDetails(mark, students.findById(mark.getStudentId()), courses.findById(mark.getCourseId()));
    }

    public Mark create(Mark request) {
        verifyReferences(request);
        Mark mark = new Mark();
        mark.update(request.getStudentId(), request.getCourseId(), request.getAssessment(), request.getScore());
        return marks.save(mark);
    }

    public Mark update(Long id, Mark request) {
        Mark mark = findById(id);
        verifyReferences(request);
        mark.update(request.getStudentId(), request.getCourseId(), request.getAssessment(), request.getScore());
        return marks.save(mark);
    }

    public void delete(Long id) {
        marks.delete(findById(id));
    }

    private void verifyReferences(Mark mark) {
        try {
            students.findById(mark.getStudentId());
        } catch (FeignException.NotFound exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student not found: " + mark.getStudentId());
        } catch (FeignException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Student Service is unavailable");
        }
        try {
            courses.findById(mark.getCourseId());
        } catch (FeignException.NotFound exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course not found: " + mark.getCourseId());
        } catch (FeignException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Course Service is unavailable");
        }
    }
}
