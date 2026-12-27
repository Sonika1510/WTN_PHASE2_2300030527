package com.example.studentmonolith;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.studentmonolith.course.repository.CourseRepository;
import com.example.studentmonolith.department.repository.DepartmentRepository;
import com.example.studentmonolith.marks.repository.MarkRepository;
import com.example.studentmonolith.student.repository.StudentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class MonolithWorkflowIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MarkRepository marks;

    @Autowired
    private StudentRepository students;

    @Autowired
    private CourseRepository courses;

    @Autowired
    private DepartmentRepository departments;

    @BeforeEach
    void clearDatabase() {
        marks.deleteAll();
        students.deleteAll();
        courses.deleteAll();
        departments.deleteAll();
    }

    @Test
    void modulesWorkTogetherInOneApplication() throws Exception {
        JsonNode department = create("/api/departments", "{\"name\":\"Computer Science\"}");
        JsonNode course = create("/api/courses", "{\"name\":\"Java\"}");
        JsonNode student = create(
            "/api/students",
            "{\"name\":\"Ravi\",\"email\":\"ravi@example.com\",\"departmentId\":"
                + department.get("id").asLong() + "}"
        );
        JsonNode mark = create(
            "/api/marks",
            "{\"studentId\":" + student.get("id").asLong()
                + ",\"courseId\":" + course.get("id").asLong() + ",\"score\":85}"
        );

        mockMvc.perform(get("/api/students/{id}", student.get("id").asLong()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.department.name").value("Computer Science"));
        mockMvc.perform(get("/api/courses/{id}", course.get("id").asLong()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Java"));
        mockMvc.perform(get("/api/marks/{id}", mark.get("id").asLong()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.score").value(85))
            .andExpect(jsonPath("$.student.name").value("Ravi"))
            .andExpect(jsonPath("$.course.name").value("Java"));

        mockMvc.perform(put("/api/marks/{id}", mark.get("id").asLong())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"studentId\":" + student.get("id").asLong()
                    + ",\"courseId\":" + course.get("id").asLong() + ",\"score\":90}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.score").value(90));
        mockMvc.perform(delete("/api/marks/{id}", mark.get("id").asLong()))
            .andExpect(status().isNoContent());
    }

    @Test
    void missingResourceReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/students/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value("Student not found: 999"));
    }

    private JsonNode create(String path, String json) throws Exception {
        MvcResult result = mockMvc.perform(post(path)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isCreated())
            .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }
}
