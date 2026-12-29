package com.example.studentmanagement.controller;

import com.example.studentmanagement.model.Department;
import com.example.studentmanagement.repository.DepartmentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/departments")
@Tag(name = "Departments", description = "Create and list departments.")
public class DepartmentController {
    private final DepartmentRepository repository;
    public DepartmentController(DepartmentRepository repository) { this.repository = repository; }

    @PostMapping
    @Operation(summary = "Create a department", description = "Creates a department for student relationships.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Department created",
            content = @Content(schema = @Schema(implementation = Department.class))),
        @ApiResponse(responseCode = "400", description = "Department name is required")
    })
    public Department create(@Valid @RequestBody Department department) {
        return repository.save(department);
    }

    @GetMapping
    @Operation(summary = "List departments", description = "Returns all departments.")
    @ApiResponse(responseCode = "200", description = "Departments returned",
        content = @Content(array = @ArraySchema(schema = @Schema(implementation = Department.class))))
    public List<Department> all() {
        return repository.findAll();
    }
}
