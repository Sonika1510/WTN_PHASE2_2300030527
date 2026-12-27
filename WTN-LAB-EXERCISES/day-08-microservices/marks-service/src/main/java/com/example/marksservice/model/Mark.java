package com.example.marksservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "marks")
public class Mark {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Positive
    private Long studentId;

    @NotNull
    @Positive
    private Long courseId;

    @NotBlank
    private String assessment;

    @NotNull
    @Min(0)
    @Max(100)
    private Double score;

    protected Mark() {
    }

    public Mark(Long studentId, Long courseId, String assessment, Double score) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.assessment = assessment;
        this.score = score;
    }

    public Long getId() {
        return id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public String getAssessment() {
        return assessment;
    }

    public Double getScore() {
        return score;
    }

    public void update(Long studentId, Long courseId, String assessment, Double score) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.assessment = assessment;
        this.score = score;
    }
}
