package com.example.studentmanagement.marks.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "marks", uniqueConstraints = @UniqueConstraint(
        name = "uk_mark_assessment", columnNames = {"student_id", "course_id", "assessment"}))
public class Mark {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(nullable = false, length = 80)
    private String assessment;

    @Column(nullable = false)
    private int score;

    protected Mark() {
    }

    public Mark(Long studentId, Long courseId, String assessment, int score) {
        update(studentId, courseId, assessment, score);
    }

    public void update(Long studentId, Long courseId, String assessment, int score) {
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

    public int getScore() {
        return score;
    }
}
