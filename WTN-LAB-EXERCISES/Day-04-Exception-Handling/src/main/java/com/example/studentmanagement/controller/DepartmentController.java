package com.example.studentmanagement.controller;

import com.example.studentmanagement.model.Department;
import com.example.studentmanagement.repository.DepartmentRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/departments")
public class DepartmentController {
    private final DepartmentRepository repository;
    public DepartmentController(DepartmentRepository repository) { this.repository = repository; }
    @PostMapping public Department create(@Valid @RequestBody Department department) { return repository.save(department); }
    @GetMapping public List<Department> all() { return repository.findAll(); }
}
