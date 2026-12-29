package com.example.coursecircuitbreaker.controller;

import com.example.coursecircuitbreaker.service.CourseFailureSwitch;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/failure")
public class FailureSimulationController {
    private final CourseFailureSwitch failureSwitch;

    public FailureSimulationController(CourseFailureSwitch failureSwitch) {
        this.failureSwitch = failureSwitch;
    }

    @PostMapping
    public FailureSwitchResponse setFailure(@RequestParam boolean enabled) {
        failureSwitch.setEnabled(enabled);
        return new FailureSwitchResponse(enabled,
                enabled ? "Course Service failure enabled." : "Course Service recovered.");
    }

    public record FailureSwitchResponse(boolean enabled, String message) {
    }
}
