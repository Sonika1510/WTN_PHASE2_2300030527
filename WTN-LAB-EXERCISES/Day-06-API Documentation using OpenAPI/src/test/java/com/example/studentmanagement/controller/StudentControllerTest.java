package com.example.studentmanagement.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.studentmanagement.exception.DuplicateStudentException;
import com.example.studentmanagement.exception.StudentNotFoundException;
import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.service.StudentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StudentController.class)
class StudentControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService service;

    @Test
    void validCreateReturns201() throws Exception {
        Student created = validStudent();
        created.setStudentId(7L);
        when(service.create(any(Student.class))).thenReturn(created);

        mockMvc.perform(post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validStudentJson()))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.studentId").value(7));
    }

    @Test
    void blankNameReturnsValidationMessage() throws Exception {
        mockMvc.perform(post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(studentJson(" ", "valid@example.com", 70)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.validationErrors.studentName").value("Student name cannot be empty"));
    }

    @Test
    void invalidEmailReturns400() throws Exception {
        mockMvc.perform(post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(studentJson("Ravi", "not-an-email", 70)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.validationErrors.email").value("Email must be valid"));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 101})
    void outOfRangeMarksReturns400(int marks) throws Exception {
        mockMvc.perform(post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(studentJson("Ravi", "ravi@example.com", marks)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.validationErrors.marks").value("Marks must be between 0 and 100"));
    }

    @Test
    void missingStudentReturns404() throws Exception {
        when(service.findById(404L)).thenThrow(new StudentNotFoundException("Student not found: 404"));

        mockMvc.perform(get("/students/404"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value("Student not found: 404"));
    }

    @Test
    void duplicateEmailReturns409() throws Exception {
        when(service.create(any(Student.class)))
            .thenThrow(new DuplicateStudentException("A student with this email already exists"));

        mockMvc.perform(post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validStudentJson()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("A student with this email already exists"));
    }

    private Student validStudent() {
        Student student = new Student();
        student.setStudentName("Ravi");
        student.setEmail("ravi@example.com");
        student.setMarks(70.0);
        return student;
    }

    private String validStudentJson() {
        return studentJson("Ravi", "ravi@example.com", 70);
    }

    private String studentJson(String name, String email, int marks) {
        return String.format(
            "{\"studentName\":\"%s\",\"email\":\"%s\",\"marks\":%d,\"department\":{\"departmentId\":1}}",
            name, email, marks
        );
    }
}
