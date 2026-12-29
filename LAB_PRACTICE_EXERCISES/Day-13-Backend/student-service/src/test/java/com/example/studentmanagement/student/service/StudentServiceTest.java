package com.example.studentmanagement.student.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import com.example.studentmanagement.student.dto.StudentRequest;
import com.example.studentmanagement.student.dto.StudentResponse;
import com.example.studentmanagement.student.entity.Student;
import com.example.studentmanagement.student.exception.DuplicateEmailException;
import com.example.studentmanagement.student.exception.StudentNotFoundException;
import com.example.studentmanagement.student.event.StudentEventPublisher;
import com.example.studentmanagement.student.repository.StudentRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock
    private StudentRepository repository;

    @Mock
    private StudentEventPublisher events;

    @InjectMocks
    private StudentService service;

    @Test
    void registersStudent() {
        StudentRequest request = new StudentRequest("Ada", "Lovelace", "ada@example.com");
        Student saved = new Student("Ada", "Lovelace", "ada@example.com");
        when(repository.save(org.mockito.ArgumentMatchers.any(Student.class))).thenReturn(saved);

        StudentResponse response = service.register(request);

        assertEquals("ada@example.com", response.email());
        verify(repository).existsByEmailIgnoreCase(request.email());
        verify(events).publishRegistered(any(StudentResponse.class));
    }

    @Test
    void rejectsDuplicateEmail() {
        when(repository.existsByEmailIgnoreCase("ada@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> service.register(new StudentRequest("Ada", "Lovelace", "ada@example.com")));
    }

    @Test
    void getThrowsWhenStudentDoesNotExist() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> service.get(42L));
    }

    @Test
    void updateRejectsEmailUsedByAnotherStudent() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Student("Old", "Name", "old@example.com")));
        when(repository.existsByEmailIgnoreCaseAndIdNot("used@example.com", 1L)).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> service.update(
                1L, new StudentRequest("New", "Name", "used@example.com")));
    }

    @Test
    void deleteRequiresExistingStudent() {
        when(repository.findById(8L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> service.delete(8L));
    }

    @Test
    void publishesDeletionAfterRemovingStudent() {
        when(repository.findById(8L)).thenReturn(Optional.of(new Student("Ada", "Lovelace", "ada@example.com")));

        service.delete(8L);

        verify(repository).delete(any(Student.class));
        verify(events).publishDeleted(8L);
    }
}
