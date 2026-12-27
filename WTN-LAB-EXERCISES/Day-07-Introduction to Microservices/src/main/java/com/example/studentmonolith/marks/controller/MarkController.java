package com.example.studentmonolith.marks.controller;

import com.example.studentmonolith.marks.dto.MarkRequest;
import com.example.studentmonolith.marks.model.Mark;
import com.example.studentmonolith.marks.service.MarkService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/marks")
public class MarkController {
    private final MarkService marks;

    public MarkController(MarkService marks) {
        this.marks = marks;
    }

    @GetMapping
    public List<Mark> findAll() {
        return marks.findAll();
    }

    @GetMapping("/{id}")
    public Mark findById(@PathVariable Long id) {
        return marks.findById(id);
    }

    @PostMapping
    public ResponseEntity<Mark> create(@Valid @RequestBody MarkRequest request) {
        Mark created = marks.create(request);
        return ResponseEntity.created(URI.create("/api/marks/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public Mark update(@PathVariable Long id, @Valid @RequestBody MarkRequest request) {
        return marks.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        marks.delete(id);
        return ResponseEntity.noContent().build();
    }
}
