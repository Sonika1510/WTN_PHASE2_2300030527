package com.example.studentcircuitbreaker.controller;

import com.example.studentcircuitbreaker.model.StudentCourseResponse;
import com.example.studentcircuitbreaker.service.CourseLookupService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final CourseLookupService courses;

    public StudentController(CourseLookupService courses) {
        this.courses = courses;
    }

    @GetMapping("/{studentId}/courses/{courseId}")
    public StudentCourseResponse getStudentCourse(@PathVariable Long studentId, @PathVariable Long courseId) {
        return new StudentCourseResponse(studentId, courses.getCourse(courseId));
    }
}
