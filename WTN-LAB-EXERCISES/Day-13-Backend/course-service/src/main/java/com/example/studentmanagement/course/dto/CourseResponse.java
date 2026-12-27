package com.example.studentmanagement.course.dto;

import com.example.studentmanagement.course.entity.Course;

public record CourseResponse(Long id, String code, String name, int credits) {
    public static CourseResponse from(Course course) {
        return new CourseResponse(course.getId(), course.getCode(), course.getName(), course.getCredits());
    }
}
