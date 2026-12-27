package com.example.studentcircuitbreaker.model;

public record CourseResponse(
        Long id,
        String code,
        String title,
        String source,
        boolean fallback,
        String message) {
}
