package com.example.studentmanagement.course.client;

import com.example.studentmanagement.course.dto.StudentSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "student-service", path = "/api/students")
public interface StudentClient {
    @GetMapping("/{id}")
    StudentSummary getStudent(@PathVariable Long id);
}
