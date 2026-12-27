package com.example.studentmonolith.student.repository;

import com.example.studentmonolith.student.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
}
