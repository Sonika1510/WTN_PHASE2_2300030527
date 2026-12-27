package com.example.courseservice.service;

import com.example.courseservice.model.Course;
import com.example.courseservice.repository.CourseRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found: " + id));
    }

    public Course create(Course request) {
        Course course = new Course();
        course.update(request.getCode(), request.getTitle(), request.getDescription(), request.getCredits());
        return courses.save(course);
    }

    public Course update(Long id, Course request) {
        Course course = findById(id);
        course.update(request.getCode(), request.getTitle(), request.getDescription(), request.getCredits());
        return courses.save(course);
    }

    public void delete(Long id) {
        courses.delete(findById(id));
    }
}
