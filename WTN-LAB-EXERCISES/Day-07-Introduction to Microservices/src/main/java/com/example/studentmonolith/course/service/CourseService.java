package com.example.studentmonolith.course.service;

import com.example.studentmonolith.course.model.Course;
import com.example.studentmonolith.course.repository.CourseRepository;
import com.example.studentmonolith.exception.ResourceNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CourseService {
    private final CourseRepository courses;

    public CourseService(CourseRepository courses) {
        this.courses = courses;
    }

    public List<Course> findAll() {
        return courses.findAll();
    }

    public Course findById(Long id) {
        return courses.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + id));
    }

    public Course create(Course course) {
        course.setId(null);
        return courses.save(course);
    }

    public Course update(Long id, Course update) {
        Course existing = findById(id);
        existing.setName(update.getName());
        return courses.save(existing);
    }

    public void delete(Long id) {
        courses.delete(findById(id));
    }
}
