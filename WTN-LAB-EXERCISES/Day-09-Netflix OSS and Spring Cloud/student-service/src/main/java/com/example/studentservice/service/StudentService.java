package com.example.studentservice.service;

import com.example.studentservice.model.Student;
import com.example.studentservice.repository.StudentRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentService {
    private final StudentRepository students;

    public StudentService(StudentRepository students) {
        this.students = students;
    }

    public List<Student> findAll() {
        return students.findAll();
    }

    public Student findById(Long id) {
        return students.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found: " + id));
    }

    public Student create(Student request) {
        Student student = new Student();
        student.update(request.getName(), request.getEmail(), request.getDepartment());
        return students.save(student);
    }

    public Student update(Long id, Student request) {
        Student student = findById(id);
        student.update(request.getName(), request.getEmail(), request.getDepartment());
        return students.save(student);
    }

    public void delete(Long id) {
        students.delete(findById(id));
    }
}
