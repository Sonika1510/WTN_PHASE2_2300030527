package com.example.studentcircuitbreaker.service;

import com.example.studentcircuitbreaker.model.CourseResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class CourseLookupService {
    private final RestClient courseServiceRestClient;

    public CourseLookupService(RestClient courseServiceRestClient) {
        this.courseServiceRestClient = courseServiceRestClient;
    }

    @CircuitBreaker(name = "courseService", fallbackMethod = "courseFallback")
    public CourseResponse getCourse(Long courseId) {
        return courseServiceRestClient.get()
                .uri("/api/courses/{courseId}", courseId)
                .retrieve()
                .body(CourseResponse.class);
    }

    private CourseResponse courseFallback(Long courseId, Throwable cause) {
        return new CourseResponse(
                courseId,
                "UNAVAILABLE",
                "Course details temporarily unavailable",
                "fallback",
                true,
                "Course Service is unavailable. Please try again later.");
    }
}
