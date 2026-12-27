package com.example.studentmanagement.marks.dto;

import com.example.studentmanagement.marks.entity.Mark;

public record MarkResponse(Long id, Long studentId, Long courseId, String assessment, int score) {
    public static MarkResponse from(Mark mark) {
        return new MarkResponse(
                mark.getId(), mark.getStudentId(), mark.getCourseId(), mark.getAssessment(), mark.getScore());
    }
}
