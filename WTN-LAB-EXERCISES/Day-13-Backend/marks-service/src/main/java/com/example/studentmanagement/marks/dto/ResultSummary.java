package com.example.studentmanagement.marks.dto;

import java.math.BigDecimal;

public record ResultSummary(
        Long studentId, Long courseId, int assessments, int total, BigDecimal percentage, String grade) {
}
