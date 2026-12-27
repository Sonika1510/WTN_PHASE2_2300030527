package com.example.studenttesting.service;

import com.example.studenttesting.exception.StudentNotFoundException;
import com.example.studenttesting.model.Student;
import com.example.studenttesting.repository.StudentRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    private final StudentRepository students;

    public StudentService(StudentRepository students) {
        this.students = students;
    }

    public Student create(Student student) {
        return students.save(student);
    }

    public Student findById(Long id) {
        return students.findById(id)
            .orElseThrow(() -> new StudentNotFoundException("Student not found: " + id));
    }

    public void delete(Long id) {
        Student student = findById(id);
        students.delete(student);
    }
}
