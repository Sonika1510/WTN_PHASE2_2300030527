package com.example.studentkafka.controller;

import com.example.studentkafka.event.StudentRegisteredEvent;
import com.example.studentkafka.model.StudentRegistrationRequest;
import com.example.studentkafka.service.StudentRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentRegistrationService registrations;

    public StudentController(StudentRegistrationService registrations) {
        this.registrations = registrations;
    }

    @PostMapping
    public ResponseEntity<StudentRegisteredEvent> register(@Valid @RequestBody StudentRegistrationRequest request) {
        return ResponseEntity.accepted().body(registrations.register(request));
    }
}
