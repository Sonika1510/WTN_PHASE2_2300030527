package com.example.studentmanagement.course.dto;

public record EnrollmentResponse(Long courseId, Long studentId, boolean enrolled) {
}
