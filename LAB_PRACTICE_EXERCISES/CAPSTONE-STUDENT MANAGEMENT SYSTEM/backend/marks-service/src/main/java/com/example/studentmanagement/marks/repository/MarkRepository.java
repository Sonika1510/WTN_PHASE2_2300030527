package com.example.studentmanagement.marks.repository;

import com.example.studentmanagement.marks.entity.Mark;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MarkRepository extends JpaRepository<Mark, Long> {
    List<Mark> findByStudentIdAndCourseIdOrderByAssessment(Long studentId, Long courseId);

    void deleteByStudentId(Long studentId);
}
