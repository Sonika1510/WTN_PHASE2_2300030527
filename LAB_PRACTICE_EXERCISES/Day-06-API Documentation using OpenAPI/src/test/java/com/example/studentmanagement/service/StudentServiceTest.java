package com.example.studentmanagement.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.example.studentmanagement.exception.DuplicateStudentException;
import com.example.studentmanagement.exception.InvalidMarksException;
import com.example.studentmanagement.exception.StudentNotFoundException;
import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.repository.CourseRepository;
import com.example.studentmanagement.repository.DepartmentRepository;
import com.example.studentmanagement.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock
    private StudentRepository students;
    @Mock
    private DepartmentRepository departments;
    @Mock
    private CourseRepository courses;
    @InjectMocks
    private StudentService service;

    @Test
    void missingStudentThrowsNotFound() {
        when(students.findById(404L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> service.findById(404L));
    }

    @Test
    void duplicateEmailOnCreateThrowsConflictException() {
        Student student = validStudent();
        when(students.existsByEmail(student.getEmail())).thenReturn(true);

        assertThrows(DuplicateStudentException.class, () -> service.create(student));
    }

    @Test
    void existingStudentIdOnCreateThrowsConflictException() {
        Student student = validStudent();
        student.setStudentId(3L);
        when(students.existsById(3L)).thenReturn(true);

        assertThrows(DuplicateStudentException.class, () -> service.create(student));
    }

    @Test
    void outOfRangeMarksThrowsBusinessException() {
        Student student = validStudent();
        student.setMarks(101.0);

        assertThrows(InvalidMarksException.class, () -> service.create(student));
    }

    @Test
    void duplicateEmailOnUpdateThrowsConflictException() {
        Student existing = validStudent();
        existing.setStudentId(4L);
        Student updated = validStudent();
        updated.setEmail("other@example.com");
        when(students.findById(4L)).thenReturn(Optional.of(existing));
        when(students.existsByEmailAndStudentIdNot("other@example.com", 4L)).thenReturn(true);

        assertThrows(DuplicateStudentException.class, () -> service.update(4L, updated));
    }

    private Student validStudent() {
        Student student = new Student();
        student.setStudentName("Ravi");
        student.setEmail("ravi@example.com");
        student.setMarks(70.0);
        return student;
    }
}
