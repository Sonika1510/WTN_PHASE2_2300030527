package com.example.studentmonolith.marks.repository;

import com.example.studentmonolith.marks.model.Mark;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MarkRepository extends JpaRepository<Mark, Long> {
}
