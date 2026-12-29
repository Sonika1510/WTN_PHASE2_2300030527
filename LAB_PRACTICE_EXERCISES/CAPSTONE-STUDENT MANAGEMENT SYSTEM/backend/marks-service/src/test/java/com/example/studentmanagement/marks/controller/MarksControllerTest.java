package com.example.studentmanagement.marks.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.example.studentmanagement.marks.dto.MarkRequest;
import com.example.studentmanagement.marks.dto.MarkResponse;
import com.example.studentmanagement.marks.service.MarksService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;

@WebMvcTest(MarksController.class)
@WithMockUser(roles = "ADMIN")
@TestPropertySource(properties = {"app.security.enabled=false", "app.jwt.secret=test-secret-key-that-is-at-least-32-bytes-long"})
class MarksControllerTest {
    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private MarksService marks;

    @Test
    void acceptsBoundaryScore() throws Exception {
        when(marks.add(any(MarkRequest.class)))
                .thenReturn(new MarkResponse(2L, 9L, 4L, "Final", 100));

        mvc.perform(post("/api/marks")
                        .contentType("application/json")
                        .content("""
                                {"studentId":9,"courseId":4,"assessment":"Final","score":100}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void rejectsScoreAboveOneHundred() throws Exception {
        mvc.perform(post("/api/marks")
                        .contentType("application/json")
                        .content("""
                                {"studentId":9,"courseId":4,"assessment":"Final","score":101}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/marks"));
    }

    @Test
    void acceptsLowerBoundaryScore() throws Exception {
        when(marks.add(any(MarkRequest.class)))
                .thenReturn(new MarkResponse(3L, 9L, 4L, "Quiz", 0));

        mvc.perform(post("/api/marks")
                        .contentType("application/json")
                        .content("""
                                {"studentId":9,"courseId":4,"assessment":"Quiz","score":0}
                                """))
                .andExpect(status().isCreated());
    }
}
