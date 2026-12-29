package com.example.studentmanagement.auth.client;

import com.example.studentmanagement.auth.dto.StudentProfileRequest;
import com.example.studentmanagement.auth.dto.StudentProfileResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "student-service", path = "/api/students")
public interface StudentProfileClient {
    @PostMapping
    StudentProfileResponse create(@RequestBody StudentProfileRequest request);
}
