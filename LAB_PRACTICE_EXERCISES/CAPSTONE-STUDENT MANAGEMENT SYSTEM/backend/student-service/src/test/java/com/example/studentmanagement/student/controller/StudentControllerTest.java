package com.example.studentmanagement.student.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.studentmanagement.student.dto.StudentRequest;
import com.example.studentmanagement.student.dto.StudentResponse;
import com.example.studentmanagement.student.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;

@WebMvcTest(StudentController.class)
@WithMockUser(roles = "ADMIN")
@TestPropertySource(properties = {"app.security.enabled=false", "app.jwt.secret=test-secret-key-that-is-at-least-32-bytes-long"})
class StudentControllerTest {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private StudentService students;

    @Test
    void registerReturnsCreatedLocation() throws Exception {
        when(students.register(any(StudentRequest.class)))
                .thenReturn(new StudentResponse(7L, "Ada", "Lovelace", "ada@example.com"));

        mvc.perform(post("/api/students")
                        .contentType("application/json")
                        .content("""
                                {"firstName":"Ada","lastName":"Lovelace","email":"ada@example.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/students/7"));
    }

    @Test
    void rejectsInvalidEmailBeforeCallingService() throws Exception {
        mvc.perform(post("/api/students")
                        .contentType("application/json")
                        .content("""
                                {"firstName":"Ada","lastName":"Lovelace","email":"not-an-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/students"));
    }
}
