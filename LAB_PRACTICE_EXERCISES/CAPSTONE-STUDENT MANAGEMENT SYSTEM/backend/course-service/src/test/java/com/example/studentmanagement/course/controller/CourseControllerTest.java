package com.example.studentmanagement.course.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.example.studentmanagement.course.dto.CourseRequest;
import com.example.studentmanagement.course.dto.CourseResponse;
import com.example.studentmanagement.course.service.CourseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;

@WebMvcTest(CourseController.class)
@WithMockUser(roles = "ADMIN")
@TestPropertySource(properties = {"app.security.enabled=false", "app.jwt.secret=test-secret-key-that-is-at-least-32-bytes-long"})
class CourseControllerTest {
    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private CourseService courses;

    @Test
    void createsCourse() throws Exception {
        when(courses.create(any(CourseRequest.class)))
                .thenReturn(new CourseResponse(5L, "CS101", "Computing", 3));

        mvc.perform(post("/api/courses")
                        .contentType("application/json")
                        .content("""
                                {"code":"CS101","name":"Computing","credits":3}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void rejectsInvalidCredits() throws Exception {
        mvc.perform(post("/api/courses")
                        .contentType("application/json")
                        .content("""
                                {"code":"CS101","name":"Computing","credits":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/courses"));
    }
}
