package com.example.studentmanagement.student.service;

import com.example.studentmanagement.student.dto.StudentRequest;
import com.example.studentmanagement.student.dto.StudentResponse;
import com.example.studentmanagement.student.entity.Student;
import com.example.studentmanagement.student.exception.DuplicateEmailException;
import com.example.studentmanagement.student.exception.StudentNotFoundException;
import com.example.studentmanagement.student.event.StudentEventPublisher;
import com.example.studentmanagement.student.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {
    private final StudentRepository students;
    private final StudentEventPublisher events;

    public StudentService(StudentRepository students, StudentEventPublisher events) {
        this.students = students;
        this.events = events;
    }

    public StudentResponse register(StudentRequest request) {
        ensureEmailAvailable(request.email(), null);
        StudentResponse registered = StudentResponse.from(students.save(
                new Student(request.firstName(), request.lastName(), request.email())));
        events.publishRegistered(registered);
        return registered;
    }

    @Transactional(readOnly = true)
    public StudentResponse get(Long id) {
        return StudentResponse.from(findStudent(id));
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> list() {
        return students.findAll().stream().map(StudentResponse::from).toList();
    }

    public StudentResponse update(Long id, StudentRequest request) {
        Student student = findStudent(id);
        ensureEmailAvailable(request.email(), id);
        student.update(request.firstName(), request.lastName(), request.email());
        return StudentResponse.from(students.save(student));
    }

    public void delete(Long id) {
        Student student = findStudent(id);
        students.delete(student);
        events.publishDeleted(id);
    }

    private Student findStudent(Long id) {
        return students.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        boolean exists = currentId == null
                ? students.existsByEmailIgnoreCase(email)
                : students.existsByEmailIgnoreCaseAndIdNot(email, currentId);
        if (exists) {
            throw new DuplicateEmailException(email);
        }
    }
}
