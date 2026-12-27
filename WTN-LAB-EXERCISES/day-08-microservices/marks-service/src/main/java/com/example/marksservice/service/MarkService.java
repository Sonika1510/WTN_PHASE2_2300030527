package com.example.marksservice.service;

import com.example.marksservice.model.Mark;
import com.example.marksservice.repository.MarkRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MarkService {
    private final MarkRepository marks;

    public MarkService(MarkRepository marks) {
        this.marks = marks;
    }

    public List<Mark> findAll() {
        return marks.findAll();
    }

    public Mark findById(Long id) {
        return marks.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mark not found: " + id));
    }

    public Mark create(Mark mark) {
        return marks.save(mark);
    }

    public Mark update(Long id, Mark request) {
        Mark mark = findById(id);
        mark.update(request.getStudentId(), request.getCourseId(), request.getAssessment(), request.getScore());
        return marks.save(mark);
    }

    public void delete(Long id) {
        marks.delete(findById(id));
    }
}
