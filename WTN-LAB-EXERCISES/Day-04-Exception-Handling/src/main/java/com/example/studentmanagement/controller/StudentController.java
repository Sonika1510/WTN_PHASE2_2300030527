package com.example.studentmanagement.controller;

import com.example.studentmanagement.model.Address;
import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.service.StudentService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for student CRUD and the Day-03 query features. */
@RestController
@RequestMapping("/students")
public class StudentController {
    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Student> create(@Valid @RequestBody Student student) {
        Student created = service.create(student);
        return ResponseEntity.created(URI.create("/students/" + created.getStudentId())).body(created);
    }

    @GetMapping("/{id}")
    public Student get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public Student update(@PathVariable Long id, @Valid @RequestBody Student student) {
        return service.update(id, student);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/address")
    public Student updateAddress(@PathVariable Long id, @RequestBody Address updatedAddress) {
        return service.updateAddress(id, updatedAddress);
    }

    @GetMapping
    public List<Student> all() {
        return service.findAll();
    }

    @GetMapping("/page")
    public Page<Student> page(
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size
    ) {
        return service.page(page, size);
    }

    @GetMapping("/sort/name")
    public List<Student> sortName(@RequestParam(defaultValue = "asc") String direction) {
        return service.sortName(direction);
    }

    @GetMapping("/sort/marks")
    public List<Student> sortMarks(@RequestParam(defaultValue = "desc") String direction) {
        return service.sortMarks(direction);
    }

    @GetMapping("/department")
    public Page<Student> byDepartment(
        @RequestParam String name, @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "5") int size
    ) {
        return service.byDepartment(name, page, size);
    }

    @GetMapping("/marks/above")
    public List<Student> above(@RequestParam double value) {
        return service.above(value);
    }

    @GetMapping("/search")
    public List<Student> search(@RequestParam String keyword) {
        return service.search(keyword);
    }

    @GetMapping("/marks/between")
    public List<Student> between(@RequestParam double min, @RequestParam double max) {
        return service.between(min, max);
    }

    @GetMapping("/city")
    public List<Student> city(@RequestParam String city) {
        return service.city(city);
    }

    @GetMapping("/course")
    public List<Student> course(@RequestParam String name) {
        return service.course(name);
    }

    @GetMapping("/marks/average")
    public Double average() {
        return service.average();
    }

    @GetMapping("/department/counts")
    public List<Object[]> departmentCounts() {
        return service.departmentCounts();
    }
}
