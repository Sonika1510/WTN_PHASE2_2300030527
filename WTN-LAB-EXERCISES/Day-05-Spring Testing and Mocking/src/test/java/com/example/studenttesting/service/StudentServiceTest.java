package com.example.studenttesting.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.studenttesting.exception.StudentNotFoundException;
import com.example.studenttesting.model.Student;
import com.example.studenttesting.repository.StudentRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock
    private StudentRepository students;

    @InjectMocks
    private StudentService service;

    @Test
    void createSavesAndReturnsStudent() {
        Student student = validStudent();
        Student savedStudent = validStudent();
        savedStudent.setStudentId(1L);
        when(students.save(student)).thenReturn(savedStudent);

        Student result = service.create(student);

        assertEquals(1L, result.getStudentId());
        assertEquals("Ravi", result.getStudentName());
        verify(students).save(student);
    }

    @Test
    void findByIdReturnsStudent() {
        Student student = validStudent();
        student.setStudentId(1L);
        when(students.findById(1L)).thenReturn(Optional.of(student));

        Student result = service.findById(1L);

        assertEquals(student, result);
        verify(students).findById(1L);
    }

    @Test
    void findByIdThrowsWhenStudentDoesNotExist() {
        when(students.findById(404L)).thenReturn(Optional.empty());

        StudentNotFoundException exception = assertThrows(
            StudentNotFoundException.class,
            () -> service.findById(404L)
        );

        assertEquals("Student not found: 404", exception.getMessage());
        verify(students).findById(404L);
    }

    @Test
    void deleteRemovesExistingStudent() {
        Student student = validStudent();
        student.setStudentId(1L);
        when(students.findById(1L)).thenReturn(Optional.of(student));

        service.delete(1L);

        verify(students).findById(1L);
        verify(students).delete(student);
    }

    private Student validStudent() {
        Student student = new Student();
        student.setStudentName("Ravi");
        student.setEmail("ravi@example.com");
        student.setMarks(85.0);
        return student;
    }
}
