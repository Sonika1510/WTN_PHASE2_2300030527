package com.example.studentmanagement.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

@Entity
@Table(name = "departments")
@Schema(name = "Department", description = "Academic department.")
public class Department {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Generated department ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long departmentId;
    @NotBlank(message = "Department name cannot be empty")
    @Schema(description = "Department name", example = "CSE", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
    @JsonIgnore
    @OneToMany(mappedBy = "department")
    private List<Student> students = new ArrayList<>();

    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<Student> getStudents() { return students; }
    public void setStudents(List<Student> students) { this.students = students; }
}
