package com.example.studentmanagement.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

@Entity
@Table(name = "courses")
@Schema(name = "Course", description = "Course available for student enrollment.")
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Generated course ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long courseId;
    @Schema(description = "Course name", example = "Java")
    private String name;
    @JsonIgnore
    @ManyToMany(mappedBy = "courses")
    private List<Student> students = new ArrayList<>();

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<Student> getStudents() { return students; }
    public void setStudents(List<Student> students) { this.students = students; }
}
