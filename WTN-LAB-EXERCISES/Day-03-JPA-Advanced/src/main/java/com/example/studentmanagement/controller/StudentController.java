package com.example.studentmanagement.controller;

import com.example.studentmanagement.model.Course;
import com.example.studentmanagement.model.Department;
import com.example.studentmanagement.model.Address;
import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.repository.CourseRepository;
import com.example.studentmanagement.repository.DepartmentRepository;
import com.example.studentmanagement.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {
    private final StudentRepository students;
    private final DepartmentRepository departments;
    private final CourseRepository courses;

    public StudentController(StudentRepository students, DepartmentRepository departments, CourseRepository courses) {
        this.students = students;
        this.departments = departments;
        this.courses = courses;
    }

    @PostMapping
    public Student create(@RequestBody Student student) {
        if (student.getDepartment() != null) {
            Long id = student.getDepartment().getDepartmentId();
            student.setDepartment(departments.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Department not found: " + id)));
        }
        if (student.getCourses() != null) {
            List<Course> savedCourses = student.getCourses().stream().map(course -> courses.findById(course.getCourseId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course not found: " + course.getCourseId()))).toList();
            student.setCourses(savedCourses);
        }
        return students.save(student);
    }

    @PutMapping("/{id}/address")
    public Student updateAddress(@PathVariable Long id, @RequestBody Address updatedAddress) {
        Student student = students.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found: " + id));

        Address address = student.getAddress();
        if (address == null) {
            address = new Address();
            student.setAddress(address);
        }
        address.setStreet(updatedAddress.getStreet());
        address.setCity(updatedAddress.getCity());
        address.setPincode(updatedAddress.getPincode());

        return students.save(student);
    }

    @GetMapping
    public List<Student> all() { return students.findAll(); }

    @GetMapping("/page")
    public Page<Student> page(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size) {
        return students.findAll(PageRequest.of(page, size));
    }

    @GetMapping("/sort/name")
    public List<Student> sortName(@RequestParam(defaultValue = "asc") String direction) {
        return students.findAll(sorted("studentName", direction));
    }

    @GetMapping("/sort/marks")
    public List<Student> sortMarks(@RequestParam(defaultValue = "desc") String direction) {
        return students.findAll(sorted("marks", direction));
    }

    private Sort sorted(String field, String direction) {
        if (!direction.equalsIgnoreCase("asc") && !direction.equalsIgnoreCase("desc"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "direction must be asc or desc");
        return Sort.by(direction.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, field);
    }

    @GetMapping("/department")
    public Page<Student> byDepartment(@RequestParam String name, @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return students.findByDepartment_Name(name, pageable);
    }

    @GetMapping("/marks/above")
    public List<Student> above(@RequestParam double value) { return students.findAboveMarks(value); }
    @GetMapping("/search")
    public List<Student> search(@RequestParam String keyword) { return students.searchName(keyword); }
    @GetMapping("/marks/between")
    public List<Student> between(@RequestParam double min, @RequestParam double max) { return students.findBetweenMarks(min, max); }
    @GetMapping("/city")
    public List<Student> city(@RequestParam String city) { return students.findByCity(city); }
    @GetMapping("/course")
    public List<Student> course(@RequestParam String name) { return students.findByCourseName(name); }
    @GetMapping("/marks/average")
    public Double average() { return students.averageMarks(); }

    @GetMapping("/department/counts")
    public List<Object[]> departmentCounts() { return students.countByDepartment(); }
}
