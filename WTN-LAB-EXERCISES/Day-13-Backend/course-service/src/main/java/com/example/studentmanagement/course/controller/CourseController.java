package com.example.studentmanagement.course.controller;

import com.example.studentmanagement.course.dto.CourseRequest;
import com.example.studentmanagement.course.dto.CourseResponse;
import com.example.studentmanagement.course.dto.EnrollmentRequest;
import com.example.studentmanagement.course.dto.EnrollmentResponse;
import com.example.studentmanagement.course.service.CourseService;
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
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseService courses;

    public CourseController(CourseService courses) {
        this.courses = courses;
    }

    @PostMapping
    public ResponseEntity<CourseResponse> create(@Valid @RequestBody CourseRequest request) {
        CourseResponse created = courses.create(request);
        return ResponseEntity.created(URI.create("/api/courses/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public CourseResponse get(@PathVariable Long id) {
        return courses.get(id);
    }

    @GetMapping
    public List<CourseResponse> list() {
        return courses.list();
    }

    @PutMapping("/{id}")
    public CourseResponse update(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        return courses.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        courses.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{courseId}/enrollments")
    public EnrollmentResponse enroll(
            @PathVariable Long courseId, @Valid @RequestBody EnrollmentRequest request) {
        return courses.enroll(courseId, request.studentId());
    }

    @GetMapping("/{courseId}/students")
    public List<Long> enrolledStudentIds(@PathVariable Long courseId) {
        return courses.enrolledStudentIds(courseId);
    }

    @GetMapping("/{courseId}/students/{studentId}/enrollment")
    public EnrollmentResponse enrollment(@PathVariable Long courseId, @PathVariable Long studentId) {
        return courses.enrollment(courseId, studentId);
    }
}
