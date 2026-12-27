package com.example.studentmonolith.marks.service;

import com.example.studentmonolith.course.service.CourseService;
import com.example.studentmonolith.exception.ResourceNotFoundException;
import com.example.studentmonolith.marks.dto.MarkRequest;
import com.example.studentmonolith.marks.model.Mark;
import com.example.studentmonolith.marks.repository.MarkRepository;
import com.example.studentmonolith.student.service.StudentService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MarkService {
    private final MarkRepository marks;
    private final StudentService students;
    private final CourseService courses;

    public MarkService(MarkRepository marks, StudentService students, CourseService courses) {
        this.marks = marks;
        this.students = students;
        this.courses = courses;
    }

    public List<Mark> findAll() {
        return marks.findAll();
    }

    public Mark findById(Long id) {
        return marks.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Mark not found: " + id));
    }

    public Mark create(MarkRequest request) {
        Mark mark = new Mark();
        apply(mark, request);
        return marks.save(mark);
    }

    public Mark update(Long id, MarkRequest request) {
        Mark mark = findById(id);
        apply(mark, request);
        return marks.save(mark);
    }

    public void delete(Long id) {
        marks.delete(findById(id));
    }

    private void apply(Mark mark, MarkRequest request) {
        mark.setScore(request.score());
        mark.setStudent(students.findById(request.studentId()));
        mark.setCourse(courses.findById(request.courseId()));
    }
}
