package com.example.marksservice.client;

import com.example.marksservice.model.StudentSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "student-service")
public interface StudentClient {
    @GetMapping("/api/students/{id}")
    StudentSummary findById(@PathVariable("id") Long id);
}
