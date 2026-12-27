package com.example.markskafka.controller;

import com.example.markskafka.model.RegisteredStudent;
import com.example.markskafka.service.StudentRegistrationListener;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/marks/registered-students")
public class MarksController {
    private final StudentRegistrationListener registrations;

    public MarksController(StudentRegistrationListener registrations) {
        this.registrations = registrations;
    }

    @GetMapping
    public List<RegisteredStudent> findRegisteredStudents() {
        return registrations.findAll();
    }

    @GetMapping("/{studentId}")
    public RegisteredStudent findByStudentId(@PathVariable Long studentId) {
        RegisteredStudent registered = registrations.findByStudentId(studentId);
        if (registered == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No registration event received for this student");
        }
        return registered;
    }
}
