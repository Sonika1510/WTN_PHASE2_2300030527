package com.example.studentmonolith.student.service;

import com.example.studentmonolith.department.service.DepartmentService;
import com.example.studentmonolith.exception.ResourceNotFoundException;
import com.example.studentmonolith.student.dto.StudentRequest;
import com.example.studentmonolith.student.model.Student;
import com.example.studentmonolith.student.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    private final StudentRepository students;
    private final DepartmentService departments;

    public StudentService(StudentRepository students, DepartmentService departments) {
        this.students = students;
        this.departments = departments;
    }

    public List<Student> findAll() {
        return students.findAll();
    }

    public Student findById(Long id) {
        return students.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
    }

    public Student create(StudentRequest request) {
        Student student = new Student();
        apply(student, request);
        return students.save(student);
    }

    public Student update(Long id, StudentRequest request) {
        Student student = findById(id);
        apply(student, request);
        return students.save(student);
    }

    public void delete(Long id) {
        students.delete(findById(id));
    }

    private void apply(Student student, StudentRequest request) {
        student.setName(request.name());
        student.setEmail(request.email());
        student.setDepartment(departments.findById(request.departmentId()));
    }
}
