package com.example.studentmanagement.marks.client;

import com.example.studentmanagement.marks.dto.EnrollmentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "course-service", path = "/api/courses")
public interface CourseClient {
    @GetMapping("/{courseId}/students/{studentId}/enrollment")
    EnrollmentResponse enrollment(@PathVariable Long courseId, @PathVariable Long studentId);
}
