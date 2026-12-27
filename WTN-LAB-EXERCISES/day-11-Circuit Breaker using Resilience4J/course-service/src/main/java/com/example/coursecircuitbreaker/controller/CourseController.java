package com.example.coursecircuitbreaker.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import com.example.coursecircuitbreaker.service.CourseFailureSwitch;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseFailureSwitch failureSwitch;

    public CourseController(CourseFailureSwitch failureSwitch) {
        this.failureSwitch = failureSwitch;
    }

    @GetMapping("/{courseId}")
    public CourseResponse getCourse(@PathVariable Long courseId) {
        if (failureSwitch.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Simulated Course Service failure");
        }
        return new CourseResponse(courseId, "CS101", "Introduction to Computing", "course-service", false,
                "Course details loaded successfully.");
    }

    public record CourseResponse(Long id, String code, String title, String source, boolean fallback, String message) {
    }

}
