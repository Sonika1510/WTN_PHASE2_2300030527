package com.example.studentmanagement.service;

import com.example.studentmanagement.exception.DuplicateStudentException;
import com.example.studentmanagement.exception.InvalidMarksException;
import com.example.studentmanagement.exception.StudentNotFoundException;
import com.example.studentmanagement.model.Address;
import com.example.studentmanagement.model.Course;
import com.example.studentmanagement.model.Department;
import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.repository.CourseRepository;
import com.example.studentmanagement.repository.DepartmentRepository;
import com.example.studentmanagement.repository.StudentRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Owns student validation, relationship resolution, and persistence operations. */
@Service
public class StudentService {
    private static final double MIN_MARKS = 0;
    private static final double MAX_MARKS = 100;

    private final StudentRepository students;
    private final DepartmentRepository departments;
    private final CourseRepository courses;

    public StudentService(
        StudentRepository students, DepartmentRepository departments, CourseRepository courses
    ) {
        this.students = students;
        this.departments = departments;
        this.courses = courses;
    }

    public Student create(Student student) {
        validateMarks(student.getMarks());
        if (student.getStudentId() != null && students.existsById(student.getStudentId())) {
            throw new DuplicateStudentException("Student ID is already in use: " + student.getStudentId());
        }
        if (students.existsByEmail(student.getEmail())) {
            throw new DuplicateStudentException("A student with this email already exists");
        }
        resolveRelationships(student);
        return students.save(student);
    }

    public Student update(Long id, Student updatedStudent) {
        Student existing = findById(id);
        validateMarks(updatedStudent.getMarks());
        if (updatedStudent.getStudentId() != null
            && !updatedStudent.getStudentId().equals(id)
            && students.existsById(updatedStudent.getStudentId())) {
            throw new DuplicateStudentException("Student ID is already in use: " + updatedStudent.getStudentId());
        }
        if (students.existsByEmailAndStudentIdNot(updatedStudent.getEmail(), id)) {
            throw new DuplicateStudentException("A student with this email already exists");
        }
        updatedStudent.setStudentId(id);
        resolveRelationships(updatedStudent);
        return students.save(updatedStudent);
    }

    public Student findById(Long id) {
        return students.findById(id)
            .orElseThrow(() -> new StudentNotFoundException("Student not found: " + id));
    }

    public List<Student> findAll() {
        return students.findAll();
    }

    public void delete(Long id) {
        Student student = findById(id);
        students.delete(student);
    }

    public Student updateAddress(Long id, Address updatedAddress) {
        Student student = findById(id);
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

    public Page<Student> page(int page, int size) {
        return students.findAll(PageRequest.of(page, size));
    }

    public List<Student> sortName(String direction) {
        return students.findAll(sorted("studentName", direction));
    }

    public List<Student> sortMarks(String direction) {
        return students.findAll(sorted("marks", direction));
    }

    public Page<Student> byDepartment(String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return students.findByDepartment_Name(name, pageable);
    }

    public List<Student> above(double value) {
        return students.findAboveMarks(value);
    }

    public List<Student> search(String keyword) {
        return students.searchName(keyword);
    }

    public List<Student> between(double min, double max) {
        return students.findBetweenMarks(min, max);
    }

    public List<Student> city(String city) {
        return students.findByCity(city);
    }

    public List<Student> course(String name) {
        return students.findByCourseName(name);
    }

    public Double average() {
        return students.averageMarks();
    }

    public List<Object[]> departmentCounts() {
        return students.countByDepartment();
    }

    private void validateMarks(Double marks) {
        if (marks == null || marks < MIN_MARKS || marks > MAX_MARKS) {
            throw new InvalidMarksException("Marks must be between 0 and 100");
        }
    }

    private void resolveRelationships(Student student) {
        if (student.getDepartment() != null) {
            Long id = student.getDepartment().getDepartmentId();
            student.setDepartment(departments.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Department not found: " + id)
            ));
        }
        if (student.getCourses() != null) {
            List<Course> savedCourses = student.getCourses().stream()
                .map(course -> courses.findById(course.getCourseId()).orElseThrow(
                    () -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Course not found: " + course.getCourseId()
                    )
                ))
                .toList();
            student.setCourses(savedCourses);
        }
    }

    private Sort sorted(String field, String direction) {
        if (!direction.equalsIgnoreCase("asc") && !direction.equalsIgnoreCase("desc")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "direction must be asc or desc");
        }
        return Sort.by(direction.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, field);
    }
}
