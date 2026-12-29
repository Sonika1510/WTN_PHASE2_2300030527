package com.example.studentmanagement.marks.dto;

public record EnrollmentResponse(Long courseId, Long studentId, boolean enrolled) {
}
