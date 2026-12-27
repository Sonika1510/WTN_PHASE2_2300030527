package com.example.studentmonolith.course.repository;

import com.example.studentmonolith.course.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
