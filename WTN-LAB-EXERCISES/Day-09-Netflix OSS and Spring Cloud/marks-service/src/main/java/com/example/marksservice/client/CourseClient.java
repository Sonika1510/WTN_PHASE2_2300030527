package com.example.marksservice.client;

import com.example.marksservice.model.CourseSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "course-service")
public interface CourseClient {
    @GetMapping("/api/courses/{id}")
    CourseSummary findById(@PathVariable("id") Long id);
}
