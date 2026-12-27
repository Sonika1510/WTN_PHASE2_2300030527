package com.example.studenttesting.controller;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.studenttesting.model.Student;
import com.example.studenttesting.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository students;

    @BeforeEach
    void clearStudents() {
        students.deleteAll();
    }

    @Test
    void createEndpointPersistsStudentAndReturnsCreatedLocation() throws Exception {
        mockMvc.perform(post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validStudentJson()))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", startsWith("/students/")))
            .andExpect(jsonPath("$.studentId").isNumber())
            .andExpect(jsonPath("$.studentName").value("Ravi"));
    }

    @Test
    void getEndpointReturnsPersistedStudent() throws Exception {
        Student student = students.save(validStudent());

        mockMvc.perform(get("/students/{id}", student.getStudentId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.studentId").value(student.getStudentId()))
            .andExpect(jsonPath("$.studentName").value("Ravi"))
            .andExpect(jsonPath("$.email").value("ravi@example.com"));
    }

    @Test
    void getEndpointReturns404ForMissingStudent() throws Exception {
        mockMvc.perform(get("/students/404"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message").value("Student not found: 404"))
            .andExpect(jsonPath("$.path").value("/students/404"));
    }

    @Test
    void deleteEndpointRemovesStudent() throws Exception {
        Student student = students.save(validStudent());

        mockMvc.perform(delete("/students/{id}", student.getStudentId()))
            .andExpect(status().isNoContent());

        org.junit.jupiter.api.Assertions.assertFalse(students.existsById(student.getStudentId()));
    }

    private Student validStudent() {
        Student student = new Student();
        student.setStudentName("Ravi");
        student.setEmail("ravi@example.com");
        student.setMarks(85.0);
        return student;
    }

    private String validStudentJson() {
        return """
            {
              "studentName": "Ravi",
              "email": "ravi@example.com",
              "marks": 85
            }
            """;
    }
}
