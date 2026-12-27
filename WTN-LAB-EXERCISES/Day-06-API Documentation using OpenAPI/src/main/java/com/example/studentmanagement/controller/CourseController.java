package com.example.studentmanagement.controller;

import com.example.studentmanagement.model.Course;
import com.example.studentmanagement.repository.CourseRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/courses")
@Tag(name = "Courses", description = "Create and list courses.")
public class CourseController {
    private final CourseRepository repository;
    public CourseController(CourseRepository repository) { this.repository = repository; }

    @PostMapping
    @Operation(summary = "Create a course", description = "Creates a course for student relationships.")
    @ApiResponse(responseCode = "200", description = "Course created",
        content = @Content(schema = @Schema(implementation = Course.class)))
    public Course create(@RequestBody Course course) {
        return repository.save(course);
    }

    @GetMapping
    @Operation(summary = "List courses", description = "Returns all courses.")
    @ApiResponse(responseCode = "200", description = "Courses returned",
        content = @Content(array = @ArraySchema(schema = @Schema(implementation = Course.class))))
    public List<Course> all() {
        return repository.findAll();
    }
}
